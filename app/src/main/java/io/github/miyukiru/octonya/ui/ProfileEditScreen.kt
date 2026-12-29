package io.github.miyukiru.octonya.ui

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.miyukiru.octonya.data.MainViewModel
import io.github.miyukiru.octonya.data.UiState
import io.github.miyukiru.octonya.ui.components.M3EField
import io.github.miyukiru.octonya.ui.components.M3EIconGlyph
import io.github.miyukiru.octonya.ui.shell.ShellButton
import io.github.miyukiru.octonya.ui.shell.ShellGroup
import io.github.miyukiru.octonya.ui.shell.ShellSectionLabel
import io.github.miyukiru.octonya.ui.shell.ShellTopBar

@Composable
fun ProfileEditScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val u = state.user
    var name by remember(u?.name) { mutableStateOf(u?.name.orEmpty()) }
    var bio by remember(u?.bio) { mutableStateOf(u?.bio.orEmpty()) }
    var company by remember(u?.company) { mutableStateOf(u?.company.orEmpty()) }
    var location by remember(u?.location) { mutableStateOf(u?.location.orEmpty()) }
    var blog by remember(u?.blog) { mutableStateOf(u?.blog.orEmpty()) }
    var twitter by remember(u?.twitterUsername) { mutableStateOf(u?.twitterUsername.orEmpty()) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item { ShellTopBar("管理个人主页", subtitle = "PATCH /user",
            leadingGlyph = M3EIconGlyph.ARROW_BACK, onLeading = back) }
        item { ShellSectionLabel("公开资料") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    M3EField(name, { name = it }, "名字 Name", Modifier.fillMaxWidth())
                    M3EField(bio, { bio = it }, "简介 Bio", Modifier.fillMaxWidth())
                    M3EField(company, { company = it }, "公司 Company", Modifier.fillMaxWidth())
                    M3EField(location, { location = it }, "所在地 Location", Modifier.fillMaxWidth())
                    M3EField(blog, { blog = it }, "博客 Blog", Modifier.fillMaxWidth())
                    M3EField(twitter, { twitter = it }, "X / Twitter 用户名", Modifier.fillMaxWidth())
                    ShellButton("保存修改", {
                        vm.updateProfile(mapOf("name" to name, "bio" to bio,
                            "company" to company, "location" to location,
                            "blog" to blog, "twitter_username" to twitter))
                    }, Modifier.fillMaxWidth(), glyph = M3EIconGlyph.CHECK)
                }
            }
        }
        item { ShellSectionLabel("头像修改") }
        item {
            ShellGroup {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("GitHub REST API 不提供头像上传接口，应用内无法直接更换头像。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("浏览器中的 GitHub 网页登录与 App 令牌相互独立，打开设置页时需在浏览器里单独登录一次；更换后回 App 刷新主页即可。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    ShellButton("在浏览器打开（需网页登录）", {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW,
                            "https://github.com/settings/profile".toUri()))
                    }, glyph = M3EIconGlyph.OPEN_IN_NEW)
                }
            }
        }
    }
}
