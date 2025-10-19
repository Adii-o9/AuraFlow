package com.example.auraflow.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


object SharedPreferencesManager {
    

    private const val PREF_NAME = "auraflow_prefs"
    private const val KEY_HABITS = "habits"
    private const val KEY_MOODS = "moods"
    private const val KEY_REMINDER_STATUS = "reminder_status"
    private const val KEY_REMINDER_INTERVAL = "reminder_interval"
    private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
    private const val KEY_USER_NAME = "user_name"
    
    // saving and loading data
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()
    private var isInitialized = false
    
    // initialize storage
    fun init(context: Context) {
        if (!isInitialized) {
            sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            isInitialized = true
        }
    }
    
    // Save the list of habits to storage
    fun saveHabits(habits: List<Habit>) {
        val habitsAsText = gson.toJson(habits)
        sharedPreferences.edit().putString(KEY_HABITS, habitsAsText).apply()
    }
    
    // Load the list of habits from storage
    fun getHabits(): List<Habit> {
        val habitsAsText = sharedPreferences.getString(KEY_HABITS, null)
        return if (habitsAsText != null) {
            val listType = object : TypeToken<List<Habit>>() {}.type
            gson.fromJson(habitsAsText, listType)
        } else {
            emptyList()
        }
    }
    
    // Save the list of mood entries to storage
    fun saveMoods(moods: List<MoodEntry>) {
        val moodsAsText = gson.toJson(moods)
        sharedPreferences.edit().putString(KEY_MOODS, moodsAsText).apply()
    }
    
    // Load the list of mood entries from storage
    fun getMoods(): List<MoodEntry> {
        val moodsAsText = sharedPreferences.getString(KEY_MOODS, null)
        return if (moodsAsText != null && moodsAsText.isNotEmpty()) {
            try {
                val listType = object : TypeToken<List<MoodEntry>>() {}.type
                gson.fromJson<List<MoodEntry>>(moodsAsText, listType)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Save whether reminders are turned on or off
    fun saveReminderStatus(isEnabled: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_REMINDER_STATUS, isEnabled).apply()
    }
    
    // Check if reminders are turned on
    fun getReminderStatus(): Boolean {
        return sharedPreferences.getBoolean(KEY_REMINDER_STATUS, false)
    }
    
    // Save how often reminders should appear
    fun saveReminderInterval(intervalMinutes: Int) {
        sharedPreferences.edit().putInt(KEY_REMINDER_INTERVAL, intervalMinutes).apply()
    }
    
    // Get how often reminders should appear (in minutes)
    fun getReminderInterval(): Int {
        val defaultInterval = 120
        return sharedPreferences.getInt(KEY_REMINDER_INTERVAL, defaultInterval)
    }
    
    // Save the onboarding tutorial
    fun setOnboardingComplete(isComplete: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_ONBOARDING_COMPLETE, isComplete).apply()
    }
    
    // Check if the user has completed the onboarding tutorial
    fun isOnboardingComplete(): Boolean {
        return sharedPreferences.getBoolean(KEY_ONBOARDING_COMPLETE, false)
    }
    
    // Save and get user's profile name
    fun saveUserName(name: String) {
        sharedPreferences.edit().putString(KEY_USER_NAME, name).apply()
    }
    
    fun getUserName(): String {
        return sharedPreferences.getString(KEY_USER_NAME, "") ?: ""
    }
    

    fun testSharedPreferences(): Boolean {
        return try {
            if (!isInitialized) return false
            val testKey = "test_key"
            val testValue = "test_value_${System.currentTimeMillis()}"
            sharedPreferences.edit().putString(testKey, testValue).apply()
            val readValue = sharedPreferences.getString(testKey, null)
            val readSuccess = readValue == testValue
            sharedPreferences.edit().remove(testKey).apply()
            readSuccess
        } catch (_: Exception) {
            false
        }
    }
}
