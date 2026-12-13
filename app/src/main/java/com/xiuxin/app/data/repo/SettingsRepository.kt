package com.xiuxin.app.data.repo

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.xiuxin.app.core.crypto.KeystoreCrypto
import com.xiuxin.app.core.icon.DisguiseIcon
import com.xiuxin.app.core.theme.ThemeMode
import com.xiuxin.app.domain.repository.DomainSettingsGateway
import com.xiuxin.app.domain.repository.DomainSettingsSnapshot
import com.xiuxin.app.overlay.FloatingOrbMath
import com.xiuxin.app.overlay.FloatingOrbSize
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "xiuxin_settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.STARRY,
    val disguiseIcon: DisguiseIcon = DisguiseIcon.DEFAULT,
    val onboardingCompleted: Boolean = false,
    val firstInstallMillis: Long = 0L,
    val remindCheckIn: Boolean = true,
    val checkInHour: Int = 21,
    val checkInMinute: Int = 30,
    val remindIfThen: Boolean = true,
    val remindHighRisk: Boolean = true,
    val remindHealing: Boolean = true,
    val remindReport: Boolean = true,
    val remindMilestone: Boolean = false,
    val qwenEnabled: Boolean = false,
    val qwenModel: String = "qwen-plus",
    val qwenCultivationTone: Boolean = true,
    val hasQwenApiKey: Boolean = false,
    val keywordMinHits: Int = 2,
    val browserViewIdOverrides: Map<String, String> = emptyMap(),
    val autoBackupEnabled: Boolean = false,
    val hasAutoBackupPassword: Boolean = false,
    val lastBlocklistUpdateMillis: Long = 0L,
    val highRiskSlotsJson: String = "[]",
    val floatingOrbEnabled: Boolean = false,
    val floatingOrbSize: FloatingOrbSize = FloatingOrbSize.MEDIUM,
    val floatingOrbIdleAlpha: Float = FloatingOrbMath.DEFAULT_IDLE_ALPHA,
    val floatingOrbLeftEdge: Boolean = false,
    val floatingOrbYRatio: Float = 0.38f
)

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val crypto: KeystoreCrypto
) : DomainSettingsGateway {

    private val ds = context.dataStore
    private val json = Json { ignoreUnknownKeys = true }

    val settingsFlow: Flow<AppSettings> = ds.data.map { prefs ->
        val overridesRaw = prefs[KEY_BROWSER_OVERRIDES]
        val overrides = if (overridesRaw.isNullOrBlank()) {
            emptyMap()
        } else {
            runCatching { json.decodeFromString<Map<String, String>>(overridesRaw) }
                .getOrDefault(emptyMap())
        }
        AppSettings(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[KEY_THEME_MODE] ?: ThemeMode.STARRY.name)
            }.getOrDefault(ThemeMode.STARRY),
            disguiseIcon = DisguiseIcon.fromId(prefs[KEY_DISGUISE_ICON] ?: DisguiseIcon.DEFAULT.id),
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            firstInstallMillis = prefs[KEY_FIRST_INSTALL] ?: 0L,
            remindCheckIn = prefs[KEY_REMIND_CHECKIN] ?: true,
            checkInHour = prefs[KEY_CHECKIN_HOUR] ?: 21,
            checkInMinute = prefs[KEY_CHECKIN_MINUTE] ?: 30,
            remindIfThen = prefs[KEY_REMIND_IF_THEN] ?: true,
            remindHighRisk = prefs[KEY_REMIND_HIGH_RISK] ?: true,
            remindHealing = prefs[KEY_REMIND_HEALING] ?: true,
            remindReport = prefs[KEY_REMIND_REPORT] ?: true,
            remindMilestone = prefs[KEY_REMIND_MILESTONE] ?: false,
            qwenEnabled = prefs[KEY_QWEN_ENABLED] ?: false,
            qwenModel = prefs[KEY_QWEN_MODEL] ?: "qwen-plus",
            qwenCultivationTone = prefs[KEY_QWEN_TONE] ?: true,
            hasQwenApiKey = !prefs[KEY_QWEN_API_KEY_ENC].isNullOrBlank(),
            keywordMinHits = prefs[KEY_KEYWORD_MIN_HITS] ?: 2,
            browserViewIdOverrides = overrides,
            autoBackupEnabled = prefs[KEY_AUTO_BACKUP_ENABLED] ?: false,
            hasAutoBackupPassword = !prefs[KEY_AUTO_BACKUP_PWD_ENC].isNullOrBlank(),
            lastBlocklistUpdateMillis = prefs[KEY_LAST_BLOCKLIST_UPDATE] ?: 0L,
            highRiskSlotsJson = prefs[KEY_HIGH_RISK_SLOTS] ?: "[]",
            floatingOrbEnabled = prefs[KEY_FLOATING_ORB_ENABLED] ?: false,
            floatingOrbSize = FloatingOrbSize.fromId(prefs[KEY_FLOATING_ORB_SIZE] ?: FloatingOrbSize.MEDIUM.id),
            floatingOrbIdleAlpha = FloatingOrbMath.clampIdleAlpha(
                prefs[KEY_FLOATING_ORB_ALPHA] ?: FloatingOrbMath.DEFAULT_IDLE_ALPHA
            ),
            floatingOrbLeftEdge = prefs[KEY_FLOATING_ORB_LEFT_EDGE] ?: false,
            floatingOrbYRatio = (prefs[KEY_FLOATING_ORB_Y_RATIO] ?: 0.38f).coerceIn(0.05f, 0.85f)
        )
    }

    suspend fun ensureFirstInstallInitialized(nowMillis: Long) {
        ds.edit { prefs ->
            if ((prefs[KEY_FIRST_INSTALL] ?: 0L) == 0L) {
                prefs[KEY_FIRST_INSTALL] = nowMillis
            }
        }
    }

    override suspend fun getSnapshot(): DomainSettingsSnapshot {
        val prefs = ds.data.first()
        val firstInstall = prefs[KEY_FIRST_INSTALL] ?: System.currentTimeMillis()
        return DomainSettingsSnapshot(
            firstInstallMillis = firstInstall,
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            preDemotionLevelIndex = prefs[KEY_PRE_DEMOTION_LEVEL]?.takeIf { it >= 0 },
            consecutiveHealingsWithoutDemotion = prefs[KEY_CONSECUTIVE_HEALINGS] ?: 0,
            reportViewed = prefs[KEY_REPORT_VIEWED] ?: false
        )
    }

    override suspend fun setPreDemotionLevelIndex(levelIndex: Int?) {
        ds.edit { prefs ->
            prefs[KEY_PRE_DEMOTION_LEVEL] = levelIndex ?: -1
        }
    }

    override suspend fun setConsecutiveHealingsWithoutDemotion(count: Int) {
        ds.edit { prefs ->
            prefs[KEY_CONSECUTIVE_HEALINGS] = count.coerceAtLeast(0)
        }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        ds.edit { prefs ->
            prefs[KEY_ONBOARDING_DONE] = completed
        }
    }

    override suspend fun setReportViewed(viewed: Boolean) {
        ds.edit { prefs ->
            prefs[KEY_REPORT_VIEWED] = viewed
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        ds.edit { it[KEY_THEME_MODE] = mode.name }
    }

    suspend fun setDisguiseIcon(icon: DisguiseIcon) {
        ds.edit { it[KEY_DISGUISE_ICON] = icon.id }
    }

    suspend fun setReminderSwitches(
        checkIn: Boolean? = null,
        checkInHour: Int? = null,
        checkInMinute: Int? = null,
        ifThen: Boolean? = null,
        highRisk: Boolean? = null,
        healing: Boolean? = null,
        report: Boolean? = null,
        milestone: Boolean? = null
    ) {
        ds.edit { prefs ->
            checkIn?.let { prefs[KEY_REMIND_CHECKIN] = it }
            checkInHour?.let { prefs[KEY_CHECKIN_HOUR] = it.coerceIn(0, 23) }
            checkInMinute?.let { prefs[KEY_CHECKIN_MINUTE] = it.coerceIn(0, 59) }
            ifThen?.let { prefs[KEY_REMIND_IF_THEN] = it }
            highRisk?.let { prefs[KEY_REMIND_HIGH_RISK] = it }
            healing?.let { prefs[KEY_REMIND_HEALING] = it }
            report?.let { prefs[KEY_REMIND_REPORT] = it }
            milestone?.let { prefs[KEY_REMIND_MILESTONE] = it }
        }
    }

    suspend fun setQwenConfig(
        enabled: Boolean? = null,
        model: String? = null,
        cultivationTone: Boolean? = null,
        apiKeyPlain: String? = null
    ) {
        ds.edit { prefs ->
            enabled?.let { prefs[KEY_QWEN_ENABLED] = it }
            model?.let { prefs[KEY_QWEN_MODEL] = it.trim().ifBlank { "qwen-plus" } }
            cultivationTone?.let { prefs[KEY_QWEN_TONE] = it }
            if (apiKeyPlain != null) {
                if (apiKeyPlain.isBlank()) {
                    prefs.remove(KEY_QWEN_API_KEY_ENC)
                } else {
                    prefs[KEY_QWEN_API_KEY_ENC] = crypto.encryptSecret(apiKeyPlain.trim())
                }
            }
        }
    }

    suspend fun getQwenApiKeyDecrypted(): String? {
        val enc = ds.data.first()[KEY_QWEN_API_KEY_ENC] ?: return null
        return runCatching { crypto.decryptSecret(enc) }.getOrNull()
    }

    suspend fun setKeywordMinHits(hits: Int) {
        ds.edit { it[KEY_KEYWORD_MIN_HITS] = hits.coerceIn(1, 5) }
    }

    suspend fun setBrowserViewIdOverride(pkg: String, viewId: String) {
        ds.edit { prefs ->
            val current = prefs[KEY_BROWSER_OVERRIDES]?.let {
                runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrDefault(emptyMap())
            } ?: emptyMap()
            val mutable = current.toMutableMap()
            if (viewId.isBlank()) mutable.remove(pkg) else mutable[pkg] = viewId.trim()
            prefs[KEY_BROWSER_OVERRIDES] = json.encodeToString(mutable)
        }
    }

    suspend fun setAutoBackupConfig(enabled: Boolean, passwordPlain: String? = null) {
        ds.edit { prefs ->
            prefs[KEY_AUTO_BACKUP_ENABLED] = enabled
            if (!passwordPlain.isNullOrBlank()) {
                prefs[KEY_AUTO_BACKUP_PWD_ENC] = crypto.encryptSecret(passwordPlain)
            }
        }
    }

    suspend fun getAutoBackupPasswordDecrypted(): String? {
        val enc = ds.data.first()[KEY_AUTO_BACKUP_PWD_ENC] ?: return null
        return runCatching { crypto.decryptSecret(enc) }.getOrNull()
    }

    suspend fun setLastBlocklistUpdateMillis(ts: Long) {
        ds.edit { it[KEY_LAST_BLOCKLIST_UPDATE] = ts }
    }

    suspend fun setHighRiskSlotsJson(raw: String) {
        ds.edit { it[KEY_HIGH_RISK_SLOTS] = raw }
    }

    suspend fun setFloatingOrbEnabled(enabled: Boolean) {
        ds.edit { it[KEY_FLOATING_ORB_ENABLED] = enabled }
    }

    suspend fun setFloatingOrbSize(size: FloatingOrbSize) {
        ds.edit { it[KEY_FLOATING_ORB_SIZE] = size.id }
    }

    suspend fun setFloatingOrbIdleAlpha(alpha: Float) {
        ds.edit { it[KEY_FLOATING_ORB_ALPHA] = FloatingOrbMath.clampIdleAlpha(alpha) }
    }

    suspend fun setFloatingOrbPosition(isLeftEdge: Boolean, yRatio: Float) {
        ds.edit {
            it[KEY_FLOATING_ORB_LEFT_EDGE] = isLeftEdge
            it[KEY_FLOATING_ORB_Y_RATIO] = yRatio.coerceIn(0.05f, 0.85f)
        }
    }

    companion object {
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_DISGUISE_ICON = stringPreferencesKey("disguise_icon")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        private val KEY_FIRST_INSTALL = longPreferencesKey("first_install_millis")
        private val KEY_PRE_DEMOTION_LEVEL = intPreferencesKey("pre_demotion_level")
        private val KEY_CONSECUTIVE_HEALINGS = intPreferencesKey("consecutive_healings")
        private val KEY_REPORT_VIEWED = booleanPreferencesKey("report_viewed")

        private val KEY_REMIND_CHECKIN = booleanPreferencesKey("remind_checkin")
        private val KEY_CHECKIN_HOUR = intPreferencesKey("checkin_hour")
        private val KEY_CHECKIN_MINUTE = intPreferencesKey("checkin_minute")
        private val KEY_REMIND_IF_THEN = booleanPreferencesKey("remind_if_then")
        private val KEY_REMIND_HIGH_RISK = booleanPreferencesKey("remind_high_risk")
        private val KEY_REMIND_HEALING = booleanPreferencesKey("remind_healing")
        private val KEY_REMIND_REPORT = booleanPreferencesKey("remind_report")
        private val KEY_REMIND_MILESTONE = booleanPreferencesKey("remind_milestone")

        private val KEY_QWEN_ENABLED = booleanPreferencesKey("qwen_enabled")
        private val KEY_QWEN_MODEL = stringPreferencesKey("qwen_model")
        private val KEY_QWEN_TONE = booleanPreferencesKey("qwen_tone")
        private val KEY_QWEN_API_KEY_ENC = stringPreferencesKey("qwen_api_key_enc")

        private val KEY_KEYWORD_MIN_HITS = intPreferencesKey("keyword_min_hits")
        private val KEY_BROWSER_OVERRIDES = stringPreferencesKey("browser_overrides")
        private val KEY_AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        private val KEY_AUTO_BACKUP_PWD_ENC = stringPreferencesKey("auto_backup_pwd_enc")
        private val KEY_LAST_BLOCKLIST_UPDATE = longPreferencesKey("last_blocklist_update")
        private val KEY_HIGH_RISK_SLOTS = stringPreferencesKey("high_risk_slots")
        private val KEY_FLOATING_ORB_ENABLED = booleanPreferencesKey("floating_orb_enabled")
        private val KEY_FLOATING_ORB_SIZE = stringPreferencesKey("floating_orb_size")
        private val KEY_FLOATING_ORB_ALPHA = floatPreferencesKey("floating_orb_alpha")
        private val KEY_FLOATING_ORB_LEFT_EDGE = booleanPreferencesKey("floating_orb_left_edge")
        private val KEY_FLOATING_ORB_Y_RATIO = floatPreferencesKey("floating_orb_y_ratio")
    }
}
