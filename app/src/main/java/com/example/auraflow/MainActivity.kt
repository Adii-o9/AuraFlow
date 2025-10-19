package com.example.auraflow

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.auraflow.data.SharedPreferencesManager
import com.example.auraflow.databinding.ActivityMainBinding
import com.example.auraflow.fragments.HabitTrackerFragment
import com.example.auraflow.fragments.MoodJournalFragment
import com.example.auraflow.fragments.SettingsFragment

// This is the main entry point activity
// It immediately redirects to the onboarding activity
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize the data storage system
        initializeDataStorage()
        
        // Always show the onboarding screen first
        navigateToOnboarding()
    }
    
    // Set up the data storage system
    private fun initializeDataStorage() {
        SharedPreferencesManager.init(this)
    }
    
    // Navigate to the onboarding activity with slide animation
    private fun navigateToOnboarding() {
        val onboardingIntent = Intent(this, OnboardingActivity::class.java)
        startActivity(onboardingIntent)
        
        // Add slide transition animation
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
        
        // Close this activity
        finish()
    }
}
