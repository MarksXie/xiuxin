package com.xiuxin.app.guard

import com.xiuxin.app.data.blocklist.GuardRuleSnapshot
import com.xiuxin.app.domain.model.MatchType
import java.net.URI

data class GuardMatchResult(
    val matchType: MatchType,
    val sourcePkg: String,
    val sourceKey: String
)

class GuardMatcher(
    private val debounceWindowMs: Long = 30_000L
) {
    private val lastTriggeredAt = mutableMapOf<String, Long>()

    fun evaluate(
        packageName: String,
        extractedUrl: String?,
        pageTexts: List<String>,
        rules: GuardRuleSnapshot,
        nowMillis: Long
    ): GuardMatchResult? {
        if (packageName.isBlank()) return null

        // 1. 命中自定义 App 名单
        if (packageName in rules.blacklistedApps) {
            return applyDebounce(
                GuardMatchResult(MatchType.APP, packageName, "app:$packageName"),
                nowMillis
            )
        }

        // 2. 已适配浏览器读取地址栏域名
        if (!extractedUrl.isNullOrBlank()) {
            val host = extractHost(extractedUrl)
            if (host != null && !isDomainMatched(host, rules.whitelistedDomains)) {
                if (isDomainMatched(host, rules.blacklistedDomains)) {
                    return applyDebounce(
                        GuardMatchResult(MatchType.DOMAIN, packageName, "domain:$host"),
                        nowMillis
                    )
                }
            }
        }

        // 3. 关键词兜底识别（含白名单与最少命中次数防误伤）
        if (pageTexts.isNotEmpty() && rules.blacklistedKeywords.isNotEmpty()) {
            val combined = pageTexts.joinToString("\n").lowercase()
            if (rules.whitelistedKeywords.any { it.isNotBlank() && combined.contains(it) }) {
                return null
            }
            var hits = 0
            for (kw in rules.blacklistedKeywords) {
                if (kw.isNotBlank() && combined.contains(kw)) {
                    hits++
                    if (hits >= rules.keywordMinHits.coerceAtLeast(1)) {
                        return applyDebounce(
                            GuardMatchResult(MatchType.KEYWORD, packageName, "kw:$packageName"),
                            nowMillis
                        )
                    }
                }
            }
        }

        return null
    }

    private fun applyDebounce(candidate: GuardMatchResult, nowMillis: Long): GuardMatchResult? {
        val last = lastTriggeredAt[candidate.sourceKey]
        if (last != null && nowMillis - last < debounceWindowMs) {
            return null
        }
        lastTriggeredAt[candidate.sourceKey] = nowMillis
        return candidate
    }

    companion object {
        fun extractHost(rawUrl: String): String? {
            val normalized = rawUrl.trim().let {
                if (it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)) {
                    it
                } else {
                    "https://$it"
                }
            }
            val host = runCatching { URI(normalized).host }.getOrNull()?.lowercase()?.trimEnd('.')
                ?: return null
            return host.removePrefix("www.")
        }

        fun isDomainMatched(host: String, domainSet: Set<String>): Boolean {
            if (domainSet.isEmpty()) return false
            var current: String? = host.lowercase()
            while (current != null && current.contains('.')) {
                if (current in domainSet) return true
                val dot = current.indexOf('.')
                current = if (dot >= 0 && dot + 1 < current.length) current.substring(dot + 1) else null
            }
            return false
        }
    }
}
