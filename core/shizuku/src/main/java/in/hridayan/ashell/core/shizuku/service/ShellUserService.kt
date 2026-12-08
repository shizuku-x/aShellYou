package `in`.hridayan.ashell.core.shizuku.service

import android.content.Context
import android.os.IBinder
import android.system.Os
import androidx.annotation.Keep
import ashell.core.shizuku.IShellProcess
import ashell.core.shizuku.IShellUserService
import `in`.hridayan.ashell.core.pmhelper.SystemPackageUninstaller
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

private const val ENV_SEPARATOR = '='
private const val EXIT_CODE_DESTROYED = 0
private const val ROOT_UID = 0
private const val UNKNOWN_EXIT_CODE = -1
private const val FAILED_EXIT_CODE = -2

/**
 * Output larger than this is truncated: a Binder transaction is capped at 1 MiB of shared memory,
 * and a runaway command (`logcat`, `dumpsys`) would blow past it and take the whole call down.
 */
private const val MAX_CAPTURE_CHARS = 48 * 1024
private const val PUMP_JOIN_TIMEOUT_MS = 1_000L

private const val KEY_EXIT = "exit"
private const val KEY_OUTPUT = "output"
private const val KEY_TIMED_OUT = "timedOut"

/**
 * Shizuku UserService running as the Shizuku server identity (shell or root).
 * Started by Shizuku through `app_process`; this is not an Android application process, so no
 * dependency injection or framework services are used here.
 */
class ShellUserService() : IShellUserService.Stub() {

    private val liveProcesses = CopyOnWriteArraySet<ShellProcessBinder>()

    @Keep
    @Suppress("unused")
    constructor(context: Context) : this()

    override fun newProcess(
        cmd: Array<String>,
        env: Array<String>?,
        dir: String?,
        clientToken: IBinder?
    ): IShellProcess {
        val process = startProcess(cmd, env, dir)
        val binder = ShellProcessBinder(process, clientToken) { liveProcesses.remove(it) }
        liveProcesses.add(binder)
        return binder
    }

    override fun getUid(): Int = Os.getuid()

    override fun isRoot(): Boolean = Os.getuid() == ROOT_UID

    /**
     * Runs a command once and returns everything it produced.
     *
     * stderr is merged into stdout: the two pipes have to be drained concurrently to avoid a
     * full-pipe deadlock, and a caller of this method cannot tell them apart anyway.
     */
    override fun execute(
        cmd: Array<String>,
        env: Array<String>?,
        dir: String?,
        timeoutSeconds: Int
    ): String {
        val builder = ProcessBuilder(cmd.toList()).redirectErrorStream(true)
        env?.let { applyEnvironment(builder, it) }
        dir?.let { builder.directory(File(it)) }

        val process = try {
            builder.start()
        } catch (e: IOException) {
            return outcome(FAILED_EXIT_CODE, "Could not start ${cmd.firstOrNull()}: ${e.message}", false)
        }

        val captured = StringBuilder()
        val pump = Thread { drain(process, captured) }.apply {
            isDaemon = true
            name = "shizuku-exec-drain"
        }
        pump.start()

        val finished = waitFor(process, timeoutSeconds)
        if (!finished) process.destroyForcibly()
        runCatching { pump.join(PUMP_JOIN_TIMEOUT_MS) }

        val exitCode = runCatching { process.exitValue() }.getOrDefault(UNKNOWN_EXIT_CODE)
        return outcome(exitCode, capture(captured), timedOut = !finished)
    }

    override fun uninstallPackage(
        packageName: String,
        userId: Int,
        keepData: Boolean,
        versionCode: Long
    ): String {
        val outcome = SystemPackageUninstaller.uninstall(
            packageName,
            userId,
            keepData,
            versionCode
        )
        val prefix = if (outcome.succeeded) "0:" else "1:"
        return prefix + outcome.message
    }

    override fun destroy() {
        liveProcesses.forEach { it.destroy() }
        liveProcesses.clear()
        exitProcess(EXIT_CODE_DESTROYED)
    }

    private fun waitFor(process: Process, timeoutSeconds: Int): Boolean = try {
        process.waitFor(timeoutSeconds.coerceAtLeast(1).toLong(), TimeUnit.SECONDS)
    } catch (e: InterruptedException) {
        Thread.currentThread().interrupt()
        process.destroyForcibly()
        false
    }

    private fun drain(process: Process, captured: StringBuilder) {
        runCatching {
            process.inputStream.bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    synchronized(captured) {
                        if (captured.length < MAX_CAPTURE_CHARS) {
                            captured.append(line).append('\n')
                        }
                    }
                }
            }
        }
    }

    private fun capture(captured: StringBuilder): String = synchronized(captured) {
        captured.toString()
    }

    private fun outcome(exitCode: Int, output: String, timedOut: Boolean): String = JSONObject()
        .put(KEY_EXIT, exitCode)
        .put(KEY_OUTPUT, output)
        .put(KEY_TIMED_OUT, timedOut)
        .toString()

    private fun startProcess(cmd: Array<String>, env: Array<String>?, dir: String?): Process {
        val builder = ProcessBuilder(cmd.toList())
        env?.let { applyEnvironment(builder, it) }
        dir?.let { builder.directory(File(it)) }
        return try {
            builder.start()
        } catch (e: IOException) {
            throw IllegalStateException("Could not start ${cmd.firstOrNull()}: ${e.message}", e)
        }
    }

    private fun applyEnvironment(builder: ProcessBuilder, env: Array<String>) {
        val environment = builder.environment()
        environment.clear()
        env.forEach { entry ->
            val separator = entry.indexOf(ENV_SEPARATOR)
            if (separator > 0) {
                environment[entry.substring(0, separator)] = entry.substring(separator + 1)
            }
        }
    }
}
