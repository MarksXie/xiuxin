package com.xiuxin.app.data.qwen

import com.xiuxin.app.domain.usecase.AnonymizedReportStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    @SerialName("max_tokens") val maxTokens: Int = 500,
    val temperature: Double = 0.6
)

@Serializable
private data class ChatMessage(
    val role: String,
    val content: String
)

@Serializable
private data class ChatResponse(
    val choices: List<ChatChoice> = emptyList()
)

@Serializable
private data class ChatChoice(
    val message: ChatMessage? = null
)

@Singleton
class QwenClient @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun generateReportSummary(
        apiKey: String,
        model: String,
        cultivationTone: Boolean,
        stats: AnonymizedReportStats
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "未配置百炼 API 密钥" }
            val toneInstruction = if (cultivationTone) {
                "可使用适度、克制的修仙意象（如境界、心魔、灵台清明等）作为比喻，保持温和理性。"
            } else {
                "使用平实温暖的现代心理学语言，不要使用修仙术语。"
            }

            val systemPrompt = buildString {
                appendLine("你是一位温和、专业、熟悉认知行为疗法（CBT）的习惯重塑导师。")
                appendLine(toneInstruction)
                appendLine("严格禁止：说教、指责、羞辱、制造恐慌、做医疗诊断，以及“第7天多巴胺恢复/90天重启”等无依据的精确生理天数论断。")
                appendLine("请严格按照以下三段结构输出，总字数控制在 300 字以内：")
                appendLine("1. 肯定进步：基于数据指出做得好的地方；")
                appendLine("2. 解读模式：结合触发标签、冲动变化与危险时段解读规律；")
                appendLine("3. 可执行建议：给出 1～2 条具体建议，若存在最高危时段，优先针对该时段建议建立“如果……就……”预案。")
            }

            val statsPayload = json.encodeToString(stats)
            val userPrompt = "以下是本周期的纯统计摘要（不含任何隐私原文）：\n$statsPayload\n请生成周期复盘寄语。"

            val reqObj = ChatRequest(
                model = model.ifBlank { "qwen-plus" },
                messages = listOf(
                    ChatMessage("system", systemPrompt),
                    ChatMessage("user", userPrompt)
                )
            )
            val body = json.encodeToString(reqObj)
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url(ENDPOINT)
                .header("Authorization", "Bearer ${apiKey.trim()}")
                .header("Content-Type", "application/json")
                .post(body)
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("接口请求失败 (${response.code}): ${raw.take(200)}")
                }
                val parsed = json.decodeFromString<ChatResponse>(raw)
                val text = parsed.choices.firstOrNull()?.message?.content?.trim()
                require(!text.isNullOrBlank()) { "千问返回内容为空" }
                text
            }
        }
    }

    companion object {
        private const val ENDPOINT =
            "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"
    }
}
