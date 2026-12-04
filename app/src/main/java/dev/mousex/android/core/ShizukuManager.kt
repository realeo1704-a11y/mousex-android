package dev.mousex.android.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import moe.shizuku.server.IShizukuService
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuBinderWrapper

enum class ShizukuState {
    NOT_INSTALLED,
    NOT_RUNNING,
    PERMISSION_REQUIRED,
    READY
}

data class ShellResult(
    val code: Int,
    val stdout: String,
    val stderr: String
) {
    val summary: String
        get() = when {
            stdout.isNotBlank() -> stdout
            stderr.isNotBlank() -> stderr
            code == 0 -> "OK"
            else -> "Codice di uscita " + code
        }
}

/**
 * Tiny Shizuku client. Shizuku runs commands with the shell UID, which lets
 * MouseX change system settings and send key events without root.
 */
object ShizukuManager {

    private const val PERMISSION_REQUEST_CODE = 4711
    private const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"

    private val _state = MutableStateFlow(ShizukuState.NOT_INSTALLED)
    val state: StateFlow<ShizukuState> = _state.asStateFlow()

    private var context: Context? = null
    private var listening = false

    fun init(context: Context) {
        this.context = context.applicationContext
        if (!listening) {
            listening = true
            runCatching {
                Shizuku.addBinderReceivedListenerSticky { refresh() }
                Shizuku.addBinderDeadListener { refresh() }
                Shizuku.addRequestPermissionResultListener { requestCode, _ ->
                    if (requestCode == PERMISSION_REQUEST_CODE) refresh()
                }
            }
        }
        refresh()
    }

    fun refresh() {
        val ctx = context
        _state.value = when {
            ctx == null -> ShizukuState.NOT_INSTALLED
            !isInstalled(ctx) -> ShizukuState.NOT_INSTALLED
            !isBinderAlive() -> ShizukuState.NOT_RUNNING
            hasPermission() -> ShizukuState.READY
            else -> ShizukuState.PERMISSION_REQUIRED
        }
    }

    fun requestPermission() {
        runCatching { Shizuku.requestPermission(PERMISSION_REQUEST_CODE) }
            .onFailure { refresh() }
    }

    fun isInstalled(context: Context): Boolean = runCatching {
        context.packageManager.getPackageInfo(SHIZUKU_PACKAGE, 0)
        true
    }.getOrDefault(false)

    fun isBinderAlive(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    suspend fun exec(command: String): ShellResult = withContext(Dispatchers.IO) {
        if (command.isBlank()) {
            return@withContext ShellResult(-1, "", "Comando vuoto")
        }
        if (!isBinderAlive() || !hasPermission()) {
            return@withContext ShellResult(-1, "", "Shizuku non disponibile o non autorizzato")
        }
        runCatching {
            val binder = Shizuku.getBinder()
                ?: throw IllegalStateException("Binder Shizuku non disponibile")
            val service = IShizukuService.Stub.asInterface(ShizukuBinderWrapper(binder))
            val remote = service.newProcess(arrayOf("sh", "-c", command), null, null)
            val stdout = ParcelFileDescriptor.AutoCloseInputStream(remote.inputStream)
                .bufferedReader().use { it.readText() }.trim()
            val stderr = ParcelFileDescriptor.AutoCloseInputStream(remote.errorStream)
                .bufferedReader().use { it.readText() }.trim()
            val code = remote.waitFor()
            ShellResult(code, stdout, stderr)
        }.getOrElse { error ->
            ShellResult(-1, "", error.message ?: error.javaClass.simpleName)
        }
    }
}
