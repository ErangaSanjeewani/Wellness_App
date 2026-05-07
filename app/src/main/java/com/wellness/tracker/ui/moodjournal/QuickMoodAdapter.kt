package com.wellness.tracker.ui.moodjournal

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wellness.tracker.databinding.ItemQuickMoodBinding

class QuickMoodAdapter(
    private val moods: List<String>,
    private val onMoodSelected: (String) -> Unit
) : RecyclerView.Adapter<QuickMoodAdapter.QuickMoodViewHolder>() {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickMoodViewHolder {
        val binding = ItemQuickMoodBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return QuickMoodViewHolder(binding)
    }

    override fun onBindViewHolder(holder: QuickMoodViewHolder, position: Int) {
        holder.bind(moods[position], position == selectedPosition, position) // Pass position here
    }

    override fun getItemCount(): Int = moods.size

    inner class QuickMoodViewHolder(
        private val binding: ItemQuickMoodBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(emoji: String, isSelected: Boolean, position: Int) { // Receive position as parameter
            binding.textEmoji.text = emoji

            // Highlight selected mood
            binding.cardMood.strokeWidth = if (isSelected) 4 else 0

            binding.cardMood.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = position // Use the passed position (SAFEST METHOD)

                // Notify changes for visual update
                if (previousPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(previousPosition)
                }
                if (selectedPosition != RecyclerView.NO_POSITION) {
                    notifyItemChanged(selectedPosition)
                }

                onMoodSelected(emoji)
            }
        }
    }
}