package com.example.tapedot.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.tapedot.model.UserPlaylist
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tapedot_prefs")

data class AppSettings(
    val isDarkMode: Boolean = true,
    val favoriteSongIds: Set<Long> = emptySet(),
    val playlists: List<UserPlaylist> = emptyList()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val PLAYLISTS_JSON = stringPreferencesKey("playlists_json")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            favoriteSongIds = prefs[Keys.FAVORITES]?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet(),
            playlists = parsePlaylists(prefs[Keys.PLAYLISTS_JSON])
        )
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = isDark }
    }

    suspend fun toggleFavorite(songId: Long) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            val key = songId.toString()
            if (!current.add(key)) current.remove(key)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun savePlaylists(playlists: List<UserPlaylist>) {
        val array = JSONArray()
        playlists.forEach { pl ->
            val obj = JSONObject().apply {
                put("id", pl.id)
                put("name", pl.name)
                put("songIds", JSONArray(pl.songIds))
            }
            array.put(obj)
        }
        context.dataStore.edit { it[Keys.PLAYLISTS_JSON] = array.toString() }
    }

    private fun parsePlaylists(json: String?): List<UserPlaylist> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                val idsArr = obj.getJSONArray("songIds")
                val ids = (0 until idsArr.length()).map { idsArr.getLong(it) }
                UserPlaylist(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    songIds = ids
                )
            }
        }.getOrDefault(emptyList())
    }
}
