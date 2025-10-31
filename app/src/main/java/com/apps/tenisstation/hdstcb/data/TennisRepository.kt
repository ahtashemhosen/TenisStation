package com.apps.tenisstation.hdstcb.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tennis_data")

class TennisRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }
    
    companion object {
        private val PLAYERS_KEY = stringPreferencesKey("players")
        private val MATCH_RESULTS_KEY = stringPreferencesKey("match_results")
    }
    
    suspend fun savePlayers(players: List<Player>) {
        context.dataStore.edit { preferences ->
            preferences[PLAYERS_KEY] = json.encodeToString(players)
        }
    }
    
    fun getPlayers(): Flow<List<Player>> {
        return context.dataStore.data.map { preferences ->
            val playersJson = preferences[PLAYERS_KEY] ?: "[]"
            json.decodeFromString<List<Player>>(playersJson)
        }
    }
    
    suspend fun saveMatchResult(matchResult: MatchResult) {
        context.dataStore.edit { preferences ->
            val currentResultsJson = preferences[MATCH_RESULTS_KEY] ?: "[]"
            val currentResults = json.decodeFromString<List<MatchResult>>(currentResultsJson).toMutableList()
            currentResults.add(matchResult)
            preferences[MATCH_RESULTS_KEY] = json.encodeToString(currentResults)
        }
    }
    
    fun getMatchResults(): Flow<List<MatchResult>> {
        return context.dataStore.data.map { preferences ->
            val resultsJson = preferences[MATCH_RESULTS_KEY] ?: "[]"
            json.decodeFromString<List<MatchResult>>(resultsJson)
        }
    }
    
    suspend fun clearAllData() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
    
    suspend fun updatePlayerPoints(playerName: String, points: Int) {
        context.dataStore.edit { preferences ->
            val playersJson = preferences[PLAYERS_KEY] ?: "[]"
            val players = json.decodeFromString<List<Player>>(playersJson).toMutableList()
            val player = players.find { it.name == playerName }
            if (player != null) {
                player.totalPoints += points
                player.matchesWon++
            } else {
                players.add(Player(playerName, points, 1))
            }
            preferences[PLAYERS_KEY] = json.encodeToString(players)
        }
    }
}

