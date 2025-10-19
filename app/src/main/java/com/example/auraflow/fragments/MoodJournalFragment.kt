package com.example.auraflow.fragments

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.auraflow.R
import com.example.auraflow.adapters.MoodAdapter
import com.example.auraflow.data.MoodEntry
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class MoodJournalFragment : Fragment() {

    // Mood data
    private val moods = mutableListOf<MoodEntry>()
    private lateinit var moodAdapter: MoodAdapter

    // UI Components
    private lateinit var moodButtons: List<TextView>
    private lateinit var moodChecks: List<ImageView>
    private lateinit var noteInput: TextInputEditText
    private lateinit var saveButton: MaterialButton

    // Mood selection
    private var selectedMoodIndex = -1

    // Mood data
    private val moodEmojis = listOf("😄", "😊", "😐", "😢", "😠")
    private val moodLabels = listOf("Very Happy", "Happy", "Neutral", "Sad", "Angry")

    // Data persistence
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()
    private val MOODS_KEY = "mood_entries"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_mood_journal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences("mood_journal", android.content.Context.MODE_PRIVATE)
        
        setupMoodSelector(view)
        setupPastMoodsList(view)
        setupSaveButton(view)
        
        // Load saved moods
        loadMoods()
        
        // Removed content loading animation
    }

    private fun setupMoodSelector(view: View) {
        // Get mood buttons
        moodButtons = listOf(
            view.findViewById(R.id.btn_mood_very_happy),
            view.findViewById(R.id.btn_mood_happy),
            view.findViewById(R.id.btn_mood_neutral),
            view.findViewById(R.id.btn_mood_sad),
            view.findViewById(R.id.btn_mood_angry)
        )

        // Get mood check indicators
        moodChecks = listOf(
            view.findViewById(R.id.iv_check_very_happy),
            view.findViewById(R.id.iv_check_happy),
            view.findViewById(R.id.iv_check_neutral),
            view.findViewById(R.id.iv_check_sad),
            view.findViewById(R.id.iv_check_angry)
        )

        // Set up click listeners for mood buttons
        moodButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                selectMood(index)
            }
        }
    }

    private fun setupPastMoodsList(view: View) {
        val recycler = view.findViewById<RecyclerView>(R.id.recycler_view_past_moods)
        
        moodAdapter = MoodAdapter(moods) { moodEntry ->
            shareMoodEntry(moodEntry)
        }
        
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = moodAdapter
    }

    private fun setupSaveButton(view: View) {
        saveButton = view.findViewById(R.id.btn_save_mood)
        noteInput = view.findViewById(R.id.et_mood_note)

        saveButton.setOnClickListener {
            saveMoodEntry()
        }
    }

    private fun selectMood(index: Int) {
        selectedMoodIndex = index
        
        // Hide all check marks
        moodChecks.forEach { it.visibility = View.GONE }
        
        // Show check mark for selected mood
        moodChecks[index].visibility = View.VISIBLE
        
        // Add visual feedback (elevation + background highlight)
        moodButtons.forEachIndexed { i, button ->
            val parent = button.parent as androidx.cardview.widget.CardView
            if (i == index) {
                parent.cardElevation = 8f
                val selectedBg = requireContext().getColor(com.example.auraflow.R.color.primary_blue)
                parent.setCardBackgroundColor(selectedBg)
            } else {
                parent.cardElevation = 4f
                val defaultBg = requireContext().getColor(com.example.auraflow.R.color.surface_dark)
                parent.setCardBackgroundColor(defaultBg)
            }
        }
    }

    private fun saveMoodEntry() {
        if (selectedMoodIndex == -1) {
            Toast.makeText(requireContext(), "Please select a mood first", Toast.LENGTH_SHORT).show()
            return
        }
        
        val note = noteInput.text.toString().trim()
        val moodEntry = MoodEntry(
            id = System.currentTimeMillis(),
            emoji = moodEmojis[selectedMoodIndex],
            timestamp = System.currentTimeMillis(),
            note = note
        )

        // Add to moods list
        moods.add(0, moodEntry)
        
        // Save to SharedPreferences
        saveMoods()
        
        // Update adapter with complete list to avoid duplicates
        moodAdapter.notifyDataSetChanged()
        
        // Show success message
        Toast.makeText(requireContext(), "Mood entry saved!", Toast.LENGTH_SHORT).show()
        
        // Reset form
        resetMoodForm()
    }

    private fun resetMoodForm() {
        selectedMoodIndex = -1
        moodChecks.forEach { it.visibility = View.GONE }
        noteInput.text?.clear()
        
        // Reset button elevations
        moodButtons.forEach { button ->
            val parent = button.parent as androidx.cardview.widget.CardView
            parent.cardElevation = 4f
            val defaultBg = requireContext().getColor(com.example.auraflow.R.color.surface_dark)
            parent.setCardBackgroundColor(defaultBg)
        }
    }

    private fun shareMoodEntry(moodEntry: MoodEntry) {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(moodEntry.timestamp))
        
        val moodLabel = getMoodLabel(moodEntry.emoji)
        
        val shareText = buildString {
            append("My mood on $formattedDate: ${moodEntry.emoji} $moodLabel")
            if (moodEntry.note.isNotEmpty()) {
                append("\n\n\"${moodEntry.note}\"")
            }
            append("\n\n- Shared from AuraFlow")
        }
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        
        startActivity(Intent.createChooser(shareIntent, "Share mood entry"))
    }

    private fun getMoodLabel(emoji: String): String {
        val index = moodEmojis.indexOf(emoji)
        return if (index >= 0) moodLabels[index] else "Unknown"
    }
    
    // Removed content loading animation function

    private fun loadMoods() {
        try {
            val moodsJson = sharedPreferences.getString(MOODS_KEY, null)
            if (moodsJson != null) {
                val listType = object : TypeToken<List<MoodEntry>>() {}.type
                val loadedMoods = gson.fromJson<List<MoodEntry>>(moodsJson, listType)
                moods.clear()
                moods.addAll(loadedMoods.sortedByDescending { it.timestamp })
                moodAdapter.notifyDataSetChanged()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun saveMoods() {
        try {
            val moodsJson = gson.toJson(moods)
            sharedPreferences.edit()
                .putString(MOODS_KEY, moodsJson)
                .apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        loadMoods()
    }

    override fun onPause() {
        super.onPause()
        saveMoods()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) {
            loadMoods()
        }
    }
}