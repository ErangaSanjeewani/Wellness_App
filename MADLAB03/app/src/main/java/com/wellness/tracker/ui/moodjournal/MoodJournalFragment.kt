package com.wellness.tracker.ui.moodjournal

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.wellness.tracker.R
import com.wellness.tracker.databinding.FragmentMoodJournalBinding
import com.wellness.tracker.sensor.ShakeDetector
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MoodJournalFragment : Fragment() {

    private var _binding: FragmentMoodJournalBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MoodJournalViewModel by viewModels()
    private lateinit var quickMoodAdapter: QuickMoodAdapter
    private lateinit var moodEntryAdapter: MoodEntryAdapter
    private var shakeDetector: ShakeDetector? = null

    companion object {
        // Quick mood emojis for fast logging
        private val QUICK_MOODS = listOf(
            "😢", // Sad
            "😐", // Neutral
            "😊", // Happy
            "😄", // Very happy
            "🤩", // Excited
            "💪"  // Motivated
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodJournalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupMenu()
        setupQuickMoodRecyclerView()
        setupMoodHistoryRecyclerView()
        setupObservers()
        setupClickListeners()
        setupShakeDetection()
    }

    private fun setupMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menu.clear()
                menuInflater.inflate(R.menu.mood_journal_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_share -> {
                        shareMoodSummary()
                        true
                    }
                    R.id.action_chart -> {
                        showMoodChart()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupQuickMoodRecyclerView() {
        quickMoodAdapter = QuickMoodAdapter(QUICK_MOODS) { emoji ->
            // Log mood immediately with no note
            viewModel.addMoodEntry(emoji, "")
        }

        binding.recyclerQuickMoods.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = quickMoodAdapter
        }
    }

    private fun setupMoodHistoryRecyclerView() {
        moodEntryAdapter = MoodEntryAdapter { moodEntry ->
            viewModel.deleteMoodEntry(moodEntry)
        }

        binding.recyclerMoodHistory.apply {
            // Use GridLayoutManager on tablets in landscape
            layoutManager = if (isTabletLandscape()) {
                GridLayoutManager(requireContext(), 2)
            } else {
                LinearLayoutManager(requireContext())
            }
            adapter = moodEntryAdapter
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
                    moodEntryAdapter.submitList(state.moodEntries)
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabLogMood.setOnClickListener {
            showLogMoodDialog()
        }
    }

    private fun showLogMoodDialog() {
        val dialog = LogMoodDialogFragment.newInstance()
        dialog.setOnSaveListener { mood, note ->
            viewModel.addMoodEntry(mood, note)
        }
        dialog.show(parentFragmentManager, LogMoodDialogFragment.TAG)
    }

    private fun shareMoodSummary() {
        // Get mood entries for the current week
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val startOfWeek = dateFormat.format(calendar.time)
        
        // Get all mood entries and filter for this week
        val weekMoods = viewModel.uiState.value.moodEntries
            .filter { it.dateTime >= startOfWeek }
            .sortedBy { it.dateTime }
            .map { it.moodEmoji }
            .joinToString("")
        
        val summaryText = if (weekMoods.isNotEmpty()) {
            getString(R.string.mood_share_text, weekMoods)
        } else {
            getString(R.string.mood_share_empty)
        }
        
        // Create implicit intent to share
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, summaryText)
        }
        
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_mood_title)))
    }

    /**
     * Sets up shake detection for quick mood logging
     * This advanced feature demonstrates sensor integration
     */
    private fun setupShakeDetection() {
        shakeDetector = ShakeDetector(requireContext()) {
            // Quick mood logging on shake - use a random positive mood
            val randomMood = QUICK_MOODS.filter { it in listOf("😊", "😄", "🤩", "💪") }.random()
            viewModel.addMoodEntry(randomMood, "Logged via shake gesture")
            
            // No popup message - silent mood logging
        }
        shakeDetector?.startListening()
    }

    /**
     * Shows the mood trend chart fragment
     */
    private fun showMoodChart() {
        findNavController().navigate(R.id.moodChartFragment)
    }

    override fun onResume() {
        super.onResume()
        shakeDetector?.startListening()
    }

    override fun onPause() {
        super.onPause()
        shakeDetector?.stopListening()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        shakeDetector?.stopListening()
        _binding = null
    }
}
