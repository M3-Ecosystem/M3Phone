package com.chooloo.www.chooloolib.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.chooloo.www.chooloolib.di.NumberLabelsDataStore
import com.chooloo.www.chooloolib.di.NumberNotesDataStore
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

/** Saves settings, speed dial, number labels and notes as one JSON document. */
@Singleton
class BackupRepository @Inject constructor(
    private val settings: DataStore<Preferences>,
    @NumberLabelsDataStore private val labels: DataStore<Preferences>,
    @NumberNotesDataStore private val notes: DataStore<Preferences>,
) {
    suspend fun export(): String = JSONObject()
        .put(VERSION, 1)
        .put(SETTINGS, encode(settings.data.first()))
        .put(LABELS, encode(labels.data.first()))
        .put(NOTES, encode(notes.data.first()))
        .toString()

    /** Throws before changing anything when [json] is not a backup. */
    suspend fun restore(json: String) {
        val root = JSONObject(json)
        require(root.has(VERSION)) { "Not a backup" }
        val restores = listOf(settings to SETTINGS, labels to LABELS, notes to NOTES)
            .map { (store, name) -> store to decode(root.getJSONObject(name)) }
        restores.forEach { (store, entries) ->
            store.edit { preferences ->
                preferences.clear()
                entries.forEach { it(preferences) }
            }
        }
    }

    private fun encode(preferences: Preferences) = JSONObject().also { out ->
        preferences.asMap().forEach { (key, value) ->
            val (type, json) = when (value) {
                is Boolean -> "b" to value
                is String -> "s" to value
                is Int -> "i" to value
                is Long -> "l" to value
                is Float -> "f" to value.toDouble()
                is Double -> "d" to value
                is Set<*> -> "ss" to JSONArray(value.toList())
                else -> return@forEach
            }
            out.put(key.name, JSONObject().put("t", type).put("v", json))
        }
    }

    private fun decode(json: JSONObject): List<(MutablePreferences) -> Unit> =
        json.keys().asSequence().map { name ->
            val entry = json.getJSONObject(name)
            val apply: (MutablePreferences) -> Unit = when (entry.getString("t")) {
                "b" -> { p -> p[booleanPreferencesKey(name)] = entry.getBoolean("v") }

                "s" -> { p -> p[stringPreferencesKey(name)] = entry.getString("v") }

                "i" -> { p -> p[intPreferencesKey(name)] = entry.getInt("v") }

                "l" -> { p -> p[longPreferencesKey(name)] = entry.getLong("v") }

                "f" -> { p -> p[floatPreferencesKey(name)] = entry.getDouble("v").toFloat() }

                "d" -> { p -> p[doublePreferencesKey(name)] = entry.getDouble("v") }

                "ss" -> { p ->
                    val array = entry.getJSONArray("v")
                    p[stringSetPreferencesKey(name)] =
                        List(array.length(), array::getString).toSet()
                }

                else -> error("Unknown type")
            }
            apply
        }.toList()

    private companion object {
        const val VERSION = "version"
        const val SETTINGS = "settings"
        const val LABELS = "labels"
        const val NOTES = "notes"
    }
}
