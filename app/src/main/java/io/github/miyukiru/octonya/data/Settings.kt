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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.ds: DataStore<Preferences> by preferencesDataStore(name = "octonya")

data class AppSettings(
    val token: String? = null,
    val themeId: String = "catppuccin",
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
    val lightMode: Boolean = false
)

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
    }

    val settings: Flow<AppSettings> = context.ds.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p -> AppSettings(
            token = p[TOKEN], themeId = p[THEME] ?: "catppuccin",
            customPrimary = p[CP] ?: "#cba6f7", customBackground = p[CB] ?: "#1e1e2e",
            customSurface = p[CS] ?: "#181825", customAccent = p[CA] ?: "#94e2d5",
            backgroundImage = p[BG], scale = p[SCALE] ?: 1f,
            syntaxId = p[SYNTAX] ?: "one_dark_pro", expressive = p[EXPRESSIVE] ?: false,
            iconPreset = p[ICON] ?: 5, mirrorId = p[MIRROR] ?: "direct",
            mirrorCustom = p[MIRROR_CUSTOM] ?: "", deviceClientId = p[CLIENT_ID] ?: "",
            aboutShown = p[ABOUT_SHOWN] ?: false, lightMode = p[LIGHT_MODE] ?: false) }

    private suspend fun edit(block: MutablePreferences.() -> Unit) { context.ds.edit { it.block() } }

    suspend fun setToken(v: String?) = edit { if (v == null) remove(TOKEN) else set(TOKEN, v) }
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
}

object TokenCache { @Volatile var token: String? = null }
