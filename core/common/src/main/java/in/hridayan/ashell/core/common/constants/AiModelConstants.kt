package `in`.hridayan.ashell.core.common.constants

import `in`.hridayan.ashell.core.common.domain.model.ai.LlmModel
import `in`.hridayan.ashell.core.common.domain.model.ai.ModelTier
import `in`.hridayan.ashell.core.common.domain.provider.LlmProvider

/**
 * Static model tables and last-resort seed lists for supported cloud providers.
 *
 * Every model listed here is reachable on the provider's free or entry tier. The domestic tables
 * are ordered cheapest-first so the common case answers without burning credit on a large model.
 */
object AiModelConstants {

    private val geminiQualityModels = listOf(
        LlmModel("gemini-4-hydrogen", supportsTools = true, supportsReasoning = true),
        LlmModel("gemini-flash-latest", supportsTools = true, supportsReasoning = true),
        LlmModel("gemini-3.8-flash", supportsTools = true, supportsReasoning = true),
        LlmModel("gemini-3.6-flash", supportsTools = true, supportsReasoning = false),
        LlmModel("gemini-flash-lite-latest", supportsTools = true, supportsReasoning = true),
        LlmModel("gemini-3.5-flash-lite", supportsTools = true, supportsReasoning = true),
    )

    private val geminiLiteModels = listOf(
        LlmModel("gemini-flash-lite-latest", supportsTools = true, supportsReasoning = true),
        LlmModel("gemini-3.5-flash-lite", supportsTools = true, supportsReasoning = true),
        LlmModel("gemini-3.1-flash-lite", supportsTools = true, supportsReasoning = false),
        LlmModel("gemini-4-hydrogen", supportsTools = true, supportsReasoning = true),
    )

    private val groqQualityModels = listOf(
        LlmModel("openai/gpt-oss-120b", supportsTools = true, supportsReasoning = true),
        LlmModel("llama-3.3-70b-versatile", supportsTools = true, supportsReasoning = false),
        LlmModel("openai/gpt-oss-20b", supportsTools = true, supportsReasoning = true),
        LlmModel("llama-3.1-8b-instant", supportsTools = true, supportsReasoning = false),
    )

    private val groqLiteModels = listOf(
        LlmModel("llama-3.1-8b-instant", supportsTools = true, supportsReasoning = false),
        LlmModel("openai/gpt-oss-20b", supportsTools = true, supportsReasoning = true),
    )

    val openRouterSeedModels = listOf(
        LlmModel("openrouter/free", supportsTools = true, supportsReasoning = true),
        LlmModel("qwen/qwen3.8-27b:free", supportsTools = true, supportsReasoning = true),
        LlmModel("google/gemma-4-31b-it:free", supportsTools = true, supportsReasoning = true),
        LlmModel("nvidia/nemotron-3.5-lightning:free", supportsTools = true, supportsReasoning = true),
        LlmModel("nvidia/nemotron-3-super-120b-a12b:free", supportsTools = true, supportsReasoning = true),
        LlmModel("google/gemma-4-26b-a4b-it:free", supportsTools = true, supportsReasoning = true),
    )

    private val deepSeekQualityModels = listOf(
        LlmModel("deepseek-reasoner", supportsTools = true, supportsReasoning = true),
        LlmModel("deepseek-chat", supportsTools = true, supportsReasoning = false),
    )

    private val deepSeekLiteModels = listOf(
        LlmModel("deepseek-chat", supportsTools = true, supportsReasoning = false),
        LlmModel("deepseek-reasoner", supportsTools = true, supportsReasoning = true),
    )

    private val qwenQualityModels = listOf(
        LlmModel("qwen-max", supportsTools = true, supportsReasoning = false),
        LlmModel("qwen-plus", supportsTools = true, supportsReasoning = false),
        LlmModel("qwen-turbo", supportsTools = true, supportsReasoning = false),
    )

    private val qwenLiteModels = listOf(
        LlmModel("qwen-turbo", supportsTools = true, supportsReasoning = false),
        LlmModel("qwen-plus", supportsTools = true, supportsReasoning = false),
        LlmModel("qwen-max", supportsTools = true, supportsReasoning = false),
    )

    private val glmQualityModels = listOf(
        LlmModel("glm-4-plus", supportsTools = true, supportsReasoning = false),
        LlmModel("glm-4-air", supportsTools = true, supportsReasoning = false),
        LlmModel("glm-4-flash", supportsTools = true, supportsReasoning = false),
    )

    private val glmLiteModels = listOf(
        LlmModel("glm-4-flash", supportsTools = true, supportsReasoning = false),
        LlmModel("glm-4-air", supportsTools = true, supportsReasoning = false),
        LlmModel("glm-4-plus", supportsTools = true, supportsReasoning = false),
    )

    private val kimiQualityModels = listOf(
        LlmModel("moonshot-v1-32k", supportsTools = true, supportsReasoning = false),
        LlmModel("moonshot-v1-8k", supportsTools = true, supportsReasoning = false),
    )

    private val kimiLiteModels = listOf(
        LlmModel("moonshot-v1-8k", supportsTools = true, supportsReasoning = false),
        LlmModel("moonshot-v1-32k", supportsTools = true, supportsReasoning = false),
    )

    private val siliconFlowQualityModels = listOf(
        LlmModel("deepseek-ai/DeepSeek-V3", supportsTools = true, supportsReasoning = false),
        LlmModel("Qwen/Qwen2.5-72B-Instruct", supportsTools = true, supportsReasoning = false),
    )

    private val siliconFlowLiteModels = listOf(
        LlmModel("Qwen/Qwen2.5-7B-Instruct", supportsTools = true, supportsReasoning = false),
        LlmModel("deepseek-ai/DeepSeek-V3", supportsTools = true, supportsReasoning = false),
    )

    fun models(provider: LlmProvider, tier: ModelTier): List<LlmModel> = when (provider) {
        LlmProvider.Gemini -> when (tier) {
            ModelTier.QUALITY -> geminiQualityModels
            ModelTier.LITE -> geminiLiteModels
        }

        LlmProvider.Groq -> when (tier) {
            ModelTier.QUALITY -> groqQualityModels
            ModelTier.LITE -> groqLiteModels
        }

        LlmProvider.OpenRouter -> emptyList()

        LlmProvider.DeepSeek -> when (tier) {
            ModelTier.QUALITY -> deepSeekQualityModels
            ModelTier.LITE -> deepSeekLiteModels
        }

        LlmProvider.Qwen -> when (tier) {
            ModelTier.QUALITY -> qwenQualityModels
            ModelTier.LITE -> qwenLiteModels
        }

        LlmProvider.Glm -> when (tier) {
            ModelTier.QUALITY -> glmQualityModels
            ModelTier.LITE -> glmLiteModels
        }

        LlmProvider.Kimi -> when (tier) {
            ModelTier.QUALITY -> kimiQualityModels
            ModelTier.LITE -> kimiLiteModels
        }

        LlmProvider.SiliconFlow -> when (tier) {
            ModelTier.QUALITY -> siliconFlowQualityModels
            ModelTier.LITE -> siliconFlowLiteModels
        }

        // A custom endpoint has no discoverable catalogue: the model id is whatever the user typed.
        LlmProvider.Custom -> emptyList()
    }

    fun staticChain(
        provider: LlmProvider,
        tier: ModelTier,
        toolsRequired: Boolean,
        preferReasoning: Boolean = false,
    ): List<String> {
        val eligible = models(provider, tier).filter { !toolsRequired || it.supportsTools }
        val ordered = if (preferReasoning) {
            eligible.filter { it.supportsReasoning } + eligible.filterNot { it.supportsReasoning }
        } else {
            eligible
        }
        return ordered.map { it.id }.distinct()
    }
}
