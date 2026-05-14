package com.example.project

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "medicine_prefs")

class DataStoreManager(private val context: Context) {

    companion object {
        val MEDICINE_LIST = stringPreferencesKey("medicine_list")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SOS_CONTACT_NAME = stringPreferencesKey("sos_name")
        val SOS_CONTACT_NUMBER = stringPreferencesKey("sos_number")
        val USER_NAME = stringPreferencesKey("user_name")
        val PROFILE_IMAGE_URI = stringPreferencesKey("profile_image_uri")
        val USER_MOOD = stringPreferencesKey("user_mood")
        
        // Health Tracker Keys
        val HEART_RATE = stringPreferencesKey("heart_rate")
        val WATER_INTAKE = stringPreferencesKey("water_intake")
        val STEPS_COUNT = stringPreferencesKey("steps_count")
        val SLEEP_HOURS = stringPreferencesKey("sleep_hours")
    }

    suspend fun saveMedicineList(list: String) {
        context.dataStore.edit { prefs ->
            prefs[MEDICINE_LIST] = list
        }
    }

    suspend fun saveDarkMode(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE] = isDark
        }
    }

    suspend fun saveSOSContact(name: String, number: String) {
        context.dataStore.edit { prefs ->
            prefs[SOS_CONTACT_NAME] = name
            prefs[SOS_CONTACT_NUMBER] = number
        }
    }

    suspend fun saveUserData(name: String, profileUri: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME] = name
            prefs[PROFILE_IMAGE_URI] = profileUri
        }
    }

    suspend fun saveMood(mood: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_MOOD] = mood
        }
    }
    
    suspend fun saveHealthData(heart: String, water: String, steps: String, sleep: String) {
        context.dataStore.edit { prefs ->
            prefs[HEART_RATE] = heart
            prefs[WATER_INTAKE] = water
            prefs[STEPS_COUNT] = steps
            prefs[SLEEP_HOURS] = sleep
        }
    }

    val medicineListFlow: Flow<String> = context.dataStore.data
        .map { prefs ->
            prefs[MEDICINE_LIST] ?: ""
        }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data
        .map { prefs ->
            prefs[DARK_MODE] ?: false
        }

    val sosNameFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[SOS_CONTACT_NAME] ?: "" }

    val sosNumberFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[SOS_CONTACT_NUMBER] ?: "" }

    val userNameFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[USER_NAME] ?: "Lina" }

    val profileImageUriFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[PROFILE_IMAGE_URI] ?: "" }

    val userMoodFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[USER_MOOD] ?: "😊" }
        
    val heartRateFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[HEART_RATE] ?: "72 bpm" }
        
    val waterIntakeFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[WATER_INTAKE] ?: "2.1 L" }
        
    val stepsCountFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[STEPS_COUNT] ?: "6,400" }
        
    val sleepHoursFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[SLEEP_HOURS] ?: "7h 15m" }
}