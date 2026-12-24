package org.futo.inputmethod.latin.uix.settings.pages

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import org.futo.inputmethod.latin.BuildConfig
import org.futo.inputmethod.latin.uix.settings.NavigationItem
import org.futo.inputmethod.latin.uix.settings.NavigationItemStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Collects what Android itself remembers about how the keyboard's process
// died. Unlike ACRA, this also covers native crashes (SIGSEGV/SIGABRT in the
// ML libraries), which never reach a Java exception handler.

private const val MAX_TRACE_CHARS = 40_000
private const val MAX_TOTAL_CHARS = 400_000

private fun reasonName(reason: Int): String = when (reason) {
    ApplicationExitInfo.REASON_ANR -> "ANR"
    ApplicationExitInfo.REASON_CRASH -> "CRASH (Java)"
    ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH_NATIVE"
    ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "DEPENDENCY_DIED"
    ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE_USAGE"
    ApplicationExitInfo.REASON_EXIT_SELF -> "EXIT_SELF"
    ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "INITIALIZATION_FAILURE"
    ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY"
    ApplicationExitInfo.REASON_OTHER -> "OTHER"
    ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "PERMISSION_CHANGE"
    ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
    ApplicationExitInfo.REASON_USER_REQUESTED -> "USER_REQUESTED"
    ApplicationExitInfo.REASON_USER_STOPPED -> "USER_STOPPED"
    else -> "UNKNOWN($reason)"
}

// Native crash traces are tombstone protobufs. Pulling out the printable
// runs (like `strings`) is enough to read the abort message and backtrace.
private fun printableStrings(bytes: ByteArray): String {
    val out = StringBuilder()
    val run = StringBuilder()
    fun flush() {
        if (run.length >= 4) out.append(run).append('\n')
        run.setLength(0)
    }
    for (b in bytes) {
        val c = b.toInt() and 0xff
        if (c in 0x20..0x7e || c == '\t'.code) run.append(c.toChar()) else flush()
    }
    flush()
    return out.toString()
}

private fun exitInfoReport(context: Context): String {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        return "Process exit history needs Android 11 or newer.\n"
    }

    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val infos = am.getHistoricalProcessExitReasons(null, 0, 10)
    if (infos.isEmpty()) return "No recorded process exits.\n"

    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
    return buildString {
        infos.forEach { info ->
            append("=== ${fmt.format(Date(info.timestamp))} ${reasonName(info.reason)}\n")
            append("process=${info.processName} pid=${info.pid} status=${info.status} importance=${info.importance}\n")
            append("description=${info.description}\n")
            append("pss=${info.pss}kB rss=${info.rss}kB\n")

            val trace = try {
                info.traceInputStream?.use { it.readBytes() }
            } catch (e: Exception) {
                null
            }
            if (trace != null) {
                val text = if (info.reason == ApplicationExitInfo.REASON_CRASH_NATIVE) {
                    printableStrings(trace)
                } else {
                    String(trace, Charsets.UTF_8)
                }
                append("--- trace ---\n")
                append(text.take(MAX_TRACE_CHARS))
                append('\n')
            }
            append('\n')
        }
    }
}

private fun recentLogcat(): String = try {
    // Apps can read their own log lines, including from earlier processes.
    val process = ProcessBuilder("logcat", "-d", "-t", "1500", "-v", "threadtime")
        .redirectErrorStream(true)
        .start()
    process.inputStream.bufferedReader().use { it.readText() }
} catch (e: Exception) {
    "Could not read logcat: $e\n"
}

fun crashHistoryReport(context: Context): String = buildString {
    append("Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) ${BuildConfig.FLAVOR} ${BuildConfig.BUILD_TYPE}\n")
    append("Device: ${Build.MANUFACTURER} ${Build.MODEL}, Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\n")
    append("ABIs: ${Build.SUPPORTED_ABIS.joinToString()}\n\n")
    append("##### Process exit history (newest first)\n\n")
    append(exitInfoReport(context))
    append("\n##### Recent logcat\n\n")
    append(recentLogcat())
}.let {
    // Clipboard contents go through a Binder transaction, so keep the tail
    // (newest log lines) and stay well under the size limit.
    if (it.length > MAX_TOTAL_CHARS) it.take(MAX_TOTAL_CHARS / 2) + "\n...\n" + it.takeLast(MAX_TOTAL_CHARS / 2) else it
}

@Composable
fun CopyCrashHistoryOption() {
    val context = LocalContext.current
    NavigationItem(
        title = "Copy crash history",
        subtitle = "Recent process exits, native crash traces and logcat. May contain sensitive data",
        style = NavigationItemStyle.MiscNoArrow,
        navigate = {
            context.copyToClipboard(crashHistoryReport(context), "Crash history")
            Toast.makeText(context, "Crash history copied", Toast.LENGTH_SHORT).show()
        },
    )
}
