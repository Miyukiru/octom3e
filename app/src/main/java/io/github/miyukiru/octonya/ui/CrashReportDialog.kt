package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.ui.components.M3EDialog
import io.github.miyukiru.octonya.ui.components.M3EPillButton

/** 上次崩溃的堆栈与启动检查点，无需 adb 即可复制或分享给开发者。 */
@Composable
fun CrashReportDialog(report: String, onDismiss: () -> Unit) {
    val clip = LocalClipboardManager.current
    val ctx = LocalContext.current
    M3EDialog(
        onDismiss = onDismiss,
        title = { Text("上次启动崩溃报告", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                Text("日志路径：${DebugLog.logPath()}",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                Column(Modifier.fillMaxWidth().height(260.dp)
                    .verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())) {
                    Text(report, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface)
                }
            }
        },
        confirm = {
            Row {
                M3EPillButton(onClick = {
                    clip.setText(AnnotatedString(report)); onDismiss()
                }, label = "复制")
                M3EPillButton(onClick = {
                    ctx.startActivity(Intent.createChooser(
                        Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, report) },
                        "分享崩溃报告")); onDismiss()
                }, label = "分享")
            }
        })
}
