package com.xiuxin.app.data.blocklist

import android.content.Context
import com.xiuxin.app.data.db.GuardRuleEntity
import com.xiuxin.app.data.db.XiuxinDao
import com.xiuxin.app.data.repo.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class GuardRuleSnapshot(
    val blacklistedApps: Set<String> = emptySet(),
    val blacklistedDomains: Set<String> = emptySet(),
    val whitelistedDomains: Set<String> = emptySet(),
    val blacklistedKeywords: Set<String> = emptySet(),
    val whitelistedKeywords: Set<String> = emptySet(),
    val keywordMinHits: Int = 2
)

@Singleton
class BlocklistManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: XiuxinDao,
    private val settingsRepo: SettingsRepository,
    private val okHttpClient: OkHttpClient
) {
    private val _snapshot = MutableStateFlow(GuardRuleSnapshot())
    val snapshot: StateFlow<GuardRuleSnapshot> = _snapshot.asStateFlow()

    @Volatile
    private var cachedDomainsCount: Int = 0
    fun getDomainCount(): Int = cachedDomainsCount

    suspend fun reload() = withContext(Dispatchers.IO) {
        val domains = HashSet<String>(4096)
        runCatching {
            context.assets.open("blocklist_domains.txt").bufferedReader().useLines { lines ->
                lines.forEach { raw ->
                    val line = raw.trim().lowercase()
                    if (line.isNotEmpty() && !line.startsWith("#")) {
                        domains.add(line)
                    }
                }
            }
        }

        val downloadedFile = File(context.filesDir, DOWNLOADED_HOSTS_FILE)
        if (downloadedFile.exists()) {
            runCatching {
                downloadedFile.bufferedReader().useLines { lines ->
                    lines.forEach { raw ->
                        val line = raw.trim().lowercase()
                        if (line.isNotEmpty() && !line.startsWith("#")) {
                            domains.add(line)
                        }
                    }
                }
            }
        }

        val keywords = HashSet<String>()
        val keywordWhite = HashSet<String>()
        runCatching {
            var inWhitelist = false
            context.assets.open("blocklist_keywords.txt").bufferedReader().useLines { lines ->
                lines.forEach { raw ->
                    val line = raw.trim()
                    if (line.isEmpty() || line.startsWith("#")) return@forEach
                    if (line == "[WHITELIST]") {
                        inWhitelist = true
                        return@forEach
                    }
                    if (inWhitelist) keywordWhite.add(line.lowercase())
                    else keywords.add(line.lowercase())
                }
            }
        }

        val domainWhite = HashSet<String>()
        val appBlack = HashSet<String>()
        dao.getAllGuardRules().forEach { rule ->
            val v = rule.value.trim().lowercase()
            if (v.isEmpty()) return@forEach
            when (rule.ruleType) {
                TYPE_DOMAIN_BLACK -> domains.add(v)
                TYPE_DOMAIN_WHITE -> domainWhite.add(v)
                TYPE_KEYWORD_BLACK -> keywords.add(v)
                TYPE_KEYWORD_WHITE -> keywordWhite.add(v)
                TYPE_APP_BLACK -> appBlack.add(rule.value.trim())
            }
        }

        cachedDomainsCount = domains.size
        _snapshot.value = GuardRuleSnapshot(
            blacklistedApps = appBlack,
            blacklistedDomains = domains,
            whitelistedDomains = domainWhite,
            blacklistedKeywords = keywords,
            whitelistedKeywords = keywordWhite
        )
    }

    suspend fun addRule(type: String, value: String) {
        val cleaned = value.trim()
        if (cleaned.isEmpty()) return
        dao.insertGuardRule(GuardRuleEntity(ruleType = type, value = cleaned))
        reload()
    }

    suspend fun deleteRule(id: Long) {
        dao.deleteGuardRule(id)
        reload()
    }

    suspend fun updateFromGithub(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(STEVEN_BLACK_PORN_URL)
                .header("User-Agent", "XiuxinApp/1.0")
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}: ${response.message}")
                }
                val body = response.body ?: error("Empty response body")
                val targetFile = File(context.filesDir, DOWNLOADED_HOSTS_FILE)
                val tempFile = File(context.filesDir, "$DOWNLOADED_HOSTS_FILE.tmp")
                var count = 0
                tempFile.bufferedWriter().use { writer ->
                    body.charStream().buffered().useLines { lines ->
                        lines.forEach { line ->
                            val trimmed = line.trim()
                            if (trimmed.startsWith("0.0.0.0 ")) {
                                val domain = trimmed.removePrefix("0.0.0.0 ")
                                    .substringBefore('#')
                                    .trim()
                                    .lowercase()
                                if (domain.isNotEmpty() && domain != "0.0.0.0" && domain != "localhost") {
                                    writer.write(domain)
                                    writer.newLine()
                                    count++
                                }
                            }
                        }
                    }
                }
                if (count == 0) error("未解析到有效域名条目")
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }
                settingsRepo.setLastBlocklistUpdateMillis(System.currentTimeMillis())
                reload()
                count
            }
        }
    }

    companion object {
        const val TYPE_DOMAIN_BLACK = "DOMAIN_BLACK"
        const val TYPE_DOMAIN_WHITE = "DOMAIN_WHITE"
        const val TYPE_KEYWORD_BLACK = "KEYWORD_BLACK"
        const val TYPE_KEYWORD_WHITE = "KEYWORD_WHITE"
        const val TYPE_APP_BLACK = "APP_BLACK"

        private const val DOWNLOADED_HOSTS_FILE = "blocklist_downloaded.txt"
        private const val STEVEN_BLACK_PORN_URL =
            "https://raw.githubusercontent.com/StevenBlack/hosts/master/alternates/porn/hosts"
    }
}
