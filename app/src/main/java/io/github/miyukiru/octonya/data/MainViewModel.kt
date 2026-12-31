package io.github.miyukiru.octonya.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import io.github.miyukiru.octonya.debug.DebugLog
import io.github.miyukiru.octonya.util.isImagePath
import io.github.miyukiru.octonya.util.isFontPath
import io.github.miyukiru.octonya.util.subjectHtmlUrl
import kotlinx.coroutines.launch

data class UiState(
    val settings: AppSettings = AppSettings(),
    val user: User? = null, val repos: List<Repo> = emptyList(),
    val searchQuery: String = "", val searchResults: List<Repo> = emptyList(),
    val notifications: List<Notification> = emptyList(),
    val loading: Boolean = false, val error: String? = null,
    val selectedRepo: Repo? = null,
    val issues: List<Issue> = emptyList(), val pulls: List<PullRequest> = emptyList(),
    val commits: List<Commit> = emptyList(), val releases: List<Release> = emptyList(),
    val readme: String? = null, val readmeVariants: List<String> = emptyList(),
    val readmePath: String = "", val tree: List<TreeItem> = emptyList(),
    val treePath: String = "",
    val fileContent: String? = null, val filePath: String = "", val fileDownloadUrl: String? = null,
    /** text / image / font：图片与字体不走 IDE 文本编辑器。 */
    val filePreviewKind: String = "text",
    val diffFiles: List<DiffFile> = emptyList(), val diffTitle: String = "",
    val deviceCode: DeviceCode? = null, val devicePending: Boolean = false,
    val showAbout: Boolean = false, val profileEditing: Boolean = false,
    val starredRepos: List<Repo> = emptyList(), val starredIds: Set<String> = emptySet(),
    val starLoading: Boolean = false,
    val followTab: Int = 0, val followUser: String? = null,
    val followList: List<User> = emptyList(), val followLoading: Boolean = false,
    val starredTimes: Map<String, String> = emptyMap(),
    val notificationDetail: NotificationDetail? = null,
    val webUrl: String? = null, val webTitle: String = "GitHub 网页",
    val webSignedIn: Boolean = false, val webUser: String? = null,
    val forkList: List<Repo> = emptyList(), val forkTitle: String = "复刻",
    val forkLoading: Boolean = false, val forkOfRepo: String? = null,
    val issuesFromParent: String? = null,
    val repoTab: Int = 0,
    // App 内代码编辑器 + GitHub Actions
    val editorPath: String = "", val editorText: String = "", val editorSha: String = "",
    val editorMessage: String = "", val editorSaving: Boolean = false,
    val actionsRepo: String = "", val workflows: List<Workflow> = emptyList(),
    val runs: List<WorkflowRun> = emptyList(), val runJobs: List<ActionJob> = emptyList(),
    val runLogs: String? = null, val actionsLoading: Boolean = false
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SettingsStore(app)
    private val api = GitHubRepository()
    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()
    private var lastToken: String? = null
    private var deviceJob: Job? = null
    /** 正在请求服务端的 star 变更：权威同步时要保留这些乐观项，避免图标闪回。 */
    private val pendingStars = mutableSetOf<String>()

    init {
        DebugLog.d("MainViewModel.init")
        viewModelScope.launch {
            store.settings.collect { s ->
                DebugLog.d("settings read: token=${if (s.token == null) "null" else "present"}, theme=${s.themeId}, scale=${s.scale}")
                TokenCache.token = s.token
                val fresh = s.token != lastToken
                lastToken = s.token
                _ui.update { it.copy(settings = s, showAbout = it.showAbout || (!s.aboutShown)) }
                if (fresh && !s.token.isNullOrBlank()) { loadHome(); loadStarred() }
            }
        }
    }

    private fun err(e: Throwable) = _ui.update { it.copy(loading = false, error = e.message ?: "请求失败") }
    fun clearError() = _ui.update { it.copy(error = null) }

    // ---- 登录与多账号 ----
    /** 添加账号前先验证令牌并拉取用户名，作为账号显示名。 */
    private suspend fun addAccount(token: String) {
        val t = token.trim()
        if (t.isBlank()) { _ui.update { it.copy(error = "令牌不能为空") }; return }
        val prev = TokenCache.token
        TokenCache.token = t
        val user = runCatching { api.me() }.getOrNull()
        if (user == null) {
            TokenCache.token = prev
            _ui.update { it.copy(error = "令牌无效或网络不可用，账号未添加") }
            return
        }
        store.addAccount(t, user.login.ifBlank { user.name.orEmpty() }, user.avatarUrl)
    }
    fun login(token: String) = viewModelScope.launch { addAccount(token) }
    fun switchAccount(id: String) = viewModelScope.launch {
        if (id == _ui.value.settings.activeAccountId) return@launch
        // 先清掉上一个账号的用户/仓库/通知，避免切换瞬间闪出旧账号内容
        _ui.update { it.copy(user = null, repos = emptyList(), notifications = emptyList(),
            starredRepos = emptyList(), starredIds = emptySet(), selectedRepo = null,
            repoTab = 0, readme = null, readmeVariants = emptyList(), readmePath = "",
            tree = emptyList()) }
        pendingStars.clear()
        _ui.update { it.copy(starredTimes = emptyMap(), forkList = emptyList()) }
        // settings flow 检测到 token 变化会自动 loadHome(); loadStarred()，这里不重复请求
        store.switchAccount(id)
    }
    fun removeAccount(id: String) = viewModelScope.launch { store.removeAccount(id) }
    fun logout() = viewModelScope.launch {
        store.deactivate()
        pendingStars.clear()
        _ui.update { UiState(settings = it.settings.copy(token = null,
            activeAccountId = null, aboutShown = true)) }
    }

    /** OAuth Device Flow：取码 → 展示 user_code → 按 interval 轮询直到拿到 access_token。 */
    fun deviceLogin(clientId: String) = viewModelScope.launch {
        if (clientId.isBlank()) { _ui.update { it.copy(error = "请先填写 OAuth App 的 Client ID") }; return@launch }
        store.setClientId(clientId)
        _ui.update { it.copy(devicePending = true, error = null) }
        runCatching { api.deviceCode(clientId) }
            .onSuccess { code ->
                _ui.update { it.copy(deviceCode = code) }
                deviceJob?.cancel()
                deviceJob = viewModelScope.launch {
                    val deadline = System.currentTimeMillis() + code.expires_in * 1000L
                    while (System.currentTimeMillis() < deadline) {
                        delay(code.interval.coerceAtLeast(5) * 1000L)
                        val tok = runCatching { api.pollDeviceToken(clientId, code.device_code) }.getOrNull()
                        if (!tok.isNullOrBlank()) {
                            addAccount(tok)
                            _ui.update { it.copy(deviceCode = null, devicePending = false) }
                            return@launch
                        }
                    }
                    _ui.update { it.copy(devicePending = false, error = "设备码已过期，请重试") }
                }
            }
            .onFailure { e -> _ui.update { it.copy(devicePending = false) }; err(e) }
    }
    fun cancelDevice() { deviceJob?.cancel(); _ui.update { it.copy(deviceCode = null, devicePending = false) } }

    // ---- 设置 ----
    fun setTheme(v: String) = viewModelScope.launch { store.setTheme(v) }
    fun setCustom(p: String, b: String, s: String, a: String) =
        viewModelScope.launch { store.setCustom(p, b, s, a) }
    fun setBackgroundImage(v: String?) = viewModelScope.launch { store.setBackgroundImage(v) }
    fun setScale(v: Float) = viewModelScope.launch { store.setScale(v) }
    fun setSyntax(v: String) = viewModelScope.launch { store.setSyntax(v) }
    fun setExpressive(v: Boolean) = viewModelScope.launch { store.setExpressive(v) }
    fun setLightMode(v: Boolean) = viewModelScope.launch { store.setLightMode(v) }
    fun setThemeMode(v: String) = viewModelScope.launch { store.setThemeMode(v) }
    fun setIcon(v: Int) = viewModelScope.launch { store.setIcon(v) }
    fun setMirror(v: String) = viewModelScope.launch { store.setMirror(v) }
    fun setDiffTheme(v: String) = viewModelScope.launch { store.setDiffTheme(v) }
    fun setDiffHunkStyle(v: String) = viewModelScope.launch { store.setDiffHunkStyle(v) }
    fun setDiffInlineStyle(v: String) = viewModelScope.launch { store.setDiffInlineStyle(v) }
    fun setDiffHunkColor(v: String) = viewModelScope.launch { store.setDiffHunkColor(v) }
    fun setDiffHunkShade(v: Boolean) = viewModelScope.launch { store.setDiffHunkShade(v) }
    fun setDiffWrap(v: Boolean) = viewModelScope.launch { store.setDiffWrap(v) }
    fun setForkTerm(v: String) = viewModelScope.launch { store.setForkTerm(v) }
    fun setMarkdownEngine(v: String) = viewModelScope.launch { store.setMarkdownEngine(v) }
    fun addSearchHistory(q: String) = viewModelScope.launch { store.addSearchHistory(q) }
    fun clearSearchHistory() = viewModelScope.launch { store.clearSearchHistory() }
    fun setDualPane(v: Boolean) = viewModelScope.launch { store.setDualPane(v) }
    fun setMirrorCustom(v: String) = viewModelScope.launch { store.setMirrorCustom(v) }
    fun dismissAbout() = viewModelScope.launch {
        store.setAboutShown(true); _ui.update { it.copy(showAbout = false) }
    }
    fun showAbout() = _ui.update { it.copy(showAbout = true) }

    // ---- 主页 ----
    fun refresh() { loadHome(); loadStarred() }
    private fun loadHome() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true) }
            runCatching {
                val u = api.me(); val r = api.myRepos(); val n = api.notifications()
                Triple(u, r, n)
            }.onSuccess { (u, r, n) ->
                _ui.update { it.copy(loading = false, user = u, repos = r, notifications = n) }
                // 回填当前账号头像（兼容旧单 token 迁移的账号）
                _ui.value.settings.activeAccountId?.let { id ->
                    viewModelScope.launch { store.updateAccountAvatar(id, u.avatarUrl) }
                }
            }.onFailure(::err)
        }
    }

    fun updateProfile(fields: Map<String, String?>) = viewModelScope.launch {
        runCatching { api.updateUser(fields) }
            .onSuccess { u -> _ui.update { it.copy(user = u, profileEditing = false) } }
            .onFailure(::err)
    }

    // ---- 应用内通知详情 / 网页会话 ----
    /** 通知点击后先展示本地摘要，再按 subject.url 拉详情（Issue/PR/Commit/Release 通用）。 */
    fun openNotification(n: Notification) {
        val apiUrl = n.subject.url?.takeIf { it.startsWith("https://api.github.com/") }
        val html = subjectHtmlUrl(n.subject.url, n.repository.fullName)
        _ui.update { it.copy(notificationDetail = NotificationDetail(
            title = n.subject.title.orEmpty().ifBlank { "(无标题)" },
            htmlUrl = html, apiUrl = apiUrl, type = n.subject.type,
            repoFullName = n.repository.fullName, reason = n.reason,
            updatedAt = n.updatedAt, loading = apiUrl != null)) }
        apiUrl ?: return
        viewModelScope.launch {
            val j = api.subject(apiUrl)
            _ui.update { st ->
                val d = st.notificationDetail ?: return@update st
                fun str(k: String): String? = runCatching {
                    j?.get(k)?.takeIf { it.isJsonPrimitive }?.asString }.getOrNull()
                st.copy(notificationDetail = d.copy(
                    title = str("title") ?: str("name") ?: d.title,
                    body = str("body") ?: runCatching {
                        j?.getAsJsonObject("commit")?.get("message")?.asString }.getOrNull(),
                    state = str("state") ?: str("status"),
                    user = runCatching {
                        j?.getAsJsonObject("user")?.get("login")?.asString }.getOrNull(),
                    htmlUrl = str("html_url") ?: d.htmlUrl,
                    loading = false))
            }
        }
    }

    /** 应用内网页会话：WebView 打开 GitHub 网页（含网页登录），登录态保存在 App 私有 Cookie。 */
    fun openWeb(url: String, title: String = "GitHub 网页") =
        _ui.update { it.copy(webUrl = url, webTitle = title) }
    fun closeWeb() = _ui.update { it.copy(webUrl = null, webTitle = "GitHub 网页") }
    /** WebView 检测到 GitHub 网页会话已建立：记录登录态，供登录页给出进入 App 的下一步。 */
    fun onWebSignedIn(user: String?) =
        _ui.update { it.copy(webSignedIn = true, webUser = user?.takeIf { it.isNotBlank() } ?: it.webUser) }

    // ---- Star 收藏 ----
    fun loadStarred() = viewModelScope.launch {
        _ui.update { it.copy(starLoading = true) }
        runCatching { api.starred() }.onSuccess { entries ->
            val valid = entries.filter { it.repo.fullName.isNotBlank() }
            val repos = valid.map { it.repo }
            val times = valid.mapNotNull { e ->
                e.starredAt?.takeIf { it.length >= 10 }?.let { e.repo.fullName.lowercase() to it.take(10) }
            }.toMap()
            // 以服务端返回为权威集合（旧实现只做并集，取消收藏后 ID 永久残留，
            // 详情页 star 状态再也不会被重新核对 —— 这就是「不同步」的根因）。
            val authoritative = repos.map { r -> r.fullName.lowercase() }.toSet()
            _ui.update { it.copy(starLoading = false, starredRepos = repos,
                starredTimes = times,
                starredIds = authoritative + pendingStars) }
        }.onFailure { _ui.update { it.copy(starLoading = false) }; err(it) }
    }

    /** 粉丝(0)/关注(1) 列表：默认查当前用户，传入 user 可查他人。 */
    fun openFollow(tab: Int, user: String? = null) {
        _ui.update { it.copy(followTab = tab, followUser = user) }
        loadFollow()
    }
    fun setFollowTab(tab: Int) {
        if (_ui.value.followTab == tab) return
        _ui.update { it.copy(followTab = tab) }
        loadFollow()
    }
    fun loadFollow() = viewModelScope.launch {
        val st = _ui.value
        _ui.update { it.copy(followLoading = true) }
        val list = api.followList(st.followUser, st.followTab == 1)
        _ui.update { it.copy(followLoading = false, followList = list) }
    }

    /** 乐观更新：点一下即变色，失败回滚并提示。 */
    fun toggleStar(repo: Repo) {
        val key = repo.fullName.lowercase()
        val was = key in _ui.value.starredIds
        pendingStars += key
        _ui.update { st ->
            st.copy(starredIds = if (was) st.starredIds - key else st.starredIds + key,
                starredRepos = if (was) st.starredRepos.filterNot { it.fullName.equals(repo.fullName, true) }
                else listOf(repo) + st.starredRepos)
        }
        viewModelScope.launch {
            val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
            runCatching { if (was) api.unstar(o, repo.name) else api.star(o, repo.name) }
                .onSuccess {
                    pendingStars -= key
                    // 本地各处 star 计数即时 ±1：主页仓库列表、搜索结果、当前详情、
                    // 收藏列表都不必等网络回包才变化。
                    val delta = if (was) -1 else 1
                    fun Repo.bump() = copy(stars = (stars + delta).coerceAtLeast(0))
                    _ui.update { st ->
                        st.copy(
                            repos = st.repos.map { if (it.fullName.equals(repo.fullName, true)) it.bump() else it },
                            searchResults = st.searchResults.map {
                                if (it.fullName.equals(repo.fullName, true)) it.bump() else it },
                            starredRepos = st.starredRepos.map {
                                if (it.fullName.equals(repo.fullName, true)) it.bump() else it },
                            selectedRepo = st.selectedRepo?.let {
                                if (it.fullName.equals(repo.fullName, true)) it.bump() else it })
                    }
                    // 服务端成功后拉一次权威列表：补齐收藏时间、按收藏时间重排、
                    // 同时纠正其它端（网页/其它设备）改动造成的不一致。
                    loadStarred()
                }
                .onFailure {
                    pendingStars -= key
                    _ui.update { st ->
                        st.copy(starredIds = if (was) st.starredIds + key else st.starredIds - key,
                            starredRepos = if (was) listOf(repo) + st.starredRepos
                            else st.starredRepos.filterNot { it.fullName.equals(repo.fullName, true) })
                    }
                    err(it)
                }
        }
    }

    /** 打开任意仓库时核对服务端收藏状态，双向写回（能纠正本地残留的陈旧 ID）。 */
    private fun checkStarred(repo: Repo) = viewModelScope.launch {
        val key = repo.fullName.lowercase()
        if (key in pendingStars) return@launch
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        val yes = api.isStarred(o, repo.name)
        _ui.update { it.copy(starredIds = if (yes) it.starredIds + key else it.starredIds - key) }
    }

    // ---- 搜索 / 通知 ----
    fun onSearchQueryChange(v: String) = _ui.update { it.copy(searchQuery = v) }
    fun search() = viewModelScope.launch {
        val q = _ui.value.searchQuery.trim(); if (q.isBlank()) return@launch
        _ui.update { it.copy(loading = true) }
        runCatching { api.search(q) }.onSuccess { r ->
            _ui.update { it.copy(loading = false, searchResults = r.items) }
        }.onFailure(::err)
    }
    fun loadNotifications() = viewModelScope.launch {
        runCatching { api.notifications() }.onSuccess { n -> _ui.update { it.copy(notifications = n) } }.onFailure(::err)
    }

    // ---- Fork 派生 / 复刻列表 ----
    /** 查看某仓库的派生列表（谁复刻了它）。 */
    fun loadForksOf(repo: Repo) = viewModelScope.launch {
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        val term = ForkTerm.of(_ui.value.settings.forkTerm)
        _ui.update { it.copy(forkTitle = term.ofRepo(repo.fullName), forkOfRepo = repo.fullName,
            forkList = emptyList(), forkLoading = true) }
        val v = api.forksOf(o, repo.name)
        _ui.update { it.copy(forkList = v, forkLoading = false) }
    }
    /** 查看我复刻过的项目。 */
    fun loadMyForks() = viewModelScope.launch {
        val term = ForkTerm.of(_ui.value.settings.forkTerm)
        _ui.update { it.copy(forkTitle = term.listTitle, forkOfRepo = null,
            forkList = emptyList(), forkLoading = true) }
        val v = api.myForks()
        _ui.update { it.copy(forkList = v, forkLoading = false) }
    }
    fun refreshForks() = viewModelScope.launch {
        val of = _ui.value.forkOfRepo
        val v = if (of != null) {
            val o = of.substringBefore('/'); val r = of.substringAfter('/')
            api.forksOf(o, r)
        } else api.myForks()
        _ui.update { it.copy(forkList = v, forkLoading = false) }
    }

    // ---- 复刻 / 发布项目 ----
    /** Fork 复刻到当前账号，成功后刷新主页仓库列表。 */
    fun forkRepo(repo: Repo) = viewModelScope.launch {
        _ui.update { it.copy(loading = true) }
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        runCatching { api.forkRepo(o, repo.name) }
            .onSuccess { r ->
                val term = ForkTerm.of(_ui.value.settings.forkTerm)
                _ui.update { it.copy(loading = false, error = "已${term.action}到 ${r.fullName}") }
                loadHome()
            }
            .onFailure(::err)
    }

    /** 发布项目：新建仓库 → 用 Contents API 逐文件提交。files 为 (路径, base64 内容)。 */
    fun publishProject(name: String, desc: String, private: Boolean,
                       files: List<Pair<String, String>>) = viewModelScope.launch {
        if (name.isBlank()) { _ui.update { it.copy(error = "请填写仓库名") }; return@launch }
        _ui.update { it.copy(loading = true) }
        runCatching {
            val repo = api.createRepo(name.trim(), desc.trim(), private)
            val owner = repo.owner.login.ifBlank { _ui.value.user?.login.orEmpty() }
            val branch = repo.defaultBranch.ifBlank { "main" }
            var ok = 0
            files.forEach { (path, b64) ->
                val res = api.putFile(owner, repo.name, path,
                    "Add $path from OctoNya", b64, branch)
                if (res.isSuccessful) ok++
            }
            Triple(repo, ok, files.size)
        }.onSuccess { (repo, ok, total) ->
            _ui.update { it.copy(loading = false,
                error = "已发布 ${repo.fullName} · 上传 $ok/$total 个文件") }
            loadHome()
        }.onFailure(::err)
    }

    // ---- 仓库管理（主页长按菜单，高危操作在 UI 层做二次验证） ----
    /** 设为公开 / 私密；成功后用服务端返回的 Repo 同步本地列表与当前详情。 */
    fun setRepoVisibility(repo: Repo, makePrivate: Boolean) = viewModelScope.launch {
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        val r = repo.name
        _ui.update { it.copy(loading = true) }
        runCatching { api.setRepoVisibility(o, r, makePrivate) }
            .onSuccess { updated ->
                _ui.update { st -> st.copy(loading = false,
                    repos = st.repos.map { if (it.id == repo.id) updated else it },
                    selectedRepo = st.selectedRepo?.let { if (it.id == repo.id) updated else it },
                    error = "已将 ${repo.fullName} 设为${if (makePrivate) "私密" else "公开"}仓库") }
            }
            .onFailure { e ->
                _ui.update { it.copy(loading = false) }
                err(e)
            }
    }

    /** 删除仓库：成功后从本地列表移除并刷新主页；权限不足会带出服务端提示。 */
    fun deleteRepo(repo: Repo) = viewModelScope.launch {
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        val r = repo.name
        _ui.update { it.copy(loading = true) }
        runCatching {
            val res = api.deleteRepo(o, r)
            if (!res.isSuccessful) throw IllegalStateException(
                "删除失败（HTTP ${res.code()}）：需要令牌具备 delete_repo 权限")
        }.onSuccess {
            _ui.update { st -> st.copy(loading = false,
                repos = st.repos.filterNot { it.id == repo.id },
                starredRepos = st.starredRepos.filterNot { it.id == repo.id },
                selectedRepo = st.selectedRepo?.takeIf { it.id != repo.id },
                error = "已删除 ${repo.fullName}") }
            loadHome()
        }.onFailure { e -> _ui.update { it.copy(loading = false) }; err(e) }
    }

    // ---- 仓库详情 ----
    /** 支持粘贴 https://github.com/owner/repo（含 tree/blob 子路径、.git、末尾斜杠）直接打开仓库。 */
    fun openRepoByUrl(url: String, onOpened: () -> Unit = {}) {
        val clean = url.trim().removeSuffix(".git").trimEnd('/')
        val m = Regex("""(?:https?://)?(?:www\.)?github\.com/([^/\s]+)/([^/\s#?]+)""", RegexOption.IGNORE_CASE).find(clean)
            ?: Regex("^([A-Za-z0-9_.-]+)/([A-Za-z0-9_.-]+)$").find(clean)
        if (m == null) { _ui.update { it.copy(error = "无法识别仓库链接，请粘贴 GitHub 仓库地址或 owner/name") }; return }
        val o = m.groupValues[1]; val r = m.groupValues[2]
        viewModelScope.launch {
            _ui.update { it.copy(loading = true) }
            runCatching { api.repository(o, r) }
                .onSuccess { repo ->
                    _ui.update { it.copy(loading = false, searchQuery = "") }
                    openRepo(repo); onOpened()
                }
                .onFailure { e ->
                    _ui.update { it.copy(loading = false, searchQuery = "$o/$r") }
                    search(); onOpened()
                }
        }
    }

    fun setRepoTab(i: Int) = _ui.update { it.copy(repoTab = i) }

    /** 复刻项目：在应用内打开其原仓库详情（Issues / 讨论都在原仓库进行）。 */
    fun openParentRepo(fullName: String) = viewModelScope.launch {
        val o = fullName.substringBefore('/'); val r = fullName.substringAfter('/')
        runCatching { api.repository(o, r) }.onSuccess { openRepo(it) }
            .onFailure { openWeb("https://github.com/$fullName", fullName) }
    }

    fun openRepo(repo: Repo) {
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }; val r = repo.name
        // 立即清掉上一个仓库的数据，避免切换瞬间闪出旧 README / 旧列表
        val parent = repo.parent?.fullName?.takeIf { it.isNotBlank() && repo.fork }
        _ui.update { it.copy(selectedRepo = repo, treePath = "", repoTab = 0,
            issuesFromParent = parent,
            readme = null, issues = emptyList(), pulls = emptyList(), commits = emptyList(),
            releases = emptyList(), tree = emptyList(), fileContent = null, diffFiles = emptyList(),
            readmeVariants = emptyList(), readmePath = "") }
        checkStarred(repo)
        // 每个请求独立 launch、谁先回来谁先更新：README 不再被最慢的接口拖住
        viewModelScope.launch {
            val v = api.readme(o, r)
            if (_ui.value.selectedRepo?.fullName == repo.fullName) _ui.update { it.copy(readme = v) }
        }
        viewModelScope.launch {
            val v = api.readmeVariants(o, r, repo.defaultBranch)
            if (_ui.value.selectedRepo?.fullName == repo.fullName)
                _ui.update { it.copy(readmeVariants = v, readmePath = v.firstOrNull().orEmpty()) }
        }
        viewModelScope.launch {
            // GitHub 默认关闭 fork 仓库的 Issues（API 返回 410），改从原仓库读取，
            // 这样复刻项目也能看 Issues；界面会标明来源并提供原仓库讨论入口。
            val io = parent?.substringBefore('/') ?: o
            val ir = parent?.substringAfter('/') ?: r
            val v = runCatching { api.issues(io, ir) }.getOrDefault(emptyList())
            if (_ui.value.selectedRepo?.fullName == repo.fullName) _ui.update { it.copy(issues = v) }
        }
        viewModelScope.launch {
            val v = runCatching { api.pulls(o, r) }.getOrDefault(emptyList())
            if (_ui.value.selectedRepo?.fullName == repo.fullName) _ui.update { it.copy(pulls = v) }
        }
        viewModelScope.launch {
            val v = runCatching { api.commits(o, r) }.getOrDefault(emptyList())
            if (_ui.value.selectedRepo?.fullName == repo.fullName) _ui.update { it.copy(commits = v) }
        }
        viewModelScope.launch {
            val v = runCatching { api.releases(o, r) }.getOrDefault(emptyList())
            if (_ui.value.selectedRepo?.fullName == repo.fullName) _ui.update { it.copy(releases = v) }
        }
        viewModelScope.launch {
            val v = runCatching { api.tree(o, r, repo.defaultBranch).tree }.getOrDefault(emptyList())
            if (_ui.value.selectedRepo?.fullName == repo.fullName) _ui.update { it.copy(tree = v) }
        }
    }
    fun closeRepo() = _ui.update { it.copy(selectedRepo = null) }

    /** 切换 README 语言文档：仅在仓库里确实存在多份 README 时入口才出现。 */
    fun switchReadme(path: String) = viewModelScope.launch {
        val repo = _ui.value.selectedRepo ?: return@launch
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }; val r = repo.name
        _ui.update { it.copy(readmePath = path, readme = null) }
        val text = if (path == _ui.value.readmeVariants.firstOrNull()) api.readme(o, r)
            else api.file(o, r, path, repo.defaultBranch)
        if (_ui.value.readmePath == path)
            _ui.update { it.copy(readme = text ?: "（无法读取该语言文档）") }
    }
    fun openTreePath(path: String) = _ui.update { it.copy(treePath = path) }

    /** 代码预览：文件路径 → base64 内容 → 语法高亮 + 等宽字体渲染，同时给出下载地址。 */
    fun openFile(path: String) {
        val repo = _ui.value.selectedRepo ?: return
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        val kind = when {
            isImagePath(path) -> "image"
            isFontPath(path) -> "font"
            else -> "text"
        }
        _ui.update { it.copy(filePath = path, fileContent = null, filePreviewKind = kind,
            fileDownloadUrl = "https://raw.githubusercontent.com/$o/${repo.name}/${repo.defaultBranch}/$path") }
        // assets 目录下的图片、fonts 目录下的字体直接走原生预览，不再把 base64 解码成乱码文本
        if (kind != "text") return
        viewModelScope.launch {
            val txt = api.file(o, repo.name, path, repo.defaultBranch)
            _ui.update { it.copy(fileContent = txt ?: "（二进制或无法解码的文件）") }
        }
    }

    /** diff 渲染：PR files 或 commit files 共用一个页面。 */
    fun openPrDiff(pr: PullRequest) {
        val repo = _ui.value.selectedRepo ?: return
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        _ui.update { it.copy(diffTitle = "PR #${pr.number} ${pr.title}", diffFiles = emptyList()) }
        viewModelScope.launch {
            val f = runCatching { api.prFiles(o, repo.name, pr.number) }.getOrDefault(emptyList())
            _ui.update { it.copy(diffFiles = f) }
        }
    }
    fun openCommitDiff(c: Commit) {
        val repo = _ui.value.selectedRepo ?: return
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        _ui.update { it.copy(diffTitle = "提交 ${c.sha.take(7)}", diffFiles = emptyList()) }
        viewModelScope.launch {
            val f = runCatching { api.commitFiles(o, repo.name, c.sha) }.getOrDefault(emptyList())
            _ui.update { it.copy(diffFiles = f) }
        }
    }

    /** 写代码页选择目标仓库：只切 selectedRepo，不触发仓库详情页的整套加载。 */
    fun setWritingRepo(repo: Repo) = _ui.update { it.copy(selectedRepo = repo) }

    // ---- App 内代码编辑器 + 云端编译闭环 ----
    /** 打开可写编辑器：读文件内容与 sha（更新已有文件必须带 sha）。 */
    fun openEditor(path: String) {
        val repo = _ui.value.selectedRepo ?: return
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        _ui.update { it.copy(editorPath = path, editorText = "", editorSha = "",
            editorMessage = "Update ${path.substringAfterLast('/')}") }
        viewModelScope.launch {
            val c = api.fileWithSha(o, repo.name, path, repo.defaultBranch)
            val text = c?.let {
                if (it.encoding == "base64") runCatching {
                    String(android.util.Base64.decode(it.content.replace("\n", ""),
                        android.util.Base64.DEFAULT)) }.getOrNull() else it.content
            } ?: ""
            _ui.update { it.copy(editorText = text, editorSha = c?.sha.orEmpty()) }
        }
    }
    fun onEditorText(v: String) = _ui.update { it.copy(editorText = v) }
    fun onEditorMessage(v: String) = _ui.update { it.copy(editorMessage = v) }
    /** 提交到 Contents API；若仓库有 Actions 工作流，提交本身即触发云端编译。 */
    fun saveEditor() {
        val st = _ui.value
        val repo = st.selectedRepo ?: return
        if (st.editorPath.isBlank()) return
        val o = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        _ui.update { it.copy(editorSaving = true) }
        viewModelScope.launch {
            val b64 = android.util.Base64.encodeToString(
                st.editorText.toByteArray(), android.util.Base64.NO_WRAP)
            val r = runCatching {
                api.putFile(o, repo.name, st.editorPath,
                    st.editorMessage.ifBlank { "Update ${st.editorPath.substringAfterLast('/')}" },
                    b64, repo.defaultBranch, st.editorSha.ifBlank { null })
            }.getOrNull()
            val ok = r?.isSuccessful == true
            api.fileWithSha(o, repo.name, st.editorPath, repo.defaultBranch)?.let { c ->
                _ui.update { it.copy(editorSha = c.sha) }
            }
            _ui.update { it.copy(editorSaving = false,
                error = if (ok) null else "提交失败：请检查令牌是否有 repo 写权限") }
            if (ok) loadActions(repo.fullName)
        }
    }

    /** 打开 Actions 页：工作流列表 + 最近运行记录。 */
    fun openActions() {
        val repo = _ui.value.selectedRepo ?: return
        loadActions(repo.fullName)
    }
    private fun loadActions(fullName: String) {
        val o = fullName.substringBefore('/'); val r = fullName.substringAfter('/')
        _ui.update { it.copy(actionsRepo = fullName, actionsLoading = true,
            workflows = emptyList(), runs = emptyList(), runJobs = emptyList(), runLogs = null) }
        viewModelScope.launch {
            val wf = api.workflows(o, r)
            val rs = api.workflowRuns(o, r)
            _ui.update { it.copy(workflows = wf, runs = rs, actionsLoading = false) }
        }
    }
    /** workflow_dispatch 手动触发一次云端构建。 */
    fun triggerWorkflow(id: Long) {
        val full = _ui.value.actionsRepo
        if (full.isBlank()) return
        val o = full.substringBefore('/'); val r = full.substringAfter('/')
        val ref = _ui.value.selectedRepo?.defaultBranch ?: "main"
        _ui.update { it.copy(actionsLoading = true) }
        viewModelScope.launch {
            val ok = api.dispatchWorkflow(o, r, id, ref)
            delay(1200)
            val rs = api.workflowRuns(o, r)
            _ui.update { it.copy(runs = rs, actionsLoading = false,
                error = if (ok) null else "触发失败：工作流需启用 workflow_dispatch 且令牌有 actions 写权限") }
        }
    }
    fun refreshRuns() {
        val full = _ui.value.actionsRepo
        if (full.isBlank()) return
        viewModelScope.launch {
            val rs = api.workflowRuns(full.substringBefore('/'), full.substringAfter('/'))
            _ui.update { it.copy(runs = rs) }
        }
    }
    /** 展开某次运行的作业，并自动取第一个作业的日志。 */
    fun openRun(runId: Long) {
        val full = _ui.value.actionsRepo
        if (full.isBlank()) return
        val o = full.substringBefore('/'); val r = full.substringAfter('/')
        viewModelScope.launch {
            val jobs = api.runJobs(o, r, runId)
            _ui.update { it.copy(runJobs = jobs, runLogs = null) }
            jobs.firstOrNull()?.let { viewJobLogs(it.id) }
        }
    }
    fun viewJobLogs(jobId: Long) {
        val full = _ui.value.actionsRepo
        if (full.isBlank()) return
        viewModelScope.launch {
            val text = api.jobLogs(full.substringBefore('/'), full.substringAfter('/'), jobId)
            _ui.update { it.copy(runLogs = text ?: "日志暂不可用（GitHub 返回压缩包格式），请在网页查看完整日志。") }
        }
    }
}
