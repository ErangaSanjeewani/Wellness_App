package com.wellness.tracker.ui.habittracker

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.wellness.tracker.databinding.DialogAddEditHabitBinding

class AddEditHabitDialogFragment : DialogFragment() {

    private var _binding: DialogAddEditHabitBinding? = null
    private val binding get() = _binding!!

    private var onSaveListener: ((String, String) -> Unit)? = null

    companion object {
        const val TAG = "AddEditHabitDialog"

        fun newInstance(): AddEditHabitDialogFragment {
            return AddEditHabitDialogFragment()
        }
    }

    fun setOnSaveListener(listener: (title: String, description: String) -> Unit) {
        onSaveListener = listener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogAddEditHabitBinding.inflate(layoutInflater)
        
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

    private fun setupClickListeners() {
        binding.buttonCancel.setOnClickListener {
            dismiss()
        }

        binding.buttonSave.setOnClickListener {
            val title = binding.editTitle.text?.toString()?.trim() ?: ""
            val description = binding.editDescription.text?.toString()?.trim() ?: ""

            if (title.isEmpty()) {
                binding.inputLayoutTitle.error = "Title is required"
                return@setOnClickListener
            }

            binding.inputLayoutTitle.error = null
            onSaveListener?.invoke(title, description)
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
