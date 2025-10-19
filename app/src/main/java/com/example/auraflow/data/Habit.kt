package com.example.auraflow.data

import java.text.SimpleDateFormat
import java.util.*


data class Habit(
    val id: Long,                   
    var name: String,                
    var description: String = "",  
    var category: String = "General", 
    var targetCount: Int = 1,       
    var currentCount: Int = 0,      
    var isCompleted: Boolean = false, 
    var streak: Int = 0,             
    var bestStreak: Int = 0,        
    var completionHistory: MutableMap<String, Boolean> = mutableMapOf(), 
    var progressHistory: MutableMap<String, Int> = mutableMapOf(),       
    var createdDate: Long = System.currentTimeMillis(), 
    var lastCompletedDate: String = ""                  
) {
    
    // Get today's date 
    fun getTodayKey(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayDate = Date()
        return dateFormat.format(todayDate)
    }
    
    // Mark this habit as completed 
    fun markCompleted() {
        val todayKey = getTodayKey()
        
        // completion status
        isCompleted = true
        currentCount = targetCount
        
        // Save to history
        completionHistory[todayKey] = true
        progressHistory[todayKey] = currentCount
        lastCompletedDate = todayKey
        
        // Update the streak counter
        updateStreak()
    }
    
    // Mark this habit as not completed 
    fun markIncomplete() {
        val todayKey = getTodayKey()
        
        // Set completion status
        isCompleted = false
        currentCount = 0
        
        // Save to history
        completionHistory[todayKey] = false
        progressHistory[todayKey] = currentCount
        
        // Update the streak counter
        updateStreak()
    }
    
    // Update the progress count for today 
    fun updateProgress(count: Int) {
        val todayKey = getTodayKey()
        
        // Make sure count is between 0 and target
        currentCount = count.coerceIn(0, targetCount)
        
        // Check if we've reached the target
        isCompleted = currentCount >= targetCount
        
        // Save to history
        progressHistory[todayKey] = currentCount
        completionHistory[todayKey] = isCompleted
        
        // If completed, update the last completed date
        if (isCompleted) {
            lastCompletedDate = todayKey
        }
        
        // Update the streak counter
        updateStreak()
    }
    
    // Calculate what percentage of today's target is completed
    fun getCompletionPercentage(): Int {
        return if (targetCount > 0) {
            val percentage = (currentCount.toFloat() / targetCount) * 100
            percentage.toInt()
        } else {
            100 // If no target, consider it 100% complete
        }
    }
    
    // Check if this habit was completed on a specific date
    fun wasCompletedOn(date: String): Boolean {
        return completionHistory[date] ?: false
    }
    
    // Get the progress count for a specific date
    fun getProgressOn(date: String): Int {
        return progressHistory[date] ?: 0
    }
    
    // Calculate the current streak by counting consecutive completed days
    private fun updateStreak() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        var currentStreakCount = 0
        
        // Count consecutive days from today backwards
        for (dayIndex in 0 until 365) { // Check up to a year back
            val dateKey = dateFormat.format(calendar.time)
            
            // Check if this date was completed
            val wasCompleted = completionHistory[dateKey] ?: false
            if (wasCompleted) {
                currentStreakCount++
            } else {
                break // Stop counting when we find a day that wasn't completed
            }
            
            // Move to the previous day
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        // Update the streak
        streak = currentStreakCount
        
        // Update best streak if current is better
        if (streak > bestStreak) {
            bestStreak = streak
        }
    }
    
    // Reset the daily progress (used when a new day starts)
    fun resetDailyProgress() {
        currentCount = 0
        isCompleted = false
    }
    
    // Calculate what percentage of days were completed in the last N days
    fun getCompletionRate(days: Int): Float {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        var completedDaysCount = 0
        
        // Check each of the last N days
        for (dayIndex in 0 until days) {
            val dateKey = dateFormat.format(calendar.time)
            
            // Check if this day was completed
            val wasCompleted = completionHistory[dateKey] ?: false
            if (wasCompleted) {
                completedDaysCount++
            }
            
            // Move to the previous day
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        
        // Calculate the completion rate as a percentage
        return if (days > 0) {
            completedDaysCount.toFloat() / days
        } else {
            0f
        }
    }
}