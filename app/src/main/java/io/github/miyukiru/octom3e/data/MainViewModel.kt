package io.github.miyukiru.octom3e.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.miyukiru.octom3e.theme.M3EThemeType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val token: String? = null,
    val theme: M3EThemeType = M3EThemeType.CATPPUCCIN_MOCHA,
    val loading: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val repos: List<Repo> = emptyList(),
    val searchQuery: String = "",
    val searching: Boolean = false,
    val searchResults: List<Repo> = emptyList(),
    val selectedRepo: Repo? = null,
    val issues: List<Issue> = emptyList(),
    val readme: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = TokenStore(app)
    private val api = GitHubRepository()

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            store.token.collect { token ->
                TokenCache.token = token
                _ui.update { it.copy(token = token) }
                if (!token.isNullOrBlank()) loadHome()
            }
        }
        // §5.2：主题变化只更新状态，由 M3ETheme 的 Crossfade 完成过渡，不重启 Activity
        viewModelScope.launch {
            store.theme.collect { theme -> _ui.update { it.copy(theme = theme) } }
        }
    }

    fun login(token: String) = viewModelScope.launch {
        val cleaned = token.trim()
        if (cleaned.isBlank()) {
            _ui.update { it.copy(error = "令牌不能为空") }
            return@launch
        }
        store.saveToken(cleaned)
    }

    fun logout() = viewModelScope.launch {
        store.clearToken()
        _ui.update { UiState(theme = it.theme) }
    }

    fun setTheme(theme: M3EThemeType) = viewModelScope.launch { store.saveTheme(theme) }

    fun refresh() = loadHome()

    fun onSearchQueryChange(q: String) = _ui.update { it.copy(searchQuery = q) }

    fun search() = viewModelScope.launch {
        val q = _ui.value.searchQuery.trim()
        if (q.isBlank()) return@launch
        _ui.update { it.copy(searching = true, error = null) }
        runCatching { api.search(q) }
            .onSuccess { res ->
                _ui.update { it.copy(searching = false, searchResults = res.items) }
            }
            .onFailure { e ->
                _ui.update { it.copy(searching = false, error = e.message ?: "搜索失败") }
            }
    }

    fun openRepo(repo: Repo) = viewModelScope.launch {
        _ui.update { it.copy(selectedRepo = repo, issues = emptyList(), readme = null) }
        val owner = repo.owner.login.ifBlank { repo.fullName.substringBefore('/') }
        val (issues, readme) = runCatching { api.issues(owner, repo.name) }
            .getOrDefault(emptyList<Issue>()) to runCatching { api.readme(owner, repo.name) }.getOrNull()
        _ui.update { it.copy(issues = issues, readme = readme) }
    }

    fun closeRepo() = _ui.update { it.copy(selectedRepo = null, issues = emptyList(), readme = null) }

    fun clearError() = _ui.update { it.copy(error = null) }

    private fun loadHome() {
        viewModelScope.launch {
            _ui.update { it.copy(loading = true, error = null) }
            runCatching {
                val user = api.me()
                val repos = api.myRepos()
                user to repos
            }.onSuccess { (user, repos) ->
                _ui.update { it.copy(loading = false, user = user, repos = repos) }
            }.onFailure { e ->
                _ui.update { it.copy(loading = false, error = e.message ?: "请求失败") }
            }
        }
    }
}
