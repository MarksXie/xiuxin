package com.xiuxin.app.guard

import android.view.accessibility.AccessibilityNodeInfo

interface BrowserAdapter {
    val packageNames: Set<String>
    val defaultUrlBarViewIds: List<String>

    fun extractUrl(root: AccessibilityNodeInfo, pkg: String, overrideViewId: String?): String? {
        val candidateIds = buildList {
            if (!overrideViewId.isNullOrBlank()) add(overrideViewId)
            addAll(defaultUrlBarViewIds)
        }
        for (viewId in candidateIds) {
            val fullId = if (viewId.contains(":id/")) viewId else "$pkg:id/$viewId"
            val nodes = runCatching { root.findAccessibilityNodeInfosByViewId(fullId) }.getOrNull()
            val text = nodes?.firstOrNull()?.text?.toString()?.trim()
            if (!text.isNullOrBlank() && looksLikeUrlOrDomain(text)) {
                return text
            }
        }
        return null
    }

    companion object {
        fun looksLikeUrlOrDomain(text: String): Boolean {
            if (text.contains(' ')) return false
            return text.startsWith("http://", ignoreCase = true) ||
                text.startsWith("https://", ignoreCase = true) ||
                (text.contains('.') && text.length in 4..200)
        }
    }
}

object ChromeAdapter : BrowserAdapter {
    override val packageNames = setOf("com.android.chrome", "com.chrome.beta", "com.chrome.dev")
    override val defaultUrlBarViewIds = listOf("url_bar")
}

object EdgeAdapter : BrowserAdapter {
    override val packageNames = setOf("com.microsoft.emmx")
    override val defaultUrlBarViewIds = listOf("url_bar")
}

object ViaAdapter : BrowserAdapter {
    override val packageNames = setOf("mark.via", "mark.via.gp")
    override val defaultUrlBarViewIds = listOf("url_bar", "aw", "f")
}

object QuarkAdapter : BrowserAdapter {
    override val packageNames = setOf("com.quark.browser")
    override val defaultUrlBarViewIds = listOf("url_input", "search_edit", "url_bar")
}

object BrowserAdapterRegistry {
    private val adapters: List<BrowserAdapter> = listOf(
        ChromeAdapter,
        EdgeAdapter,
        ViaAdapter,
        QuarkAdapter
    )

    fun findAdapter(packageName: String): BrowserAdapter? {
        return adapters.firstOrNull { packageName in it.packageNames }
    }

    val supportedBrowsersSummary: List<Pair<String, String>> = listOf(
        "com.android.chrome" to "Chrome",
        "com.microsoft.emmx" to "Edge",
        "mark.via.gp" to "Via",
        "com.quark.browser" to "夸克"
    )
}
