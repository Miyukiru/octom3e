package io.github.miyukiru.octom3e.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.miyukiru.octom3e.theme.M3EThemeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "octom3e")

/**
 * §5.2：主题状态必须持久化到 DataStore/Preferences。
 * PAT 同样存于此（明文，见 README 的安全说明；生产版应改用 EncryptedSharedPreferences / Keystore）。
 */
class TokenStore(private val context: Context) {
    companion object {
        private val KEY_TOKEN = stringPreferencesKey("github_pat")
        private val KEY_THEME = stringPreferencesKey("m3e_theme")
    }

    val token: Flow<String?> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { it[KEY_TOKEN] }

    val theme: Flow<M3EThemeType> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            runCatching { M3EThemeType.valueOf(prefs[KEY_THEME] ?: "") }
                .getOrDefault(M3EThemeType.CATPPUCCIN_MOCHA)
        }

    suspend fun saveToken(value: String) {
        context.dataStore.edit { it[KEY_TOKEN] = value }
        TokenCache.token = value
    }

    suspend fun clearToken() {
        context.dataStore.edit { it.remove(KEY_TOKEN) }
        TokenCache.token = null
    }

    suspend fun saveTheme(value: M3EThemeType) {
        // 只写 DataStore，不重启 Activity；由 ThemeProvider 层的 Crossfade 完成重组（§5.2）
        context.dataStore.edit { it[KEY_THEME] = value.name }
    }
}

/** OkHttp interceptor 不能 suspend，因此令牌在内存中持有只读副本。 */
object TokenCache {
    @Volatile
    var token: String? = null
}
