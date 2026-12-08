package `in`.hridayan.ashell.core.shizuku.domain

import kotlinx.coroutines.flow.StateFlow

private const val DEFAULT_EXECUTE_TIMEOUT_SECONDS = 60

/**
 * Starts processes with Shizuku privileges through the app's UserService helper.
 * Replaces the removed `Shizuku.newProcess` API.
 */
interface ShizukuCommandRunner {
    val state: StateFlow<ShizukuServiceState>

    /**
     * Starts [command] with Shizuku privileges without waiting for the helper to bind.
     *
     * Uses the helper when it is already bound; otherwise starts the command through the server's
     * legacy `newProcess` call and binds the helper in the background for later commands.
     * Missing binder and denied permission are returned as failures, never bridged.
     *
     * @param environment full environment for the child, or null to inherit the helper's environment
     * @param workingDirectory working directory for the child, or null for the helper's directory
     */
    suspend fun start(
        command: Array<String>,
        environment: Array<String>?,
        workingDirectory: String?
    ): Result<Process>

    /**
     * Binds the helper and suspends until it is ready or has failed.
     */
    suspend fun warmUp(): Result<Unit>

    /**
     * Uninstalls [packageName] directly inside the privileged Shizuku helper process over Binder IPC.
     */
    suspend fun uninstallPackage(
        packageName: String,
        userId: Int,
        keepData: Boolean,
        versionCode: Long
    ): Result<ShizukuUninstallOutcome> =
        Result.failure(UnsupportedOperationException("Direct Shizuku uninstall not supported"))

    /**
     * Runs [command] to completion inside the helper and returns what it produced.
     *
     * Unlike [start] this is a single Binder call: no file descriptors cross the process boundary
     * and nothing has to be drained on the client side, which is what short-lived callers (an AI
     * tool, a quick settings tile) actually want.
     *
     * @param timeoutSeconds the helper kills the child after this long and reports `timedOut`.
     */
    suspend fun execute(
        command: Array<String>,
        environment: Array<String>? = null,
        workingDirectory: String? = null,
        timeoutSeconds: Int = DEFAULT_EXECUTE_TIMEOUT_SECONDS,
    ): Result<ShizukuCommandOutcome> =
        Result.failure(UnsupportedOperationException("Direct Shizuku execute not supported"))

    /** The uid the helper is running as: 2000 for shell, 0 for root. */
    suspend fun privilegedUid(): Result<Int> =
        Result.failure(UnsupportedOperationException("Shizuku uid query not supported"))

    /** True when the helper was started by a rooted Shizuku server. */
    suspend fun isRoot(): Result<Boolean> =
        Result.failure(UnsupportedOperationException("Shizuku root query not supported"))
}

data class ShizukuUninstallOutcome(
    val succeeded: Boolean,
    val message: String
)

/**
 * The finished result of [ShizukuCommandRunner.execute].
 *
 * @param exitCode the child's exit status, or a negative sentinel when it never ran to completion
 * @param output stdout with stderr merged in, truncated by the helper to fit one Binder transaction
 * @param timedOut true when the helper killed the child at the requested timeout
 */
data class ShizukuCommandOutcome(
    val exitCode: Int,
    val output: String,
    val timedOut: Boolean,
)
