package io.github.miyukiru.octonya

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.ui.OctoNyaApp

class MainActivity : ComponentActivity() {
    private var safeMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DebugLog.d("MainActivity.onCreate: super done")

        // 原生层崩溃报告：完全不依赖 Compose，即使 Compose 组合阶段崩溃也能弹出并复制
        val crash = DebugLog.crashReport()
        if (crash != null) {
            safeMode = true
            showNativeCrashReport(crash)
        }

        runCatching {
            setContent {
                DebugLog.d("setContent: compose start, safeMode=$safeMode")
                if (safeMode) SafeModeScreen(crash ?: "无崩溃记录") { safeMode = false }
                else OctoNyaApp(viewModel<MainViewModel>())
            }
            DebugLog.d("setContent: returned ok")
        }.onFailure { DebugLog.e("setContent failed", it) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyGestureExclusions()
    }

    /**
     * 全面屏手势适配：把左右边缘上部的「侧滑返回」敏感区划为应用独占区（API 29+）。
     * 底部上滑回桌面的系统手势不受影响；即便用户在未覆盖区域触发返回，
     * Compose 的 BackHandler 也会先走应用内路由栈并弹出退出确认，不会一下退出。
     */
    private fun applyGestureExclusions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        runCatching {
            val dm = resources.displayMetrics
            val w = dm.widthPixels
            val edge = (24 * dm.density).toInt()
            // 系统对每个边缘的 exclusion 高度有上限（约 200dp），超出会被忽略
            val h = (200 * dm.density).toInt().coerceAtMost(dm.heightPixels / 3)
            window.decorView.systemGestureExclusionRects = listOf(
                Rect(0, 0, edge, h),
                Rect(w - edge, 0, w, h))
        }.onFailure { DebugLog.e("gesture exclusion failed", it) }
    }

    /** 用平台 AlertDialog + TextView 展示崩溃堆栈，提供复制/分享，不经过任何 Compose 代码。 */
    private fun showNativeCrashReport(report: String) {
        runCatching {
            val tv = TextView(this).apply {
                text = report
                textSize = 11f
                setTextIsSelectable(true)
                movementMethod = ScrollingMovementMethod()
                setPadding(24, 16, 24, 16)
            }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 700)
            AlertDialog.Builder(this)
                .setTitle("OctoNya 上次启动崩溃报告")
                .setView(LinearLayout(this).apply { addView(tv, lp) })
                .setCancelable(false)
                .setPositiveButton("复制全文") { _, _ ->
                    (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                        .setPrimaryClip(ClipData.newPlainText("OctoNya crash", report))
                }
                .setNeutralButton("分享") { _, _ ->
                    startActivity(Intent.createChooser(
                        Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, report) },
                        "分享崩溃报告"))
                }
                .setNegativeButton("清除并继续") { _, _ -> DebugLog.clearCrash() }
                .show()
        }.onFailure { DebugLog.e("native crash dialog failed", it) }
    }
}

/** 安全模式：只画最简单的 Compose 文本，不加载字体/DataStore/主题，保证能进到界面并复制日志。 */
@Composable
private fun SafeModeScreen(report: String, onEnter: () -> Unit) {
    MaterialTheme {
        Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("OctoNya 安全模式", style = MaterialTheme.typography.titleLarge)
            Text("上次启动发生崩溃，已进入安全模式。可先复制下方日志，再尝试进入应用。",
                style = MaterialTheme.typography.bodyMedium)
            Text("日志路径：${DebugLog.logPath()}", style = MaterialTheme.typography.bodySmall)
            Text(report, style = MaterialTheme.typography.bodySmall)
            androidx.compose.material3.Button(onClick = onEnter) { Text("进入应用") }
        }
    }
}
