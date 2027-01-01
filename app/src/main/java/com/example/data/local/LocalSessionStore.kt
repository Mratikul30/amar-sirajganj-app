package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.directoryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "amar_sirajganj_prefs"
)

data class AppPreferences(
    val language: AppLanguage = AppLanguage.BN,
    val palette: AppThemePalette = AppThemePalette.JAMUNA_TEAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val selectedUpazila: String? = null,
    val savedPostIds: Set<String> = emptySet()
)

class LocalSessionStore(private val context: Context) {
    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ROLE = stringPreferencesKey("user_role")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_AVATAR_URL = stringPreferencesKey("user_avatar_url")
        val USER_BIO = stringPreferencesKey("user_bio")
        val IS_DEMO_SESSION = booleanPreferencesKey("is_demo_session")
        val SELECTED_UPAZILA = stringPreferencesKey("selected_upazila")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val THEME_PALETTE = stringPreferencesKey("theme_palette")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SAVED_POST_IDS = stringSetPreferencesKey("saved_post_ids")
    }

    val sessionFlow: Flow<UserSession?> = context.directoryDataStore.data.map { prefs ->
        val email = prefs[Keys.USER_EMAIL]
        if (email.isNullOrBlank()) {
            null
        } else {
            val role = runCatching {
                UserRole.valueOf(prefs[Keys.USER_ROLE] ?: UserRole.USER.name)
            }.getOrDefault(UserRole.USER)
            UserSession(
                id = prefs[Keys.USER_ID] ?: "local-user",
                email = email,
                displayName = prefs[Keys.USER_NAME] ?: email.substringBefore("@"),
                role = role,
                accessToken = prefs[Keys.ACCESS_TOKEN] ?: "",
                refreshToken = prefs[Keys.REFRESH_TOKEN] ?: "",
                avatarUrl = prefs[Keys.USER_AVATAR_URL]?.takeIf { it.isNotBlank() },
                bio = prefs[Keys.USER_BIO]?.takeIf { it.isNotBlank() },
                isDemoSession = prefs[Keys.IS_DEMO_SESSION] ?: true
            )
        }
    }

    val preferencesFlow: Flow<AppPreferences> = context.directoryDataStore.data.map { prefs ->
        val lang = runCatching {
            AppLanguage.valueOf(prefs[Keys.APP_LANGUAGE] ?: AppLanguage.BN.name)
        }.getOrDefault(AppLanguage.BN)
        val palette = runCatching {
            AppThemePalette.valueOf(prefs[Keys.THEME_PALETTE] ?: AppThemePalette.JAMUNA_TEAL.name)
        }.getOrDefault(AppThemePalette.JAMUNA_TEAL)
        val mode = runCatching {
            ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
        }.getOrDefault(ThemeMode.SYSTEM)
        AppPreferences(
            language = lang,
            palette = palette,
            themeMode = mode,
            selectedUpazila = prefs[Keys.SELECTED_UPAZILA],
            savedPostIds = prefs[Keys.SAVED_POST_IDS] ?: emptySet()
        )
    }

    suspend fun saveSession(session: UserSession) {
        context.directoryDataStore.edit { prefs ->
            prefs[Keys.USER_ID] = session.id
            prefs[Keys.USER_EMAIL] = session.email
            prefs[Keys.USER_NAME] = session.displayName
            prefs[Keys.USER_ROLE] = session.role.name
            prefs[Keys.ACCESS_TOKEN] = session.accessToken
            if (session.refreshToken.isBlank()) {
                prefs.remove(Keys.REFRESH_TOKEN)
            } else {
                prefs[Keys.REFRESH_TOKEN] = session.refreshToken
            }
            if (session.avatarUrl.isNullOrBlank()) {
                prefs.remove(Keys.USER_AVATAR_URL)
            } else {
                prefs[Keys.USER_AVATAR_URL] = session.avatarUrl
            }
            if (session.bio.isNullOrBlank()) {
                prefs.remove(Keys.USER_BIO)
            } else {
                prefs[Keys.USER_BIO] = session.bio
            }
            prefs[Keys.IS_DEMO_SESSION] = session.isDemoSession
        }
    }

    suspend fun clearSession() {
        context.directoryDataStore.edit { prefs ->
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_EMAIL)
            prefs.remove(Keys.USER_NAME)
            prefs.remove(Keys.USER_ROLE)
            prefs.remove(Keys.ACCESS_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_AVATAR_URL)
            prefs.remove(Keys.USER_BIO)
            prefs.remove(Keys.IS_DEMO_SESSION)
        }
    }

    suspend fun saveSelectedUpazila(upazila: String) {
        context.directoryDataStore.edit { prefs ->
            prefs[Keys.SELECTED_UPAZILA] = upazila
        }
    }

    suspend fun saveLanguage(language: AppLanguage) {
        context.directoryDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }

    suspend fun saveThemePalette(palette: AppThemePalette) {
        context.directoryDataStore.edit { prefs ->
            prefs[Keys.THEME_PALETTE] = palette.name
        }
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.directoryDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun saveSavedPostIds(ids: Set<String>) {
        context.directoryDataStore.edit { prefs ->
            prefs[Keys.SAVED_POST_IDS] = ids
        }
    }
}
