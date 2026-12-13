package com.xiuxin.app

import com.xiuxin.app.data.backup.BackupCrypto
import com.xiuxin.app.data.backup.BackupPayload
import com.xiuxin.app.data.backup.BackupSettingsDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import javax.crypto.AEADBadTagException

class BackupCryptoTest {

    @Test
    fun `argon2id and pbkdf2 round trip succeeds and wrong password fails`() {
        val plain = "{\"hello\":\"修心加密测试\",\"count\":42}".toByteArray(Charsets.UTF_8)

        val encArgon2 = BackupCrypto.encrypt(plain, "strong-pass-123", useArgon2 = true)
        val decArgon2 = BackupCrypto.decrypt(encArgon2, "strong-pass-123")
        assertArrayEquals(plain, decArgon2)

        val encPbkdf2 = BackupCrypto.encrypt(plain, "strong-pass-123", useArgon2 = false)
        val decPbkdf2 = BackupCrypto.decrypt(encPbkdf2, "strong-pass-123")
        assertArrayEquals(plain, decPbkdf2)

        assertThrows(AEADBadTagException::class.java) {
            BackupCrypto.decrypt(encArgon2, "wrong-password")
        }
    }

    @Test
    fun `backup payload never includes qwen api key`() {
        val payload = BackupPayload(
            exportedAt = 123456L,
            settings = BackupSettingsDto(
                themeMode = "STARRY",
                disguiseIcon = "default",
                onboardingCompleted = true,
                firstInstallMillis = 1000L,
                preDemotionLevelIndex = null,
                consecutiveHealingsWithoutDemotion = 0,
                remindCheckIn = true,
                checkInHour = 21,
                checkInMinute = 30,
                remindIfThen = true,
                remindHighRisk = true,
                remindHealing = true,
                remindReport = true,
                remindMilestone = false,
                qwenModel = "qwen-plus",
                qwenCultivationTone = true,
                keywordMinHits = 2
            ),
            xpEvents = emptyList(),
            relapses = emptyList(),
            chainAnalyses = emptyList(),
            cracks = emptyList(),
            healings = emptyList(),
            sosSessions = emptyList(),
            checkIns = emptyList(),
            thoughtRecords = emptyList(),
            riskSituations = emptyList(),
            ifThenPlans = emptyList(),
            replacements = emptyList(),
            futureLetters = emptyList(),
            journals = emptyList(),
            blockLogs = emptyList(),
            badgeUnlocks = emptyList(),
            reports = emptyList(),
            userValues = emptyList(),
            prosCons = null,
            guardRules = emptyList()
        )
        val serialized = Json.encodeToString(payload)
        assertFalse(serialized.contains("apiKey", ignoreCase = true))
        assertFalse(serialized.contains("sk-", ignoreCase = true))
    }
}
