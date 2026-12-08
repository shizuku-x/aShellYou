package `in`.hridayan.ashell.ai.data.remote.custom

import `in`.hridayan.ashell.ai.data.remote.openai.OpenAiCompatibleConfig
import `in`.hridayan.ashell.ai.data.remote.openai.OpenAiCompatibleConfigSource
import `in`.hridayan.ashell.core.common.domain.provider.LlmProvider
import `in`.hridayan.ashell.core.common.domain.repository.SettingsRepository
import `in`.hridayan.ashell.core.common.settings.SettingsKeys
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Builds the transport config for the user-supplied endpoint from settings, on every request.
 *
 * An empty endpoint resolves to an empty URL; the request then fails as a network error, which is
 * what the user sees when the provider was selected without being configured.
 */
@Singleton
class CustomProviderConfigSource @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : OpenAiCompatibleConfigSource {

    override suspend fun current(): OpenAiCompatibleConfig {
        val baseUrl = settingsRepository.getString(SettingsKeys.AiCustomBaseUrl).first()
        val headerLines = settingsRepository.getString(SettingsKeys.AiCustomHeaders).first()

        return OpenAiCompatibleConfig(
            provider = LlmProvider.Custom,
            chatCompletionsUrl = CustomEndpointUrl.resolve(baseUrl),
            extraHeaders = CustomHeaderLines.parse(headerLines),
        )
    }
}
