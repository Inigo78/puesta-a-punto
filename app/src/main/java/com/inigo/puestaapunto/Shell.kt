package com.inigo.puestaapunto

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess

data class CmdResult(val code: Int, val out: String, val err: String) {
    val ok: Boolean get() = code == 0 && !out.contains("Failure") && !err.contains("Failure")
    val message: String get() = (err.ifBlank { out }).ifBlank { "código $code" }
}

/** Ejecuta comandos con permisos de ADB a través de Shizuku. */
object Shell {
    enum class State { NOT_RUNNING, NO_PERMISSION, READY }

    fun state(): State = try {
        when {
            !Shizuku.pingBinder() || Shizuku.isPreV11() -> State.NOT_RUNNING
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> State.READY
            else -> State.NO_PERMISSION
        }
    } catch (e: Throwable) {
        State.NOT_RUNNING
    }

    // Shizuku.newProcess es privado en la API 13; se usa por reflexión (lo hacen muchas apps).
    private val newProcess by lazy {
        Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        ).apply { isAccessible = true }
    }

    fun run(cmd: String): CmdResult = try {
        val p = newProcess.invoke(null, arrayOf("sh", "-c", cmd), null, null) as ShizukuRemoteProcess
        val out = p.inputStream.bufferedReader().readText()
        val err = p.errorStream.bufferedReader().readText()
        val code = p.waitFor()
        CmdResult(code, out.trim(), err.trim())
    } catch (e: Throwable) {
        CmdResult(-1, "", e.cause?.message ?: e.message ?: e.toString())
    }

    suspend fun runIO(cmd: String): CmdResult = withContext(Dispatchers.IO) { run(cmd) }

    /** Paquetes presentes en el sistema (incluidos los quitados) y los que están activos. */
    suspend fun packages(): Pair<Set<String>, Set<String>> = withContext(Dispatchers.IO) {
        fun parse(s: String) = s.lines()
            .map { it.removePrefix("package:").trim() }
            .filter { it.isNotEmpty() }
            .toSet()
        parse(run("pm list packages -u").out) to parse(run("pm list packages").out)
    }

    suspend fun removePkg(pkg: String) = runIO("pm uninstall -k --user 0 $pkg")
    suspend fun restorePkg(pkg: String) = runIO("cmd package install-existing $pkg")
}
