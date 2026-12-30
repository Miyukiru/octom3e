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
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellGroupDivider
import io.github.miyukiru.octonya.ui.shell.ShellListRow
import io.github.miyukiru.octonya.ui.shell.ShellTopBar
import io.github.miyukiru.octonya.ui.components.M3ESnackbar

/** 网页端创建令牌页：已登录网页会话时打开即可一键生成 PAT。 */
const val TOKEN_NEW_URL =
    "https://github.com/settings/tokens/new?scopes=repo,read:user,notifications&description=OctoNya"

@Composable
fun LoginScreen(vm: MainViewModel, state: UiState) {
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
                Spacer(Modifier.height(16.dp))
                ShellTopBar("OctoNya", subtitle = "Material 3 Expressive · GitHub 客户端")
            }
        }
        Spacer(Modifier.height(24.dp))
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            M3EChip("令牌登录", mode == 0, { mode = 0 }, glyph = M3EIconGlyph.LOGIN)
            M3EChip("设备码登录", mode == 1, { mode = 1 }, glyph = M3EIconGlyph.CODE)
            M3EChip("网页登录", mode == 2, { mode = 2 }, glyph = M3EIconGlyph.LANGUAGE)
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
            ShellButton(onClick = { vm.login(token) }, label = "登录", modifier = Modifier.fillMaxWidth(), glyph = M3EIconGlyph.LOGIN)
        } else if (mode == 1) {
            M3EField(value = clientId, onValueChange = { clientId = it },
                placeholder = "OAuth App Client ID", modifier = Modifier.fillMaxWidth(),
                leadingGlyph = M3EIconGlyph.CODE)
            Spacer(Modifier.height(12.dp))
            ShellButton(onClick = { vm.deviceLogin(clientId) }, label = if (state.devicePending) "等待授权…" else "获取设备码",
                modifier = Modifier.fillMaxWidth(), glyph = M3EIconGlyph.CODE)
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
                        ShellButton(onClick = {
                            vm.openWeb(code.verification_uri, "设备码授权")
                        }, label = "应用内授权（推荐）", glyph = M3EIconGlyph.LOGIN)
                        Spacer(Modifier.height(8.dp))
                        ShellButton(onClick = {
                            ctx.startActivity(Intent(Intent.ACTION_VIEW, code.verification_uri.toUri()))
                        }, label = "在浏览器打开验证页", filled = false,
                            glyph = M3EIconGlyph.OPEN_IN_NEW)
                        Spacer(Modifier.height(8.dp))
                        Text("授权完成后会自动登录；每 ${code.interval}s 轮询一次，${code.expires_in / 60} 分钟内有效。",
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                Spacer(Modifier.height(8.dp))
                ShellButton(onClick = vm::cancelDevice, label = "取消", glyph = M3EIconGlyph.CLOSE)
            }
        } else {
            Text("用 GitHub 账号密码或通行密钥在应用内登录网页端，"
                + "可用于修改头像、查看网页版设置等 GitHub 不开放 API 的操作。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(14.dp))
            ShellButton(onClick = {
                vm.openWeb(GITHUB_WEB_LOGIN, "GitHub 网页登录")
            }, label = "应用内登录 GitHub 网页", modifier = Modifier.fillMaxWidth(),
                glyph = M3EIconGlyph.LOGIN)
            Spacer(Modifier.height(10.dp))
            if (state.webSignedIn) {
                ShellGroup {
                    ShellListRow(title = "已登录 GitHub 网页账号",
                        subtitle = state.webUser?.let { "@$it · 网页会话有效" }
                            ?: "网页会话有效",
                        glyph = M3EIconGlyph.CHECK_CIRCLE)
                    ShellGroupDivider()
                    ShellListRow(title = "创建令牌并进入 App",
                        subtitle = "在应用内生成 Personal Access Token，复制后回到「令牌登录」",
                        glyph = M3EIconGlyph.LOGIN,
                        onClick = { vm.openWeb(TOKEN_NEW_URL, "创建访问令牌") })
                    ShellGroupDivider()
                    ShellListRow(title = "设备码授权进入 App",
                        subtitle = "网页已登录，授权页点一下即可完成，随后自动进入主界面",
                        glyph = M3EIconGlyph.CODE,
                        onClick = { mode = 1 })
                }
                Spacer(Modifier.height(10.dp))
            }
            Text("网页登录不会生成 Personal Access Token；浏览仓库、通知等功能仍需令牌或设备码登录。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(16.dp))
        Text("令牌仅保存在本机；设备码登录需要在 GitHub 创建 OAuth App 并启用 Device Flow。",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        state.error?.let { Spacer(Modifier.height(12.dp)); M3ESnackbar(it) }
    }
}
