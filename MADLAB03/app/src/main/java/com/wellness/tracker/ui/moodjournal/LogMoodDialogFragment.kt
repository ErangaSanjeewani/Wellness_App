package com.wellness.tracker.ui.moodjournal

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wellness.tracker.databinding.DialogLogMoodBinding

class LogMoodDialogFragment : DialogFragment() {

    private var _binding: DialogLogMoodBinding? = null
    private val binding get() = _binding!!

    private var selectedMood: String? = null
    private var onSaveListener: ((String, String) -> Unit)? = null

    companion object {
        const val TAG = "LogMoodDialog"

        // Extended mood options for the dialog
        private val MOOD_OPTIONS = listOf(
            "😢", // Sad
            "😔", // Disappointed
            "😐", // Neutral
            "🙂", // Slightly happy
            "😊", // Happy
            "😄", // Very happy
            "🤩", // Excited
            "💪", // Motivated
            "😴", // Tired
            "😰", // Anxious
            "😡", // Angry
            "🥰"  // Loved
        )

        fun newInstance(): LogMoodDialogFragment {
            return LogMoodDialogFragment()
        }
    }

    fun setOnSaveListener(listener: (mood: String, note: String) -> Unit) {
        onSaveListener = listener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogLogMoodBinding.inflate(layoutInflater)
        
        setupMoodOptions()
        setupClickListeners()
        
        return MaterialAlertDialogBuilder(requireContext())
            .setView(binding.root)
            .create()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    private fun setupMoodOptions() {
        val adapter = QuickMoodAdapter(MOOD_OPTIONS) { mood ->
            selectedMood = mood
        }

        binding.recyclerMoodOptions.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            this.adapter = adapter
        }
    }

    private fun setupClickListeners() {
        binding.buttonCancel.setOnClickListener {
            dismiss()
        }

        binding.buttonSave.setOnClickListener {
            if (selectedMood == null) {
                // Show error if no mood selected
                return@setOnClickListener
            }

            val note = binding.editNote.text?.toString()?.trim() ?: ""
            onSaveListener?.invoke(selectedMood!!, note)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
