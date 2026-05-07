package com.wellness.tracker.ui.habittracker

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.wellness.tracker.databinding.FragmentHabitTrackerBinding
import kotlinx.coroutines.launch

class HabitTrackerFragment : Fragment() {

    private var _binding: FragmentHabitTrackerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HabitTrackerViewModel by viewModels()
    private lateinit var habitAdapter: HabitAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(
            onCheckboxToggled = { habit ->
                viewModel.toggleHabitCompletion(habit)
            },
            onDeleteClicked = { habit ->
                viewModel.deleteHabit(habit)
            }
        )

        binding.recyclerHabits.apply {
            // Use GridLayoutManager on tablets in landscape
            layoutManager = if (isTabletLandscape()) {
                GridLayoutManager(requireContext(), 2)
            } else {
                LinearLayoutManager(requireContext())
            }
            adapter = habitAdapter
        }
    }

    private fun isTabletLandscape(): Boolean {
        val configuration = resources.configuration
        val isTablet = (configuration.screenLayout and Configuration.SCREENLAYOUT_SIZE_MASK) >= 
                Configuration.SCREENLAYOUT_SIZE_LARGE
        val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        return isTablet && isLandscape
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    habitAdapter.submitList(state.habits)
                    updateProgress(state)
                }
            }
        }
    }

    private fun updateProgress(state: HabitTrackerUiState) {
        binding.apply {
            if (state.totalCount > 0) {
                textProgress.text = "${state.completedCount}/${state.totalCount} Habits Completed - ${state.progressPercentage}%"
                progressBar.progress = state.progressPercentage
            } else {
                textProgress.text = "No habits for today"
                progressBar.progress = 0
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabAddHabit.setOnClickListener {
            showAddHabitDialog()
        }
    }

    private fun showAddHabitDialog() {
        val dialog = AddEditHabitDialogFragment.newInstance()
        dialog.setOnSaveListener { title, description ->
            viewModel.addHabit(title, description)
        }
        dialog.show(parentFragmentManager, AddEditHabitDialogFragment.TAG)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
