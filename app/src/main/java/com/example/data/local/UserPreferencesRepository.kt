package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.campusDataStore: DataStore<Preferences> by preferencesDataStore(name = "campus_memory_prefs")

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches_delimited")
        val SELECTED_GRAPH_CLUSTER = stringPreferencesKey("selected_graph_cluster")
        val DARK_MODE_OVERRIDE = booleanPreferencesKey("dark_mode_override")
    }

    val loggedInUserId: Flow<Long?> = context.campusDataStore.data.map { prefs ->
        prefs[Keys.LOGGED_IN_USER_ID]?.takeIf { it > 0L }
    }

    val recentSearches: Flow<List<String>> = context.campusDataStore.data.map { prefs ->
        val raw = prefs[Keys.RECENT_SEARCHES].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split("||").filter { it.isNotBlank() }
    }

    val selectedGraphCluster: Flow<String> = context.campusDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_GRAPH_CLUSTER] ?: "All"
    }

    val darkModeOverride: Flow<Boolean?> = context.campusDataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE_OVERRIDE]
    }

    suspend fun setLoggedInUserId(userId: Long?) {
        context.campusDataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.LOGGED_IN_USER_ID)
            } else {
                prefs[Keys.LOGGED_IN_USER_ID] = userId
            }
        }
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        context.campusDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]
                .orEmpty()
                .split("||")
                .filter { it.isNotBlank() && !it.equals(trimmed, ignoreCase = true) }
            val updated = (listOf(trimmed) + current).take(8)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString("||")
        }
    }

    suspend fun clearRecentSearches() {
        context.campusDataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_SEARCHES)
        }
    }

    suspend fun setSelectedGraphCluster(cluster: String) {
        context.campusDataStore.edit { prefs ->
            prefs[Keys.SELECTED_GRAPH_CLUSTER] = cluster
        }
    }
}
