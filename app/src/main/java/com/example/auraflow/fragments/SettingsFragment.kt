package com.example.auraflow.fragments

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial
import androidx.fragment.app.Fragment
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.auraflow.R
import com.example.auraflow.data.SharedPreferencesManager
import com.example.auraflow.workers.HydrationWorker
import com.google.android.material.button.MaterialButton
import java.util.concurrent.TimeUnit

class SettingsFragment : Fragment() {

    private lateinit var reminderSwitch: SwitchMaterial
    private lateinit var shareButton: MaterialButton
    private lateinit var intervalTextView: TextView
    private lateinit var userNameEditText: com.google.android.material.textfield.TextInputEditText
    
    // Available reminder intervals in minutes
    private val intervalOptions = arrayOf("30 min", "60 min", "90 min", "2 hours", "3 hours", "4 hours")
    private val intervalValues = arrayOf(30, 60, 90, 120, 180, 240) // in minutes
    
    // Permission launcher for notifications
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, schedule the reminder
            scheduleHydrationReminder()
        } else {
            // Permission denied, turn off the switch and show message
            reminderSwitch.isChecked = false
            SharedPreferencesManager.saveReminderStatus(false)
            Toast.makeText(requireContext(), "Notification permission is required for hydration reminders", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        SharedPreferencesManager.init(requireContext()) // Ensure manager is initialized
        setupViews(view)
        loadSettings()
        setupListeners()
        
        // Removed content loading animation
    }

    private fun setupViews(view: View) {
        reminderSwitch = view.findViewById(R.id.switch_reminder_enabled)
        shareButton = view.findViewById<MaterialButton>(R.id.btn_share_mood)
        intervalTextView = view.findViewById(R.id.tv_reminder_interval)
        userNameEditText = view.findViewById(R.id.et_user_name)
    }

    private fun loadSettings() {
        // Load current settings from SharedPreferences
        reminderSwitch.isChecked = SharedPreferencesManager.getReminderStatus()
        
        // Load and display current interval
        val currentInterval = SharedPreferencesManager.getReminderInterval()
        updateIntervalDisplay(currentInterval)
        
        // Load and display saved user name
        val savedName = SharedPreferencesManager.getUserName()
        userNameEditText.setText(savedName)
    }

    private fun setupListeners() {
        reminderSwitch.setOnCheckedChangeListener { _, isChecked ->
            SharedPreferencesManager.saveReminderStatus(isChecked)
            if (isChecked) {
                checkNotificationPermissionAndSchedule()
            } else {
                cancelHydrationReminder()
            }
        }

        intervalTextView.setOnClickListener {
            showIntervalSelectionDialog()
        }

        shareButton.setOnClickListener {
            shareMoodSummary()
        }
        
        // Persist user name on change
        userNameEditText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                SharedPreferencesManager.saveUserName(s?.toString()?.trim() ?: "")
            }
        })
    }
    
    // Removed content loading animation function

    private fun scheduleHydrationReminder() {
        // Cancel existing work first
        WorkManager.getInstance(requireContext()).cancelAllWorkByTag("hydration-worker")

        val intervalMinutes = SharedPreferencesManager.getReminderInterval()
        val workRequest = PeriodicWorkRequestBuilder<HydrationWorker>(
            intervalMinutes.toLong(), TimeUnit.MINUTES
        ).addTag("hydration-worker").build()

        WorkManager.getInstance(requireContext()).enqueue(workRequest)
    }

    private fun cancelHydrationReminder() {
        WorkManager.getInstance(requireContext()).cancelAllWorkByTag("hydration-worker")
    }

    private fun shareMoodSummary() {
        val moods = SharedPreferencesManager.getMoods()
        val summaryText = if (moods.isNotEmpty()) {
            val latestMood = moods.maxByOrNull { it.timestamp }
            "Feeling ${latestMood?.emoji} today. - Sent from AuraFlow"
        } else {
            "Track your mood with AuraFlow! - Sent from AuraFlow"
        }

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }

        startActivity(Intent.createChooser(shareIntent, "Share Mood Summary"))
    }
    
    private fun showIntervalSelectionDialog() {
        val currentInterval = SharedPreferencesManager.getReminderInterval()
        val currentIndex = intervalValues.indexOf(currentInterval).takeIf { it >= 0 } ?: 1 // Default to 60 min
        
        AlertDialog.Builder(requireContext())
            .setTitle("Reminder Interval")
            .setSingleChoiceItems(intervalOptions, currentIndex) { dialog, which ->
                val selectedInterval = intervalValues[which]
                SharedPreferencesManager.saveReminderInterval(selectedInterval)
                updateIntervalDisplay(selectedInterval)
                
                // If reminders are enabled, reschedule with new interval
                if (reminderSwitch.isChecked) {
                    scheduleHydrationReminder()
                }
                
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun updateIntervalDisplay(intervalMinutes: Int) {
        val displayText = when (intervalMinutes) {
            30 -> "30 min"
            60 -> "60 min"
            90 -> "90 min"
            120 -> "2 hours"
            180 -> "3 hours"
            240 -> "4 hours"
            else -> "$intervalMinutes min"
        }
        intervalTextView.text = displayText
    }
    
    private fun checkNotificationPermissionAndSchedule() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ requires runtime permission for notifications
            when {
                ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
                    // Permission already granted
                    scheduleHydrationReminder()
                }
                shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) -> {
                    // Show explanation dialog
                    AlertDialog.Builder(requireContext())
                        .setTitle("Notification Permission Required")
                        .setMessage("AuraFlow needs notification permission to send you hydration reminders. This helps you stay healthy by reminding you to drink water regularly.")
                        .setPositiveButton("Grant Permission") { _, _ ->
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        .setNegativeButton("Cancel") { _, _ ->
                            reminderSwitch.isChecked = false
                            SharedPreferencesManager.saveReminderStatus(false)
                        }
                        .show()
                }
                else -> {
                    // Request permission directly
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            // Android 12 and below - no runtime permission needed
            scheduleHydrationReminder()
        }
    }
}