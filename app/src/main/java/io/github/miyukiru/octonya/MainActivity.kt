package io.github.miyukiru.octonya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.ui.OctoNyaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DebugLog.d("MainActivity.onCreate: super done")
        runCatching {
            setContent {
                DebugLog.d("setContent: composing OctoNyaApp")
                OctoNyaApp(viewModel<MainViewModel>())
            }
            DebugLog.d("setContent: returned ok")
        }.onFailure { DebugLog.e("setContent failed", it) }
    }
}
