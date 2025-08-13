package com.azysmn.checkup119.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferencesRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private val userNameKey = stringPreferencesKey("user_name")
    private val userIdKey = stringPreferencesKey("user_id")

    val userName: Flow<String?> = context.dataStore.data.map { it[userNameKey] }
    val userId: Flow<String?> = context.dataStore.data.map { it[userIdKey] }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { it[userNameKey] = name }
    }

    suspend fun saveUserId(id: String) {
        context.dataStore.edit { it[userIdKey] = id }
    }
}