package com.wellness.tracker.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import com.wellness.tracker.databinding.FragmentSettingsBinding
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, enable the switch
            binding.switchHydrationReminder.isChecked = true
            viewModel.toggleHydrationReminder(true)
        } else {
            // Permission denied
            Snackbar.make(
                binding.root,
                "Notification permission is required for reminders",
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUI(state)
                }
            }
        }
    }

    private fun updateUI(state: SettingsUiState) {
        binding.apply {
            // Update switch state without triggering listener
            switchHydrationReminder.setOnCheckedChangeListener(null)
            switchHydrationReminder.isChecked = state.hydrationReminderEnabled
            switchHydrationReminder.setOnCheckedChangeListener { _, isChecked ->
                onHydrationReminderToggled(isChecked)
            }

            // Update slider value without triggering listener
            sliderInterval.clearOnChangeListeners()
            sliderInterval.value = state.hydrationIntervalMinutes.toFloat()
            sliderInterval.addOnChangeListener { _, value, fromUser ->
                if (fromUser) {
                    viewModel.setHydrationInterval(value.toInt())
                }
            }

            // Update interval text
            textIntervalValue.text = "${state.hydrationIntervalMinutes} minutes"

            // Enable/disable slider based on switch state
            sliderInterval.isEnabled = state.hydrationReminderEnabled
            textIntervalLabel.isEnabled = state.hydrationReminderEnabled
            textIntervalValue.isEnabled = state.hydrationReminderEnabled
        }
    }

    private fun setupClickListeners() {
        binding.sliderInterval.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                binding.textIntervalValue.text = "${value.toInt()} minutes"
            }
        }
    }

    private fun onHydrationReminderToggled(isChecked: Boolean) {
        if (isChecked) {
            // Check notification permission for Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                when {
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED -> {
                        // Permission already granted
                        viewModel.toggleHydrationReminder(true)
                    }
                    else -> {
                        // Request permission
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            } else {
                // No permission needed for older versions
                viewModel.toggleHydrationReminder(true)
            }
        } else {
            viewModel.toggleHydrationReminder(false)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
