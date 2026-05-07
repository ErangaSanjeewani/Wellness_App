package com.wellness.tracker.ui.moodjournal

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.wellness.tracker.databinding.FragmentMoodChartBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Fragment that displays a line chart showing mood trends over the past week.
 * This advanced feature demonstrates data visualization capabilities.
 */
class MoodChartFragment : Fragment() {

    private var _binding: FragmentMoodChartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MoodJournalViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoodChartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupChart()
        setupObservers()
    }

    /**
     * Configures the LineChart with proper styling and formatting
     */
    private fun setupChart() {
        val chart: LineChart = binding.moodChart
        
        // Configure chart appearance
        chart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            
            // Configure axes
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                setLabelCount(7, false)
                valueFormatter = DayValueFormatter()
            }
            
            axisLeft.apply {
                setDrawGridLines(true)
                granularity = 1f
                axisMinimum = 0f
                axisMaximum = 6f
                setLabelCount(7, false)
                valueFormatter = MoodValueFormatter()
            }
            
            axisRight.isEnabled = false
            
            // Configure legend
            legend.apply {
                isEnabled = true
                textSize = 12f
                formSize = 12f
            }
        }
    }

    /**
     * Observes mood data changes and updates the chart accordingly
     */
    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateChart(state.moodEntries)
                }
            }
        }
    }

    /**
     * Updates the chart with mood data for the past week
     * @param moodEntries List of all mood entries
     */
    private fun updateChart(moodEntries: List<com.wellness.tracker.data.MoodEntry>) {
        val chart: LineChart = binding.moodChart
        
        // Get the past 7 days
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val entries = mutableListOf<Entry>()
        
        // Create entries for each of the past 7 days
        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateString = dateFormat.format(calendar.time)
            
            // Find mood entries for this day
            val dayMoods = moodEntries.filter { it.dateTime.startsWith(dateString) }
            
            // Calculate average mood for the day (convert emoji to numeric value)
            val averageMood = if (dayMoods.isNotEmpty()) {
                dayMoods.map { emojiToNumericValue(it.moodEmoji) }.average()
            } else {
                0.0 // No mood logged for this day
            }
            
            entries.add(Entry((6 - i).toFloat(), averageMood.toFloat()))
        }
        
        // Create dataset
        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = Color.parseColor("#4CAF50")
            setCircleColor(Color.parseColor("#2E7D32"))
            lineWidth = 3f
            circleRadius = 6f
            setDrawCircleHole(true)
            circleHoleColor = Color.WHITE
            setDrawValues(false)
            setDrawFilled(true)
            fillColor = Color.parseColor("#E8F5E8")
            fillAlpha = 100
        }
        
        // Set data and refresh chart
        val lineData = LineData(dataSet)
        chart.data = lineData
        chart.invalidate()
        
        // Update summary text
        updateSummaryText(moodEntries)
    }

    /**
     * Converts emoji to numeric value for chart representation
     * @param emoji The mood emoji
     * @return Numeric value (0-6 scale)
     */
    private fun emojiToNumericValue(emoji: String): Int {
        return when (emoji) {
            "😢" -> 1 // Sad
            "😐" -> 2 // Neutral
            "😊" -> 3 // Happy
            "😄" -> 4 // Very happy
            "🤩" -> 5 // Excited
            "💪" -> 6 // Motivated
            else -> 3 // Default to happy
        }
    }

    /**
     * Updates the summary text showing mood statistics
     * @param moodEntries List of all mood entries
     */
    private fun updateSummaryText(moodEntries: List<com.wellness.tracker.data.MoodEntry>) {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFormat.format(calendar.time)
        
        // Count entries for today
        val todayEntries = moodEntries.count { it.dateTime.startsWith(today) }
        
        // Count entries for this week
        calendar.add(Calendar.DAY_OF_YEAR, -6)
        val weekStart = dateFormat.format(calendar.time)
        val weekEntries = moodEntries.count { it.dateTime >= weekStart }
        
        binding.apply {
            textTodayMoods.text = "Today: $todayEntries mood${if (todayEntries != 1) "s" else ""}"
            textWeekMoods.text = "This week: $weekEntries mood${if (weekEntries != 1) "s" else ""}"
        }
    }

    /**
     * Custom value formatter for X-axis (days)
     */
    private inner class DayValueFormatter : ValueFormatter() {
        override fun getFormattedValue(value: Float): String {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, -(6 - value.toInt()))
            return SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time)
        }
    }

    /**
     * Custom value formatter for Y-axis (mood values)
     */
    private inner class MoodValueFormatter : ValueFormatter() {
        private val moodLabels = arrayOf("", "😢", "😐", "😊", "😄", "🤩", "💪")
        
        override fun getFormattedValue(value: Float): String {
            return if (value.toInt() in moodLabels.indices) {
                moodLabels[value.toInt()]
            } else {
                ""
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
