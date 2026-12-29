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
        item { Text("管理个人主页", style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground) }
        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            M3EField(name, { name = it }, "名字 Name", Modifier.fillMaxWidth())
            M3EField(bio, { bio = it }, "简介 Bio", Modifier.fillMaxWidth().padding(top = 8.dp))
            M3EField(company, { company = it }, "公司 Company", Modifier.fillMaxWidth().padding(top = 8.dp))
            M3EField(location, { location = it }, "所在地 Location", Modifier.fillMaxWidth().padding(top = 8.dp))
            M3EField(blog, { blog = it }, "博客 Blog", Modifier.fillMaxWidth().padding(top = 8.dp))
            M3EField(twitter, { twitter = it }, "X / Twitter 用户名", Modifier.fillMaxWidth().padding(top = 8.dp))
        } } }
        item { M3EPillButton(onClick = {
            vm.updateProfile(mapOf("name" to name, "bio" to bio, "company" to company,
                "location" to location, "blog" to blog, "twitter_username" to twitter))
        }, label = "保存修改") }
        item { M3EHeroCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) {
            Text("头像修改", style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface)
            Text("GitHub REST API 不开放头像上传，请在网页端更换头像；更换后下拉刷新主页即可看到新头像。",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            M3EPillButton(onClick = {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/settings/profile".toUri()))
            }, label = "打开 GitHub 头像设置")
        } } }
        item { M3EPillButton(onClick = back, label = "返回") }
    }
}
