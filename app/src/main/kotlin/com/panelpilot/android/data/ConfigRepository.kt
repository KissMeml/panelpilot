package com.panelpilot.android.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.panelDataStore by preferencesDataStore(name = "panel_config")

class ConfigRepository(private val context: Context) {
    private val baseUrlKey = stringPreferencesKey("panel_base_url")
    private val apiKeyKey = stringPreferencesKey("panel_api_key")

    val configFlow: Flow<PanelConfig?> = context.panelDataStore.data.map { prefs ->
        val baseUrl = prefs[baseUrlKey]
        val apiKey = prefs[apiKeyKey]
        if (baseUrl.isNullOrEmpty() || apiKey.isNullOrEmpty()) {
            null
        } else {
            PanelConfig(baseUrl, apiKey)
        }
    }

    suspend fun save(baseUrl: String, apiKey: String): PanelConfig {
        val normalized = PanelConfig.normalizeUrl(baseUrl)
        val config = PanelConfig(normalized, apiKey.trim())
        context.panelDataStore.edit { prefs ->
            prefs[baseUrlKey] = config.baseUrl
            prefs[apiKeyKey] = config.apiKey
        }
        return config
    }

    suspend fun clear() {
        context.panelDataStore.edit { prefs ->
            prefs.remove(baseUrlKey)
            prefs.remove(apiKeyKey)
        }
    }
}
