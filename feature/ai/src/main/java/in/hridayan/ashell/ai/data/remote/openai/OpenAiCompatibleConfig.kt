package `in`.hridayan.ashell.ai.data.remote.openai

import `in`.hridayan.ashell.core.common.constants.UrlConst
import `in`.hridayan.ashell.core.common.domain.provider.LlmProvider

/**
 * Everything that differs between two providers speaking the OpenAI chat-completions protocol.
 *
 * Groq, OpenRouter, the domestic services and any user-supplied endpoint share request shapes,
 * tool-call semantics and SSE framing, so they share a client. Only the endpoint, the attribution
 * headers and a handful of error dialects differ.
 */
data class OpenAiCompatibleConfig(
    val provider: LlmProvider,
    val chatCompletionsUrl: String,
    val extraHeaders: Map<String, String> = emptyMap(),
) {
    companion object {
        private const val GROQ_CHAT_COMPLETIONS_URL =
            "https://api.groq.com/openai/v1/chat/completions"
        private const val OPENROUTER_CHAT_COMPLETIONS_URL =
            "https://openrouter.ai/api/v1/chat/completions"

        // Domestic services: every one of them documents an OpenAI-compatible surface, so no
        // separate client is needed — only the endpoint differs.
        private const val DEEPSEEK_CHAT_COMPLETIONS_URL =
            "https://api.deepseek.com/v1/chat/completions"
        private const val QWEN_CHAT_COMPLETIONS_URL =
            "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"
        private const val GLM_CHAT_COMPLETIONS_URL =
            "https://open.bigmodel.cn/api/paas/v4/chat/completions"
        private const val KIMI_CHAT_COMPLETIONS_URL =
            "https://api.moonshot.cn/v1/chat/completions"
        private const val SILICONFLOW_CHAT_COMPLETIONS_URL =
            "https://api.siliconflow.cn/v1/chat/completions"

        private const val HEADER_REFERER = "HTTP-Referer"
        private const val HEADER_TITLE = "X-Title"
        private const val APP_TITLE = "aShell You"

        val Groq = OpenAiCompatibleConfig(
            provider = LlmProvider.Groq,
            chatCompletionsUrl = GROQ_CHAT_COMPLETIONS_URL,
        )

        val OpenRouter = OpenAiCompatibleConfig(
            provider = LlmProvider.OpenRouter,
            chatCompletionsUrl = OPENROUTER_CHAT_COMPLETIONS_URL,
            extraHeaders = mapOf(
                HEADER_REFERER to UrlConst.URL_GITHUB_REPO,
                HEADER_TITLE to APP_TITLE,
            ),
        )

        val DeepSeek = OpenAiCompatibleConfig(
            provider = LlmProvider.DeepSeek,
            chatCompletionsUrl = DEEPSEEK_CHAT_COMPLETIONS_URL,
        )

        val Qwen = OpenAiCompatibleConfig(
            provider = LlmProvider.Qwen,
            chatCompletionsUrl = QWEN_CHAT_COMPLETIONS_URL,
        )

        val Glm = OpenAiCompatibleConfig(
            provider = LlmProvider.Glm,
            chatCompletionsUrl = GLM_CHAT_COMPLETIONS_URL,
        )

        val Kimi = OpenAiCompatibleConfig(
            provider = LlmProvider.Kimi,
            chatCompletionsUrl = KIMI_CHAT_COMPLETIONS_URL,
        )

        val SiliconFlow = OpenAiCompatibleConfig(
            provider = LlmProvider.SiliconFlow,
            chatCompletionsUrl = SILICONFLOW_CHAT_COMPLETIONS_URL,
        )
    }
}

/**
 * Supplies the config for one request.
 *
 * The custom endpoint's URL and headers live in settings and can change at any moment, so the
 * client asks for the config per call instead of capturing it once at construction time.
 */
interface OpenAiCompatibleConfigSource {
    suspend fun current(): OpenAiCompatibleConfig
}
