package com.wellness.tracker.ui.habittracker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.wellness.tracker.data.Habit
import com.wellness.tracker.databinding.ItemHabitBinding

class HabitAdapter(
    private val onCheckboxToggled: (Habit) -> Unit,
    private val onDeleteClicked: (Habit) -> Unit
) : ListAdapter<Habit, HabitAdapter.HabitViewHolder>(HabitDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val binding = ItemHabitBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return HabitViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HabitViewHolder(
        private val binding: ItemHabitBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(habit: Habit) {
            binding.apply {
                textTitle.text = habit.title
                textDescription.text = habit.description
                
                // Set checkbox state without triggering listener
                checkboxCompleted.setOnCheckedChangeListener(null)
                checkboxCompleted.isChecked = habit.isCompleted
                
                // Set up checkbox listener
                checkboxCompleted.setOnCheckedChangeListener { _, _ ->
                    onCheckboxToggled(habit)
                }
                
                // Set up delete button listener
                buttonDelete.setOnClickListener {
                    onDeleteClicked(habit)
                }
                
                // Apply strikethrough effect if completed
                if (habit.isCompleted) {
                    textTitle.alpha = 0.6f
                    textDescription.alpha = 0.6f
                } else {
                    textTitle.alpha = 1.0f
                    textDescription.alpha = 1.0f
                }
            }
        }
    }

    private class HabitDiffCallback : DiffUtil.ItemCallback<Habit>() {
        override fun areItemsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Habit, newItem: Habit): Boolean {
            return oldItem == newItem
        }
    }
}
