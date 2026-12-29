package io.github.miyukiru.octonya.debug

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 启动调试日志：同时写 Logcat（tag=OctoNya）与应用私有文件 filesDir/octonya_debug.log。
 * 崩溃时另外写 crash_log.txt，供下次启动的应用内崩溃报告读取。
 */
object DebugLog {
    private const val TAG = "OctoNya"
    @Volatile private var ctx: Context? = null
    @Volatile private var defaultHandler: Thread.UncaughtExceptionHandler? = null
    private val fmt = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)

    fun init(context: Context) {
        ctx = context.applicationContext
        defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val stack = Log.getStackTraceString(throwable)
            Log.e(TAG, "FATAL on ${thread.name}\n$stack")
            writeCrash(thread.name, stack)
            // 交给系统默认处理器，保持正常的崩溃语义（便于系统/应用行为记录也能记录）
            defaultHandler?.uncaughtException(thread, throwable)
        }
        d("DebugLog.installed")
    }

    private fun writeCrash(thread: String, stack: String) {
        val head = "=== CRASH ${fmt.format(Date())} thread=$thread ===\n" +
            "device=${android.os.Build.MANUFACTURER}/${android.os.Build.MODEL} sdk=${android.os.Build.VERSION.SDK_INT}\n" +
            "---- checkpoints ----\n"
        write("crash_log.txt", head + read("octonya_debug.log") + "\n---- stack ----\n$stack\n")
    }

    /** 启动检查点：每次调用追加一行，崩溃报告里能看到最后走到哪一步。 */
    fun d(msg: String) {
        val line = "${fmt.format(Date())} [${Thread.currentThread().name}] $msg"
        Log.d(TAG, line)
        append("octonya_debug.log", line + "\n")
    }

    fun e(msg: String, t: Throwable? = null) {
        val line = "${fmt.format(Date())} [${Thread.currentThread().name}] ERROR $msg" +
            (t?.let { "\n" + Log.getStackTraceString(it) } ?: "")
        Log.e(TAG, line)
        append("octonya_debug.log", line + "\n")
    }

    fun crashReport(): String? = ctx?.let { runCatching {
        val f = File(it.filesDir, "crash_log.txt")
        if (f.exists()) f.readText() else null
    }.getOrNull() }

    fun clearCrash() { ctx?.let { runCatching { File(it.filesDir, "crash_log.txt").delete() } } }

    fun logPath(): String = ctx?.let { File(it.filesDir, "octonya_debug.log").absolutePath } ?: ""

    private fun append(name: String, text: String) = runCatching {
        ctx?.let { File(it.filesDir, name).appendText(text) }
    }
    private fun write(name: String, text: String) = runCatching {
        ctx?.let { File(it.filesDir, name).writeText(text) }
    }
    private fun read(name: String): String = runCatching {
        ctx?.let { File(it.filesDir, name).readText().takeLast(8000) } ?: ""
    }.getOrDefault("")
}
