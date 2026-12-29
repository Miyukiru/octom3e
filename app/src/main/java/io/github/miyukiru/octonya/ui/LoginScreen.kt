package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EChip
import io.github.miyukiru.octonya.ui.components.M3EFeaturedContainer
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIcon
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.components.M3EIconSize
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.M3ESnackbar

@Composable
fun LoginScreen(vm: MainViewModel, state: UiState) {
    DebugLog.d("LoginScreen compose")
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf(0) }
    var token by remember { mutableStateOf("") }
    var clientId by remember { mutableStateOf(state.settings.deviceClientId) }
    var visible by remember { mutableStateOf(false) }
    val code = state.deviceCode

    Column(Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        M3EFeaturedContainer(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp)) {
                M3EIcon(M3EIconGlyph.ACCOUNT_CIRCLE, size = M3EIconSize.HERO,
                    tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(12.dp))
                Text("OctoNya", style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text("Material 3 Expressive · GitHub 客户端",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(Modifier.height(24.dp))
        androidx.compose.foundation.layout.Row {
            M3EChip("令牌登录", mode == 0) { mode = 0 }
            M3EChip("设备码登录", mode == 1) { mode = 1 }
        }
        Spacer(Modifier.height(16.dp))
        if (mode == 0) {
            M3EField(value = token, onValueChange = { token = it },
                placeholder = "GitHub Personal Access Token", modifier = Modifier.fillMaxWidth(),
                leadingGlyph = M3EIconGlyph.LOGIN,
                visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = { IconButton(onClick = { visible = !visible }) {
                    M3EIcon(if (visible) M3EIconGlyph.VISIBILITY_OFF else M3EIconGlyph.VISIBILITY,
                        size = M3EIconSize.LABEL) } })
            Spacer(Modifier.height(12.dp))
            M3EPillButton(onClick = { vm.login(token) }, label = "登录", modifier = Modifier.fillMaxWidth())
        } else {
            M3EField(value = clientId, onValueChange = { clientId = it },
                placeholder = "OAuth App Client ID", modifier = Modifier.fillMaxWidth(),
                leadingGlyph = M3EIconGlyph.CODE)
            Spacer(Modifier.height(12.dp))
            M3EPillButton(onClick = { vm.deviceLogin(clientId) }, label = if (state.devicePending) "等待授权…" else "获取设备码",
                modifier = Modifier.fillMaxWidth())
            if (code != null) {
                Spacer(Modifier.height(16.dp))
                M3EFeaturedContainer(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("在浏览器打开", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text(code.verification_uri, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text("并输入设备码", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text(code.user_code, style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        M3EPillButton(onClick = {
                            ctx.startActivity(Intent(Intent.ACTION_VIEW, code.verification_uri.toUri()))
                        }, label = "打开验证页")
                        Spacer(Modifier.height(8.dp))
                        Text("授权完成后会自动登录；每 ${code.interval}s 轮询一次，${code.expires_in / 60} 分钟内有效。",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Spacer(Modifier.height(8.dp))
                M3EPillButton(onClick = vm::cancelDevice, label = "取消")
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("令牌仅存本机；设备码登录需要在 GitHub 创建 OAuth App 并启用 Device Flow。",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        state.error?.let { Spacer(Modifier.height(12.dp)); M3ESnackbar(it) }
    }
}
