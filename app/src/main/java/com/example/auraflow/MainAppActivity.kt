package com.example.auraflow

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.auraflow.data.SharedPreferencesManager
import com.example.auraflow.databinding.ActivityMainBinding


class MainAppActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        

        initializeDataStorage()

        setupUserInterface()

        setupBottomNavigation()
    }
    
    // Initialize the data storage system
    private fun initializeDataStorage() {
        SharedPreferencesManager.init(this)
        

        val testResult = SharedPreferencesManager.testSharedPreferences()
        android.util.Log.d("MainAppActivity", "SharedPreferences test result: $testResult")
    }
    
    // Set up the user interface using view binding
    private fun setupUserInterface() {
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
    
    // Set up the bottom navigation bar
    private fun setupBottomNavigation() {
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        

        binding.bottomNavigation.setupWithNavController(navController)
    }
}
