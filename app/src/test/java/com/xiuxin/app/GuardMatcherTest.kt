package com.xiuxin.app

import com.xiuxin.app.data.blocklist.GuardRuleSnapshot
import com.xiuxin.app.domain.model.MatchType
import com.xiuxin.app.guard.GuardMatcher
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class GuardMatcherTest {

    private val baseRules = GuardRuleSnapshot(
        blacklistedApps = setOf("com.bad.app"),
        blacklistedDomains = setOf("exampleadult.com"),
        whitelistedDomains = setOf("safe.exampleadult.com"),
        blacklistedKeywords = setOf("诱因词甲", "诱因词乙", "nsfw"),
        whitelistedKeywords = setOf("心理健康", "医学科普"),
        keywordMinHits = 2
    )

    @Test
    fun `matches app blacklist and subdomain with whitelist priority`() {
        val matcher = GuardMatcher(debounceWindowMs = 30_000L)

        val appHit = matcher.evaluate("com.bad.app", null, emptyList(), baseRules, 1000L)
        assertEquals(MatchType.APP, appHit?.matchType)

        // 白名单子域名放行
        val whiteRes = matcher.evaluate("com.android.chrome", "https://safe.exampleadult.com/page", emptyList(), baseRules, 2000L)
        assertNull(whiteRes)

        // 黑名单主域名和子域名命中
        val subHit = matcher.evaluate("com.android.chrome", "https://m.exampleadult.com/video", emptyList(), baseRules, 3000L)
        assertEquals(MatchType.DOMAIN, subHit?.matchType)
    }

    @Test
    fun `keyword matching requires min hits and respects whitelist`() {
        val matcher = GuardMatcher(debounceWindowMs = 30_000L)

        // 仅命中 1 个关键词不触发（防误伤）
        val singleHit = matcher.evaluate("com.other", null, listOf("这里有诱因词甲"), baseRules, 1000L)
        assertNull(singleHit)

        // 含白名单词语即使多个关键词也放行
        val whitelisted = matcher.evaluate("com.other", null, listOf("医学科普 诱因词甲 诱因词乙"), baseRules, 2000L)
        assertNull(whitelisted)

        // 命中 2 个关键词触发
        val multiHit = matcher.evaluate("com.other", null, listOf("诱因词甲", "诱因词乙"), baseRules, 3000L)
        assertEquals(MatchType.KEYWORD, multiHit?.matchType)
    }

    @Test
    fun `30s debounce suppresses duplicate triggers from same source`() {
        val matcher = GuardMatcher(debounceWindowMs = 30_000L)

        val first = matcher.evaluate("com.bad.app", null, emptyList(), baseRules, 10_000L)
        assertNotNull(first)

        val suppressed = matcher.evaluate("com.bad.app", null, emptyList(), baseRules, 25_000L)
        assertNull(suppressed)

        val afterWindow = matcher.evaluate("com.bad.app", null, emptyList(), baseRules, 41_000L)
        assertNotNull(afterWindow)
    }
}
