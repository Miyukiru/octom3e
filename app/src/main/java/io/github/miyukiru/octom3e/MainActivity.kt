package io.github.miyukiru.octom3e

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.miyukiru.octom3e.data.MainViewModel
import io.github.miyukiru.octom3e.ui.OctoM3EApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OctoM3EApp(viewModel<MainViewModel>())
        }
    }
}
