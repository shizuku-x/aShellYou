package `in`.hridayan.ashell.core.common.domain.provider

import androidx.compose.runtime.Immutable

/**
 * Represents a supported cloud LLM provider for command analysis.
 *
 * The order of [all] is load-bearing: it decides which provider is adopted when the active
 * provider's API key is deleted while other providers still hold one.
 *
 * @param id Stable identifier stored in settings persistence.
 * @param displayName Human-readable name shown in the UI.
 */
@Immutable
sealed class LlmProvider(val id: String, val displayName: String) {
    data object Gemini : LlmProvider("gemini", "Gemini (Google)")

    data object Groq : LlmProvider("groq", "Groq")

    data object OpenRouter : LlmProvider("openrouter", "OpenRouter")

    data object DeepSeek : LlmProvider("deepseek", "DeepSeek 深度求索")

    data object Qwen : LlmProvider("qwen", "通义千问 (DashScope)")

    data object Glm : LlmProvider("glm", "智谱 GLM")

    data object Kimi : LlmProvider("kimi", "Kimi (Moonshot)")

    data object SiliconFlow : LlmProvider("siliconflow", "硅基流动 (SiliconFlow)")

    /**
     * A user-supplied endpoint that speaks the OpenAI chat-completions protocol.
     *
     * Nothing about this provider is knowable ahead of time: the base URL, the model identifier,
     * the extra headers and the key all come from settings, so it holds the last place in [all] and
     * never wins the automatic adoption that runs when another provider's key is deleted — it would
     * only be adopted while unconfigured.
     */
    data object Custom : LlmProvider("custom", "自定义 API")

    companion object {
        /**
         * Domestic endpoints are listed ahead of [Custom] and after the three foreign ones: a user
         * in mainland China who deletes the last key falls through to the next reachable service
         * rather than to an endpoint that has not been configured yet.
         */
        val all: List<LlmProvider> by lazy {
            listOf(Gemini, Groq, OpenRouter, DeepSeek, Qwen, Glm, Kimi, SiliconFlow, Custom)
        }

        fun fromId(id: String): LlmProvider? = all.firstOrNull { it.id == id }
    }
}
