package `in`.hridayan.ashell.ai.presentation.model

import androidx.compose.runtime.Immutable

/**
 * The three settings that describe a user-supplied OpenAI-compatible endpoint.
 *
 * Kept together so the card can hand all of them to the view model in one save, before the key is
 * verified: verification reads the endpoint back from settings and would otherwise race the write.
 */
@Immutable
data class CustomEndpointInput(
    val baseUrl: String = "",
    val model: String = "",
    val headers: String = "",
) {
    companion object {
        val EMPTY = CustomEndpointInput()
    }
}
