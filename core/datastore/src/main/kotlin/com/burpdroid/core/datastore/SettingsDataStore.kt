package com.burpdroid.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "burpdroid_settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val proxyPort = intPreferencesKey("proxy_port")
        val proxyRunning = booleanPreferencesKey("proxy_running")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val interceptEnabled = booleanPreferencesKey("intercept_enabled")
        val caInstalled = booleanPreferencesKey("ca_installed")
        val userName = stringPreferencesKey("user_name")
    }

    val proxyPort: Flow<Int> = context.dataStore.data.map { it[Keys.proxyPort] ?: 8080 }
    val proxyRunning: Flow<Boolean> = context.dataStore.data.map { it[Keys.proxyRunning] ?: false }
    val darkTheme: Flow<Boolean> = context.dataStore.data.map { it[Keys.darkTheme] ?: true }
    val interceptEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.interceptEnabled] ?: false }
    val caInstalled: Flow<Boolean> = context.dataStore.data.map { it[Keys.caInstalled] ?: false }
    val userName: Flow<String> = context.dataStore.data.map { it[Keys.userName] ?: "" }

    suspend fun setProxyPort(port: Int) {
        context.dataStore.edit { it[Keys.proxyPort] = port }
    }

    suspend fun setProxyRunning(running: Boolean) {
        context.dataStore.edit { it[Keys.proxyRunning] = running }
    }

    suspend fun setInterceptEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.interceptEnabled] = enabled }
    }

    suspend fun setCaInstalled(installed: Boolean) {
        context.dataStore.edit { it[Keys.caInstalled] = installed }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.userName] = name }
    }
}
