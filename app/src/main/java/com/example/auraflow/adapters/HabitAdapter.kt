package com.example.auraflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.auraflow.R
import com.example.auraflow.data.Habit
import com.google.android.material.button.MaterialButton

// This adapter displays habits in a RecyclerView list
// It handles showing habit information and responding to user interactions
class HabitAdapter(
    private val habitsList: MutableList<Habit>,
    private val onHabitToggled: (Int) -> Unit,        // Called when checkbox is clicked
    private val onHabitEdit: (Int) -> Unit,           // Called when edit button is clicked
    private val onHabitDelete: (Int) -> Unit,         // Called when delete button is clicked
    private val onProgressUpdate: (Int, Int) -> Unit  // Called when progress is updated
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    // This class holds references to all the views in one habit item
    class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitNameText: TextView = itemView.findViewById(R.id.tv_habit_name)
        val habitDescriptionText: TextView = itemView.findViewById(R.id.tv_habit_description)
        val habitCompleteButton: MaterialButton = itemView.findViewById(R.id.btn_complete_habit)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progress_bar)
        val streakText: TextView = itemView.findViewById(R.id.tv_streak)
        val editButton: MaterialButton = itemView.findViewById(R.id.btn_edit_habit)
        val deleteButton: MaterialButton = itemView.findViewById(R.id.btn_delete_habit)
        val progressText: TextView = itemView.findViewById(R.id.tv_progress_text)
        val categoryIcon: ImageView = itemView.findViewById(R.id.iv_habit_icon)
    }

    // Create a new view holder for displaying one habit
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        // Create the view from the layout file
        val inflater = LayoutInflater.from(parent.context)
        val itemView = inflater.inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(itemView)
    }

    // Fill in the data for one habit at the given position
    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        val currentHabit = habitsList[position]
        
        // Set the habit name
        holder.habitNameText.text = currentHabit.name
        
        // Set the habit description (or default text if empty)
        if (currentHabit.description.isNotEmpty()) {
            holder.habitDescriptionText.text = currentHabit.description
        } else {
            holder.habitDescriptionText.text = "Daily wellness habit"
        }
        
        // Set the completion button state
        updateCompleteButtonState(holder.habitCompleteButton, currentHabit.isCompleted)
        
        // Set the progress bar and text
        val completionPercentage = currentHabit.getCompletionPercentage()
        holder.progressBar.progress = completionPercentage
        holder.progressText.text = "${currentHabit.currentCount}/${currentHabit.targetCount}"
        
        // Set the streak display
        setupStreakDisplay(holder, currentHabit)
        
        // Set the category icon
        setupCategoryIcon(holder.categoryIcon, currentHabit.category)
        
        // Set up the complete button click listener
        setupCompleteButtonListener(holder, currentHabit, position)
        
        // Set up the edit button click listener
        holder.editButton.setOnClickListener {
            onHabitEdit(position)
        }
        
        // Set up the delete button click listener
        holder.deleteButton.setOnClickListener {
            onHabitDelete(position)
        }
        
        // Set up the item click listener for progress updates
        setupItemClickListener(holder, currentHabit, position)
    }
    
    // Set up the complete button listener to handle completion toggling
    private fun setupCompleteButtonListener(holder: HabitViewHolder, habit: Habit, position: Int) {
        holder.habitCompleteButton.setOnClickListener {
            // Toggle the habit's completion status
            if (habit.isCompleted) {
                habit.markIncomplete()
            } else {
                habit.markCompleted()
            }
            
            // Notify that the habit was toggled
            onHabitToggled(position)
            
            // Update the UI immediately
            updateHabitDisplay(holder, habit)
        }
    }
    
    // Set up the item click listener for manual progress updates
    private fun setupItemClickListener(holder: HabitViewHolder, habit: Habit, position: Int) {
        holder.itemView.setOnClickListener {
            // Only allow progress updates if not completed and target > 1
            val canUpdateProgress = !habit.isCompleted && habit.targetCount > 1
            if (canUpdateProgress) {
                // Increase progress by 1, but don't exceed target
                val newCount = (habit.currentCount + 1).coerceAtMost(habit.targetCount)
                habit.updateProgress(newCount)
                onProgressUpdate(position, newCount)
                
                // Update the UI
                updateHabitDisplay(holder, habit)
            }
        }
    }
    
    // Update all the UI elements for a habit
    private fun updateHabitDisplay(holder: HabitViewHolder, habit: Habit) {
        holder.progressBar.progress = habit.getCompletionPercentage()
        holder.progressText.text = "${habit.currentCount}/${habit.targetCount}"
        updateCompleteButtonState(holder.habitCompleteButton, habit.isCompleted)
        setupStreakDisplay(holder, habit)
    }
    
    // Update the complete button state based on habit completion
    private fun updateCompleteButtonState(button: MaterialButton, isCompleted: Boolean) {
        val context = button.context
        if (isCompleted) {
            button.setBackgroundColor(context.getColor(R.color.success))
            button.setIconTintResource(R.color.white)
        } else {
            button.setBackgroundColor(context.getColor(R.color.success_light))
            button.setIconTintResource(R.color.success)
        }
    }

    // Set the appropriate icon based on the habit category
    private fun setupCategoryIcon(iconView: ImageView, category: String) {
        val categoryLower = category.lowercase()
        val iconResource = when (categoryLower) {
            "health", "fitness" -> R.drawable.ic_fitness
            "water", "hydration" -> R.drawable.ic_water_drop
            "meditation", "mindfulness" -> R.drawable.ic_meditation
            "reading", "learning" -> R.drawable.ic_book
            "exercise", "workout" -> R.drawable.ic_fitness
            else -> R.drawable.ic_habits
        }
        iconView.setImageResource(iconResource)
    }

    // Set up the streak display text and color
    private fun setupStreakDisplay(holder: HabitViewHolder, habit: Habit) {
        // Set the streak text
        val streakText = when {
            habit.streak == 0 -> "Start today!"
            habit.streak == 1 -> "1 day streak!"
            else -> "${habit.streak} days streak!"
        }
        holder.streakText.text = streakText
        
        // Set the color based on streak length
        val context = holder.itemView.context
        val streakColor = when {
            habit.streak >= 7 -> context.getColor(android.R.color.holo_green_dark)   // Green for 7+ days
            habit.streak >= 3 -> context.getColor(android.R.color.holo_orange_dark)  // Orange for 3-6 days
            habit.streak >= 1 -> context.getColor(android.R.color.holo_blue_dark)    // Blue for 1-2 days
            else -> context.getColor(android.R.color.darker_gray)                    // Gray for no streak
        }
        holder.streakText.setTextColor(streakColor)
    }

    // Return how many habits we have
    override fun getItemCount(): Int {
        return habitsList.size
    }

    // Add a new habit to the end of the list
    fun addHabit(newHabit: Habit) {
        habitsList.add(newHabit)
        val newPosition = habitsList.size - 1
        notifyItemInserted(newPosition) // Tell RecyclerView about the new item
    }

    // Update an existing habit at the given position
    fun updateHabit(position: Int, updatedHabit: Habit) {
        // Check if position is valid
        if (position >= 0 && position < habitsList.size) {
            habitsList[position] = updatedHabit
            notifyItemChanged(position) // Tell RecyclerView this item changed
        }
    }

    // Remove a habit from the list
    fun removeHabit(position: Int) {
        // Check if position is valid
        if (position >= 0 && position < habitsList.size) {
            habitsList.removeAt(position)
            notifyItemRemoved(position) // Tell RecyclerView item was removed
            notifyItemRangeChanged(position, habitsList.size) // Update positions of remaining items
        }
    }

    // Replace all habits with a new list
    fun updateHabits(newHabitsList: List<Habit>) {
        habitsList.clear()
        habitsList.addAll(newHabitsList)
        notifyDataSetChanged() // Tell RecyclerView all data has changed
    }

    // Get a habit at a specific position (returns null if position is invalid)
    fun getHabit(position: Int): Habit? {
        return if (position >= 0 && position < habitsList.size) {
            habitsList[position]
        } else {
            null
        }
    }
}