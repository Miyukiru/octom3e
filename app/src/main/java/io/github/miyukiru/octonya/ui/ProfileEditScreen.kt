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
import io.github.miyukiru.octonya.ui.components.M3EHeroCard
import io.github.miyukiru.octonya.ui.components.M3EPillButton
import io.github.miyukiru.octonya.ui.components.PageHeader
import io.github.miyukiru.octonya.ui.components.SectionCard

/** PATCH /user 支持的可改字段；头像 GitHub 不开放 API 修改，提供浏览器入口。 */
@Composable
fun ProfileEditScreen(vm: MainViewModel, state: UiState, back: () -> Unit) {
    val ctx = LocalContext.current
    val u = state.user
    var name by remember { mutableStateOf(u?.name.orEmpty()) }
    var bio by remember { mutableStateOf(u?.bio.orEmpty()) }
    var company by remember { mutableStateOf(u?.company.orEmpty()) }
    var location by remember { mutableStateOf(u?.location.orEmpty()) }
    var blog by remember { mutableStateOf(u?.blog.orEmpty()) }
    var twitter by remember { mutableStateOf(u?.twitterUsername.orEmpty()) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageHeader("管理个人主页", "通过 PATCH /user 修改公开资料") }
        item { SectionCard("公开资料") {
            M3EField(name, { name = it }, "名字 Name", Modifier.fillMaxWidth())
            M3EField(bio, { bio = it }, "简介 Bio", Modifier.fillMaxWidth())
            M3EField(company, { company = it }, "公司 Company", Modifier.fillMaxWidth())
            M3EField(location, { location = it }, "所在地 Location", Modifier.fillMaxWidth())
            M3EField(blog, { blog = it }, "博客 Blog", Modifier.fillMaxWidth())
            M3EField(twitter, { twitter = it }, "X / Twitter 用户名", Modifier.fillMaxWidth())
        } }
        item { M3EPillButton(onClick = {
            vm.updateProfile(mapOf("name" to name, "bio" to bio, "company" to company,
                "location" to location, "blog" to blog, "twitter_username" to twitter))
        }, label = "保存修改") }
        item { SectionCard("头像修改", caption = "GitHub REST API 不提供头像上传接口，官方只支持在网页端更换；应用内无法直接改头像。") {
            Text("浏览器中的 GitHub 网页登录与 App 的访问令牌相互独立，因此打开设置页时需要先在浏览器里登录一次 GitHub 网页账号。更换完成后回到 App 刷新主页即可看到新头像。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
            M3EPillButton(onClick = {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/settings/profile".toUri()))
            }, label = "在浏览器打开（需网页登录）")
        } }
        item { M3EPillButton(onClick = back, label = "返回") }
    }
}
