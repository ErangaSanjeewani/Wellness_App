package com.wellness.tracker.ui.moodjournal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wellness.tracker.data.MoodEntry
import com.wellness.tracker.databinding.ItemMoodEntryBinding

class MoodEntryAdapter(
    private val onDeleteClicked: (MoodEntry) -> Unit
) : ListAdapter<MoodEntry, MoodEntryAdapter.MoodEntryViewHolder>(MoodEntryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodEntryViewHolder {
        val binding = ItemMoodEntryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MoodEntryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MoodEntryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MoodEntryViewHolder(
        private val binding: ItemMoodEntryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(moodEntry: MoodEntry) {
            binding.apply {
                textEmoji.text = moodEntry.moodEmoji
                textDateTime.text = moodEntry.dateTime
                
                // Show note if available, hide otherwise
                if (moodEntry.note.isNotEmpty()) {
                    textNote.text = moodEntry.note
                    textNote.visibility = View.VISIBLE
                } else {
                    textNote.visibility = View.GONE
                }
                
                buttonDelete.setOnClickListener {
                    onDeleteClicked(moodEntry)
                }
            }
        }
    }

    private class MoodEntryDiffCallback : DiffUtil.ItemCallback<MoodEntry>() {
        override fun areItemsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MoodEntry, newItem: MoodEntry): Boolean {
            return oldItem == newItem
        }
    }
}
