package com.example.auraflow.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.auraflow.R
import com.example.auraflow.adapters.HabitAdapter
import com.example.auraflow.data.Habit
import com.example.auraflow.data.SharedPreferencesManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText

class HabitTrackerFragment : Fragment() {

    private lateinit var habitAdapter: HabitAdapter
    private lateinit var progressText: TextView
    private lateinit var progressCircle: ProgressBar
    private lateinit var completedCountText: TextView
    private lateinit var totalCountText: TextView
    private lateinit var activeStatsText: TextView
    private lateinit var completedTodayStatsText: TextView
    private val habits = mutableListOf<Habit>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habit_tracker, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ensure SharedPreferencesManager is initialized
        SharedPreferencesManager.init(requireContext())

        setupViews(view)
        setupRecyclerView(view)
        setupFab(view)
        
        // Removed content loading animation
    }

    override fun onResume() {
        super.onResume()
        loadHabits()
        resetDailyProgressIfNeeded()
    }

    private fun setupViews(view: View) {
        // Progress components
        progressText = view.findViewById(R.id.tv_progress_percentage)
        progressCircle = view.findViewById(R.id.progress_circle)
        completedCountText = view.findViewById(R.id.tv_completed_count)
        totalCountText = view.findViewById(R.id.tv_total_count)
        
        // Stats components in header
        activeStatsText = view.findViewById<TextView>(R.id.tv_active_stats)
        completedTodayStatsText = view.findViewById<TextView>(R.id.tv_completed_today_stats)
    }

    private fun setupRecyclerView(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view_habits)
        habitAdapter = HabitAdapter(
            habits,
            onHabitToggled = { position ->
                saveHabits()
                updateProgress()
                updateStats()
            },
            onHabitEdit = { position ->
                showEditHabitDialog(position)
            },
            onHabitDelete = { position ->
                showDeleteConfirmationDialog(position)
            },
            onProgressUpdate = { position, newCount ->
                saveHabits()
                updateProgress()
                updateStats()
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = habitAdapter
    }

    private fun setupFab(view: View) {
        val fab = view.findViewById<FloatingActionButton>(R.id.fab_add_habit)
        

        
        fab.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun loadHabits() {
        try {
            val loadedHabits = SharedPreferencesManager.getHabits()
            habits.clear()
            habits.addAll(loadedHabits)
            habitAdapter.updateHabits(loadedHabits)
            updateProgress()
            updateStats()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveHabits() {
        try {
            SharedPreferencesManager.saveHabits(habits)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateProgress() {
        if (habits.isEmpty()) {
            // No habits case
            progressText.text = "0%"
            progressCircle.progress = 0
            completedCountText.text = "0"
            totalCountText.text = "0"
            return
        }

        val completedCount = habits.count { it.isCompleted }
        val totalCount = habits.size
        val percentage = if (totalCount > 0) (completedCount * 100) / totalCount else 0
        
        // Update progress text and circle
        progressText.text = "$percentage%"
        progressCircle.progress = percentage
        
        // Update progress card stats
        completedCountText.text = completedCount.toString()
        totalCountText.text = totalCount.toString()
    }

    private fun updateStats() {
        val activeCount = habits.count { !it.isCompleted }
        val completedTodayCount = habits.count { it.isCompleted }
        
        // Update header stats
        activeStatsText.text = "$activeCount Active"
        completedTodayStatsText.text = "$completedTodayCount Completed Today"
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.et_habit_name)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.et_habit_description)
        val targetCountInput = dialogView.findViewById<TextInputEditText>(R.id.et_target_count)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.spinner_category)
        
        // Setup category spinner
        val categories = arrayOf("General", "Health", "Fitness", "Water", "Meditation", "Reading", "Exercise")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        val saveButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_create)
        val cancelButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_cancel)

        saveButton.setOnClickListener {
            val habitName = nameInput.text.toString().trim()
            val habitDescription = descriptionInput.text.toString().trim()
            val targetCountStr = targetCountInput.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()

            if (habitName.isNotEmpty()) {
                val targetCount = if (targetCountStr.isNotEmpty()) {
                    targetCountStr.toIntOrNull() ?: 1
                } else 1

                val newHabit = Habit(
                    id = System.currentTimeMillis(),
                    name = habitName,
                    description = habitDescription,
                    category = category,
                    targetCount = targetCount.coerceIn(1, 50), // Limit to reasonable range
                    currentCount = 0,
                    isCompleted = false
                )
                
                // Only add to adapter, which will handle adding to the list
                habitAdapter.addHabit(newHabit)
                saveHabits()
                updateProgress()
                updateStats()
                dialog.dismiss()
            } else {
                nameInput.error = "Habit name is required"
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEditHabitDialog(position: Int) {
        val habit = habits[position]
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_habit, null)
        
        val nameInput = dialogView.findViewById<TextInputEditText>(R.id.et_habit_name)
        val descriptionInput = dialogView.findViewById<TextInputEditText>(R.id.et_habit_description)
        val targetCountInput = dialogView.findViewById<TextInputEditText>(R.id.et_target_count)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.spinner_category)
        
        // Pre-fill with existing data
        nameInput.setText(habit.name)
        descriptionInput.setText(habit.description)
        targetCountInput.setText(habit.targetCount.toString())
        
        // Setup category spinner
        val categories = arrayOf("General", "Health", "Fitness", "Water", "Meditation", "Reading", "Exercise")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter
        
        // Set current category
        val categoryIndex = categories.indexOf(habit.category)
        if (categoryIndex >= 0) {
            categorySpinner.setSelection(categoryIndex)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        val saveButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_create)
        val cancelButton = dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btn_cancel)
        
        // Change button text for editing
        saveButton.text = "Update Habit"

        saveButton.setOnClickListener {
            val habitName = nameInput.text.toString().trim()
            val habitDescription = descriptionInput.text.toString().trim()
            val targetCountStr = targetCountInput.text.toString().trim()
            val category = categorySpinner.selectedItem.toString()

            if (habitName.isNotEmpty()) {
                val targetCount = if (targetCountStr.isNotEmpty()) {
                    targetCountStr.toIntOrNull() ?: habit.targetCount
                } else habit.targetCount

                // Update habit properties
                habit.name = habitName
                habit.description = habitDescription
                habit.category = category
                habit.targetCount = targetCount.coerceIn(1, 50)
                
                // Adjust current count if target changed
                if (habit.currentCount > habit.targetCount) {
                    habit.currentCount = habit.targetCount
                    habit.isCompleted = true
                } else {
                    habit.isCompleted = habit.currentCount >= habit.targetCount
                }
                
                habitAdapter.updateHabit(position, habit)
                saveHabits()
                updateProgress()
                updateStats()
                dialog.dismiss()
            } else {
                nameInput.error = "Habit name is required"
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showDeleteConfirmationDialog(position: Int) {
        val habit = habits[position]
        
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete \"${habit.name}\"?\n\nThis will permanently remove all progress data.")
            .setPositiveButton("Delete") { _, _ ->
                habitAdapter.removeHabit(position)
                saveHabits()
                updateProgress()
                updateStats()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetDailyProgressIfNeeded() {
        // Check if it's a new day and reset progress
        val today = habits.firstOrNull()?.getTodayKey() ?: return
        var needsReset = false
        
        habits.forEach { habit ->
            if (habit.lastCompletedDate != today && habit.isCompleted) {
                habit.resetDailyProgress()
                needsReset = true
            }
        }
        
        if (needsReset) {
            habitAdapter.updateHabits(habits)
            saveHabits()
            updateProgress()
            updateStats()
        }
    }

    /**
     * Get completion statistics for analytics
     */
    fun getCompletionStats(): Map<String, Int> {
        return mapOf(
            "total_habits" to habits.size,
            "completed_today" to habits.count { it.isCompleted },
            "active_habits" to habits.count { !it.isCompleted },
            "completion_percentage" to if (habits.isNotEmpty()) (habits.count { it.isCompleted } * 100) / habits.size else 0,
            "total_streak_days" to habits.sumOf { it.streak },
            "best_streak" to (habits.maxByOrNull { it.bestStreak }?.bestStreak ?: 0)
        )
    }

    /**
     * Get habits by category
     */
    fun getHabitsByCategory(): Map<String, List<Habit>> {
        return habits.groupBy { it.category }
    }

    /**
     * Get completion rate for last N days
     */
    fun getCompletionRateLastDays(days: Int): Float {
        if (habits.isEmpty()) return 0f
        return habits.map { it.getCompletionRate(days) }.average().toFloat()
    }
}