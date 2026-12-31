package io.github.miyukiru.octonya.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.ds: DataStore<Preferences> by preferencesDataStore(name = "octonya")

/** 一个已添加的 GitHub 账号。token 仅存本机 DataStore，不上传。 */
data class Account(val id: String = "", val login: String = "", val token: String = "",
                   val avatarUrl: String = "")

data class AppSettings(
    val token: String? = null,
    val themeId: String = "default",
    val customPrimary: String = "#cba6f7", val customBackground: String = "#1e1e2e",
    val customSurface: String = "#181825", val customAccent: String = "#94e2d5",
    val backgroundImage: String? = null,
    val scale: Float = 1f,
    val syntaxId: String = "one_dark_pro",
    val expressive: Boolean = false,
    val iconPreset: Int = 5,
    val mirrorId: String = "direct", val mirrorCustom: String = "",
    val deviceClientId: String = "",
    val aboutShown: Boolean = false,
    val lightMode: Boolean = false,
    // system / light / dark；默认跟随系统深浅
    val themeMode: String = "system",
    val accounts: List<Account> = emptyList(), val activeAccountId: String? = null,
    // 差异视图：HTML 参考主题 + 三个可切换样式；"classic" 为原来的语法色板方案
    val diffThemeId: String = "default", val diffHunkStyle: String = "pill",
    val diffInlineStyle: String = "bg", val diffHunkColor: String = "semantic",
    // @@ 行底色（可关）、正文自动换行、Fork 标准术语
    val diffHunkShade: Boolean = false, val diffWrap: Boolean = true,
    val forkTerm: String = "fuke",
    // 富文本渲染引擎：commonmark（默认）/ mdr / legacy（原自研解析，可随时回退）
    val markdownEngine: String = "commonmark",
    /** 搜索历史（最近 12 条，倒序），仅存本机。 */
    val searchHistory: List<String> = emptyList(),
    /** 宽屏（>=600dp）双栏布局；关掉即回到原来的单栏全屏 UI。 */
    val dualPane: Boolean = true
)

/** Fork 标准术语：默认「复刻」，可选「派生」或纯英文 Fork。 */
enum class ForkTerm(val id: String, val label: String) {
    FUKE("fuke", "复刻"), PAISHENG("paisheng", "派生"), FORK("fork", "Fork");
    val action: String get() = label
    val listTitle: String get() = when (this) {
        FUKE -> "我复刻的项目"; PAISHENG -> "我派生的项目"; FORK -> "My forks"
    }
    val sectionLabel: String get() = when (this) {
        FUKE -> "复刻项目"; PAISHENG -> "派生项目"; FORK -> "Forks"
    }
    fun ofRepo(fullName: String): String = when (this) {
        FUKE -> "复刻自 $fullName"; PAISHENG -> "派生自 $fullName"; FORK -> "Forks of $fullName"
    }
    fun fromParent(fullName: String): String = when (this) {
        FUKE -> "复刻自 $fullName"; PAISHENG -> "派生自 $fullName"; FORK -> "Forked from $fullName"
    }
    companion object { fun of(id: String) = entries.firstOrNull { it.id == id } ?: FUKE }
}

class SettingsStore(private val context: Context) {
    companion object {
        private val TOKEN = stringPreferencesKey("token")
        private val THEME = stringPreferencesKey("theme")
        private val CP = stringPreferencesKey("custom_primary")
        private val CB = stringPreferencesKey("custom_background")
        private val CS = stringPreferencesKey("custom_surface")
        private val CA = stringPreferencesKey("custom_accent")
        private val BG = stringPreferencesKey("background_image")
        private val SCALE = floatPreferencesKey("scale")
        private val SYNTAX = stringPreferencesKey("syntax")
        private val EXPRESSIVE = booleanPreferencesKey("expressive")
        private val ICON = intPreferencesKey("icon")
        private val MIRROR = stringPreferencesKey("mirror")
        private val MIRROR_CUSTOM = stringPreferencesKey("mirror_custom")
        private val CLIENT_ID = stringPreferencesKey("device_client_id")
        private val ABOUT_SHOWN = booleanPreferencesKey("about_shown")
        private val LIGHT_MODE = booleanPreferencesKey("light_mode")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val ACCOUNTS = stringPreferencesKey("accounts")
        private val ACTIVE_ACCOUNT = stringPreferencesKey("active_account")
        private val DIFF_THEME = stringPreferencesKey("diff_theme")
        private val DIFF_HUNK_STYLE = stringPreferencesKey("diff_hunk_style")
        private val DIFF_INLINE_STYLE = stringPreferencesKey("diff_inline_style")
        private val DIFF_HUNK_COLOR = stringPreferencesKey("diff_hunk_color")
        private val DIFF_HUNK_SHADE = booleanPreferencesKey("diff_hunk_shade")
        private val DIFF_WRAP = booleanPreferencesKey("diff_wrap")
        private val FORK_TERM = stringPreferencesKey("fork_term")
        private val MARKDOWN_ENGINE = stringPreferencesKey("markdown_engine")
        private val SEARCH_HISTORY = stringPreferencesKey("search_history")
        private val DUAL_PANE = booleanPreferencesKey("dual_pane")
        private val gson = Gson()
        private val accountListType = object : TypeToken<List<Account>>() {}.type

        private fun decode(raw: String?): List<Account> = runCatching {
            gson.fromJson<List<Account>>(raw ?: "", accountListType) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    val settings: Flow<AppSettings> = context.ds.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            // 老版本只有单个 token：首次读取时无缝迁移为第一个账号，不丢登录态
            val accounts = decode(p[ACCOUNTS]).ifEmpty {
                p[TOKEN]?.takeIf { it.isNotBlank() }?.let {
                    listOf(Account(id = "legacy", login = "账号 1", token = it))
                } ?: emptyList()
            }
            AppSettings(
            token = p[TOKEN], themeId = p[THEME] ?: "default",
            customPrimary = p[CP] ?: "#cba6f7", customBackground = p[CB] ?: "#1e1e2e",
            customSurface = p[CS] ?: "#181825", customAccent = p[CA] ?: "#94e2d5",
            backgroundImage = p[BG], scale = p[SCALE] ?: 1f,
            syntaxId = p[SYNTAX] ?: "one_dark_pro", expressive = p[EXPRESSIVE] ?: false,
            iconPreset = p[ICON] ?: 5, mirrorId = p[MIRROR] ?: "direct",
            mirrorCustom = p[MIRROR_CUSTOM] ?: "", deviceClientId = p[CLIENT_ID] ?: "",
            aboutShown = p[ABOUT_SHOWN] ?: false, lightMode = p[LIGHT_MODE] ?: false,
            // 默认始终跟随系统深浅，不再由旧版 light_mode 推断成固定深色
            themeMode = p[THEME_MODE] ?: "system",
            accounts = accounts, activeAccountId = p[ACTIVE_ACCOUNT] ?: accounts.firstOrNull()?.id,
            diffThemeId = p[DIFF_THEME] ?: "default", diffHunkStyle = p[DIFF_HUNK_STYLE] ?: "pill",
            diffInlineStyle = p[DIFF_INLINE_STYLE] ?: "bg", diffHunkColor = p[DIFF_HUNK_COLOR] ?: "semantic",
            diffHunkShade = p[DIFF_HUNK_SHADE] ?: false, diffWrap = p[DIFF_WRAP] ?: true,
            forkTerm = p[FORK_TERM] ?: "fuke",
            markdownEngine = p[MARKDOWN_ENGINE] ?: "commonmark",
            searchHistory = runCatching {
                gson.fromJson<List<String>>(p[SEARCH_HISTORY] ?: "",
                    object : TypeToken<List<String>>() {}.type) ?: emptyList()
            }.getOrDefault(emptyList()),
            dualPane = p[DUAL_PANE] ?: true) }

    private suspend fun edit(block: MutablePreferences.() -> Unit) { context.ds.edit { it.block() } }

    suspend fun setToken(v: String?) = edit { if (v == null) remove(TOKEN) else set(TOKEN, v) }

    /** 添加账号并立即切换过去；同时写 TOKEN 以复用现有的「token 变化即刷新」链路。 */
    suspend fun addAccount(token: String, login: String, avatarUrl: String = ""): Account {
        val acc = Account(id = "acc_" + System.currentTimeMillis() + "_" + token.take(6).hashCode(),
            login = login.ifBlank { "未命名账号" }, token = token, avatarUrl = avatarUrl)
        edit {
            val list = decode(this[ACCOUNTS]).filterNot { it.token == token } + acc
            set(ACCOUNTS, gson.toJson(list))
            set(ACTIVE_ACCOUNT, acc.id)
            set(TOKEN, token)
        }
        return acc
    }
    /** 老账号（单 token 迁移而来）或资料更新后回填头像，不改动令牌。 */
    suspend fun updateAccountAvatar(id: String, avatarUrl: String) = edit {
        if (avatarUrl.isBlank()) return@edit
        val list = decode(this[ACCOUNTS]).map { if (it.id == id) it.copy(avatarUrl = avatarUrl) else it }
        set(ACCOUNTS, gson.toJson(list))
    }
    suspend fun switchAccount(id: String) = edit {
        val acc = decode(this[ACCOUNTS]).firstOrNull { it.id == id } ?: return@edit
        set(ACTIVE_ACCOUNT, id)
        set(TOKEN, acc.token)
    }
    suspend fun removeAccount(id: String) = edit {
        val list = decode(this[ACCOUNTS]).filterNot { it.id == id }
        set(ACCOUNTS, gson.toJson(list))
        if (this[ACTIVE_ACCOUNT] == id) {
            val next = list.firstOrNull()
            if (next == null) { remove(ACTIVE_ACCOUNT); remove(TOKEN) }
            else { set(ACTIVE_ACCOUNT, next.id); set(TOKEN, next.token) }
        }
    }
    /** 退出登录：只清当前令牌与激活态，保留账号列表便于切回。 */
    suspend fun deactivate() = edit { remove(TOKEN); remove(ACTIVE_ACCOUNT) }
    suspend fun setDiffTheme(v: String) = edit { set(DIFF_THEME, v) }
    suspend fun setDiffHunkStyle(v: String) = edit { set(DIFF_HUNK_STYLE, v) }
    suspend fun setDiffInlineStyle(v: String) = edit { set(DIFF_INLINE_STYLE, v) }
    suspend fun setDiffHunkColor(v: String) = edit { set(DIFF_HUNK_COLOR, v) }
    suspend fun setDiffHunkShade(v: Boolean) = edit { set(DIFF_HUNK_SHADE, v) }
    suspend fun setDiffWrap(v: Boolean) = edit { set(DIFF_WRAP, v) }
    suspend fun setForkTerm(v: String) = edit { set(FORK_TERM, v) }
    suspend fun setTheme(v: String) = edit { set(THEME, v) }
    suspend fun setCustom(p: String, b: String, s: String, a: String) =
        edit { set(CP, p); set(CB, b); set(CS, s); set(CA, a) }
    suspend fun setBackgroundImage(v: String?) = edit { if (v == null) remove(BG) else set(BG, v) }
    suspend fun setScale(v: Float) = edit { set(SCALE, v) }
    suspend fun setSyntax(v: String) = edit { set(SYNTAX, v) }
    suspend fun setExpressive(v: Boolean) = edit { set(EXPRESSIVE, v) }
    suspend fun setIcon(v: Int) = edit { set(ICON, v) }
    suspend fun setMirror(v: String) = edit { set(MIRROR, v) }
    suspend fun setMirrorCustom(v: String) = edit { set(MIRROR_CUSTOM, v) }
    suspend fun setClientId(v: String) = edit { set(CLIENT_ID, v) }
    suspend fun setAboutShown(v: Boolean) = edit { set(ABOUT_SHOWN, v) }
    suspend fun setLightMode(v: Boolean) = edit { set(LIGHT_MODE, v) }
    suspend fun setThemeMode(v: String) = edit { set(THEME_MODE, v) }
    suspend fun setMarkdownEngine(v: String) = edit { set(MARKDOWN_ENGINE, v) }
    /** 记录一次搜索：去重后置于首位，最多 12 条。 */
    suspend fun addSearchHistory(q: String) = edit {
        val cur = runCatching {
            gson.fromJson<List<String>>(this[SEARCH_HISTORY] ?: "",
                object : TypeToken<List<String>>() {}.type) ?: emptyList()
        }.getOrDefault(emptyList())
        val next = (listOf(q.trim()) + cur.filterNot { it == q.trim() })
            .filter { it.isNotBlank() }.distinct().take(12)
        set(SEARCH_HISTORY, gson.toJson(next))
    }
    suspend fun clearSearchHistory() = edit { remove(SEARCH_HISTORY) }
    suspend fun setDualPane(v: Boolean) = edit { set(DUAL_PANE, v) }
}

object TokenCache { @Volatile var token: String? = null }
