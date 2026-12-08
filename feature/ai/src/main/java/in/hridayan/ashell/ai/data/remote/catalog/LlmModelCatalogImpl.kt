package `in`.hridayan.ashell.ai.data.remote.catalog

import `in`.hridayan.ashell.core.common.constants.AiModelConstants
import `in`.hridayan.ashell.core.common.domain.model.ai.ModelTier
import `in`.hridayan.ashell.core.common.domain.provider.LlmModelCatalog
import `in`.hridayan.ashell.core.common.domain.provider.LlmProvider
import `in`.hridayan.ashell.core.common.domain.repository.SettingsRepository
import `in`.hridayan.ashell.core.common.settings.SettingsKeys
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serves each provider's fallback chain from its live catalog, local cache, or static seed floor.
 *
 * The domestic services publish no model-listing endpoint that is worth the extra round trip, so
 * they are served from [AiModelConstants] exactly like the static tier of Gemini and Groq. The
 * custom endpoint has no catalogue at all: its chain is the single model identifier the user typed,
 * or nothing while that field is empty.
 */
@Singleton
class LlmModelCatalogImpl @Inject constructor(
    private val geminiModelCatalog: GeminiModelCatalog,
    private val groqModelCatalog: GroqModelCatalog,
    private val openRouterModelCatalog: OpenRouterModelCatalog,
    private val settingsRepository: SettingsRepository,
) : LlmModelCatalog {

    override suspend fun chain(
        provider: LlmProvider,
        tier: ModelTier,
        toolsRequired: Boolean,
        preferReasoning: Boolean,
    ): List<String> = when (provider) {
        LlmProvider.Gemini -> geminiModelCatalog.chain(tier, toolsRequired, preferReasoning)
        LlmProvider.Groq -> groqModelCatalog.chain(tier, toolsRequired, preferReasoning)
        LlmProvider.OpenRouter -> openRouterModelCatalog.chain(tier, toolsRequired, preferReasoning)

        LlmProvider.DeepSeek,
        LlmProvider.Qwen,
        LlmProvider.Glm,
        LlmProvider.Kimi,
        LlmProvider.SiliconFlow -> AiModelConstants.staticChain(
            provider = provider,
            tier = tier,
            toolsRequired = toolsRequired,
            preferReasoning = preferReasoning,
        )

        LlmProvider.Custom -> customChain()
    }

    private suspend fun customChain(): List<String> =
        settingsRepository.getString(SettingsKeys.AiCustomModel)
            .first()
            .trim()
            .takeIf { it.isNotEmpty() }
            ?.let(::listOf)
            .orEmpty()
}
