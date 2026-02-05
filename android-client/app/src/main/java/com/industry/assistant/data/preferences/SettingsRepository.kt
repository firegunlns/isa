package com.industry.assistant.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object PreferencesKeys {
    val SERVER_URL = stringPreferencesKey("server_url")
    val ALIYUN_ACCESS_KEY = stringPreferencesKey("aliyun_access_key")
    val ALIYUN_ACCESS_KEY_SECRET = stringPreferencesKey("aliyun_access_key_secret")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val CURRENT_INDUSTRY = stringPreferencesKey("current_industry")
}

class SettingsRepository(private val context: Context) {
    
    private val dataStore = context.dataStore

    val serverUrl: Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.SERVER_URL] ?: "http://192.168.1.100:8000/"
    }

    val aliyunAccessKey: Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ALIYUN_ACCESS_KEY] ?: ""
    }

    val aliyunAccessKeySecret: Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.ALIYUN_ACCESS_KEY_SECRET] ?: ""
    }

    val themeMode: Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.THEME_MODE] ?: "light"
    }

    val currentIndustry: Flow<String> = dataStore.data.map { preferences ->
        preferences[PreferencesKeys.CURRENT_INDUSTRY] ?: "general"
    }

    suspend fun saveServerUrl(url: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SERVER_URL] = url
        }
    }

    suspend fun saveAliyunKeys(accessKey: String, secret: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ALIYUN_ACCESS_KEY] = accessKey
            preferences[PreferencesKeys.ALIYUN_ACCESS_KEY_SECRET] = secret
        }
    }

    suspend fun saveThemeMode(mode: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode
        }
    }

    suspend fun saveCurrentIndustry(industry: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.CURRENT_INDUSTRY] = industry
        }
    }
}
