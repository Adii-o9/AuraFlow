package com.example.auraflow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.auraflow.R
import com.example.auraflow.data.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

class MoodAdapter(
    private val moodsList: MutableList<MoodEntry>,
    private val onShareButtonClicked: (MoodEntry) -> Unit
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val moodEmojiText: TextView = itemView.findViewById(R.id.tv_mood_emoji)
        val moodNoteText: TextView = itemView.findViewById(R.id.tv_mood_notes)
        val moodDateText: TextView = itemView.findViewById(R.id.tv_mood_date)
        val moodTimeText: TextView = itemView.findViewById(R.id.tv_mood_time)
        val moodCategoryText: TextView = itemView.findViewById(R.id.tv_mood_category)
        val moodScoreText: TextView = itemView.findViewById(R.id.tv_mood_score)
        val shareButton: ImageView = itemView.findViewById(R.id.iv_share)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val itemView = inflater.inflate(R.layout.item_mood_entry, parent, false)
        return MoodViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        val currentMood = moodsList[position]
        
        // Set the mood emoji
        holder.moodEmojiText.text = currentMood.emoji
        
        // Set the mood note
        if (currentMood.note.isNotEmpty()) {
            holder.moodNoteText.text = currentMood.note
            holder.moodNoteText.visibility = View.VISIBLE
        } else {
            holder.moodNoteText.visibility = View.GONE
        }
        
        // Format and set the date and time
        val dateFormatter = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
        val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())
        val moodDate = Date(currentMood.timestamp)
        
        holder.moodDateText.text = dateFormatter.format(moodDate)
        holder.moodTimeText.text = timeFormatter.format(moodDate)
        
        // Set mood category based on emoji
        val moodCategory = getMoodCategory(currentMood.emoji)
        holder.moodCategoryText.text = moodCategory
        
        // Set mood score based on emoji
        val moodScore = getMoodScore(currentMood.emoji)
        holder.moodScoreText.text = moodScore
        
        // Set up the share button click listener
        holder.shareButton.setOnClickListener {
            onShareButtonClicked(currentMood)
        }
    }
    
    override fun getItemCount(): Int {
        return moodsList.size
    }
    
    // Get mood category based on emoji
    private fun getMoodCategory(emoji: String): String {
        return when (emoji) {
            "😄" -> "Very Happy"
            "😊" -> "Happy"
            "😐" -> "Neutral"
            "😢" -> "Sad"
            "😠" -> "Angry"
            else -> "Unknown"
        }
    }
    
    // Get mood score based on emoji (1-10 scale)
    private fun getMoodScore(emoji: String): String {
        return when (emoji) {
            "😄" -> "9.5"
            "😊" -> "8.0"
            "😐" -> "5.0"
            "😢" -> "3.0"
            "😠" -> "2.0"
            else -> "5.0"
        }
    }
}