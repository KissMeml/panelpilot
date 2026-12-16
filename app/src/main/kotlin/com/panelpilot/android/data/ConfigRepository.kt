package com.panelpilot.android.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.panelDataStore by preferencesDataStore(name = "panel_config")

data class PanelStoreState(
    val profiles: List<PanelProfile> = emptyList(),
    val activeId: String? = null,
)

class ConfigRepository(private val context: Context) {
    private val baseUrlKey = stringPreferencesKey("panel_base_url")
    private val apiKeyKey = stringPreferencesKey("panel_api_key")
    private val profilesKey = stringPreferencesKey("panel_profiles")
    private val activeIdKey = stringPreferencesKey("panel_active_id")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun parseProfiles(prefs: androidx.datastore.preferences.core.Preferences): List<PanelProfile> {
        val raw = prefs[profilesKey]
        if (!raw.isNullOrEmpty()) {
            return runCatching {
                json.decodeFromString(ListSerializer(PanelProfile.serializer()), raw)
            }.getOrDefault(emptyList())
        }
        val legacyUrl = prefs[baseUrlKey]
        val legacyKey = prefs[apiKeyKey]
        return if (!legacyUrl.isNullOrEmpty() && !legacyKey.isNullOrEmpty()) {
            listOf(PanelProfile("default", defaultName(legacyUrl), legacyUrl, legacyKey))
        } else {
            emptyList()
        }
    }

    private fun activeIdOf(
        prefs: androidx.datastore.preferences.core.Preferences,
        profiles: List<PanelProfile>,
    ): String? {
        val saved = prefs[activeIdKey]
        return if (profiles.any { it.id == saved }) saved else profiles.firstOrNull()?.id
    }

    val stateFlow: Flow<PanelStoreState> = context.panelDataStore.data.map { prefs ->
        val profiles = parseProfiles(prefs)
        PanelStoreState(profiles = profiles, activeId = activeIdOf(prefs, profiles))
    }.distinctUntilChanged()

    val configFlow: Flow<PanelConfig?> = stateFlow.map { state ->
        state.profiles.firstOrNull { it.id == state.activeId }?.let { PanelConfig(it.baseUrl, it.apiKey) }
    }.distinctUntilChanged()

    suspend fun saveProfile(
        id: String?,
        name: String,
        baseUrl: String,
        apiKey: String,
    ): PanelProfile {
        val normalized = PanelConfig.normalizeUrl(baseUrl)
        val trimmedKey = apiKey.trim()
        val current = stateFlow.first()
        val targetId = id?.takeIf { existing -> current.profiles.any { it.id == existing } }
            ?: UUID.randomUUID().toString()
        val profile = PanelProfile(
            id = targetId,
            name = name.trim().ifEmpty { defaultName(normalized) },
            baseUrl = normalized,
            apiKey = trimmedKey,
        )
        val isExisting = current.profiles.any { it.id == targetId }
        val updated = if (isExisting) {
            current.profiles.map { if (it.id == targetId) profile else it }
        } else {
            current.profiles + profile
        }
        // Adding a panel switches to it; editing an inactive panel keeps the current one.
        val nextActive = if (isExisting && current.activeId != null && current.activeId != targetId) {
            current.activeId
        } else {
            targetId
        }
        context.panelDataStore.edit { prefs ->
            prefs[profilesKey] = json.encodeToString(ListSerializer(PanelProfile.serializer()), updated)
            prefs[activeIdKey] = nextActive
            prefs.remove(baseUrlKey)
            prefs.remove(apiKeyKey)
        }
        return profile
    }

    suspend fun switchProfile(id: String) {
        context.panelDataStore.edit { prefs ->
            prefs[activeIdKey] = id
        }
    }

    suspend fun deleteProfile(id: String) {
        val current = stateFlow.first()
        val remaining = current.profiles.filterNot { it.id == id }
        val newActive = if (current.activeId == id) remaining.firstOrNull()?.id else current.activeId
        context.panelDataStore.edit { prefs ->
            prefs[profilesKey] = json.encodeToString(ListSerializer(PanelProfile.serializer()), remaining)
            if (newActive != null) prefs[activeIdKey] = newActive else prefs.remove(activeIdKey)
        }
    }

    suspend fun clear() {
        context.panelDataStore.edit { prefs ->
            prefs.remove(baseUrlKey)
            prefs.remove(apiKeyKey)
            prefs.remove(profilesKey)
            prefs.remove(activeIdKey)
        }
    }

    companion object {
        fun defaultName(baseUrl: String): String {
            val host = baseUrl.removePrefix("https://").removePrefix("http://").substringBefore('/')
            return host.ifEmpty { "我的面板" }
        }
    }
}
