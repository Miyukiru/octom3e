package io.github.miyukiru.octonya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.ui.OctoNyaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OctoNyaApp(viewModel<MainViewModel>()) }
    }
}
