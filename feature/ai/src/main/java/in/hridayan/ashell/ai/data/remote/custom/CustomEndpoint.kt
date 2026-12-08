package `in`.hridayan.ashell.ai.data.remote.custom

import java.util.Locale

/**
 * Turns whatever the user typed under "Endpoint" into a full chat-completions URL.
 *
 * Every OpenAI-compatible server documents its own base path, and users paste all of them: a bare
 * host, a host with `/v1`, a host with `/api/paas/v4`, or the complete URL. Guessing conservatively
 * keeps all of these working without asking the user to know which shape is "correct":
 *
 * - the URL already contains `/chat/completions` → used as is
 * - the path ends in a version segment (`/v1`, `/v4`, `/v1beta`) → `/chat/completions` appended
 * - anything else (a bare host, `/api`) → `/v1/chat/completions` appended
 */
internal object CustomEndpointUrl {

    private const val CHAT_COMPLETIONS_SUFFIX = "/chat/completions"
    private const val DEFAULT_VERSION_PREFIX = "/v1"
    private const val FRAGMENT_MARKER = '#'

    /** `/v1`, `/v4`, `/v1beta`, `/v1beta2` at the end of the path. */
    private val VERSIONED_PATH = Regex("""^.*/v\d+(?:beta\d*)?/?$""", RegexOption.IGNORE_CASE)

    fun resolve(raw: String): String {
        val withoutFragment = raw.trim().substringBefore(FRAGMENT_MARKER)
        val normalized = withoutFragment.trimEnd('/')
        if (normalized.isEmpty()) return ""

        return when {
            normalized.contains(CHAT_COMPLETIONS_SUFFIX, ignoreCase = true) -> normalized
            VERSIONED_PATH.matches(normalized) -> normalized + CHAT_COMPLETIONS_SUFFIX
            else -> normalized + DEFAULT_VERSION_PREFIX + CHAT_COMPLETIONS_SUFFIX
        }
    }
}

/**
 * Parses the optional extra-header block, one `Name: value` per line.
 *
 * Headers the transport owns are dropped rather than passed through: a pasted `Authorization` or
 * `Content-Type` would otherwise fight the values the client sets and produce a request no server
 * accepts.
 */
internal object CustomHeaderLines {

    private const val MAX_HEADERS = 16
    private const val NAME_VALUE_SEPARATOR = ':'
    private const val COMMENT_PREFIX = "#"

    private val RESERVED_HEADERS = setOf(
        "authorization",
        "content-type",
        "content-length",
        "host",
        "accept",
    )

    fun parse(raw: String): Map<String, String> = raw
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith(COMMENT_PREFIX) }
        .mapNotNull(::toEntry)
        .filterNot { (name, _) -> name.lowercase(Locale.US) in RESERVED_HEADERS }
        .distinctBy { (name, _) -> name.lowercase(Locale.US) }
        .take(MAX_HEADERS)
        .toMap()

    private fun toEntry(line: String): Pair<String, String>? {
        val separator = line.indexOf(NAME_VALUE_SEPARATOR)
        if (separator <= 0) return null

        val name = line.substring(0, separator).trim()
        val value = line.substring(separator + 1).trim()
        return if (name.isNotEmpty() && value.isNotEmpty()) name to value else null
    }
}
