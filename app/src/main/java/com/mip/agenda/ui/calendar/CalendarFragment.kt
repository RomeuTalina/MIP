package com.mip.agenda.ui.calendar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.MonthDayBinder
import com.mip.agenda.R
import com.mip.agenda.data.model.Priority
import com.mip.agenda.data.model.Task
import com.mip.agenda.databinding.FragmentCalendarBinding
import com.mip.agenda.ui.agenda.TaskAdapter
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class CalendarFragment : Fragment() {

    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CalendarViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    private var selectedDate: LocalDate = LocalDate.now()
    private var tasksByDate: Map<LocalDate, List<Task>> = emptyMap()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupCalendar()
        setupRecyclerView()
        setupFab()
        observeViewModel()
    }

    private fun setupCalendar() {
        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(12)
        val endMonth = currentMonth.plusMonths(12)
        val firstDayOfWeek = firstDayOfWeekFromLocale()

        binding.calendarView.setup(startMonth, endMonth, firstDayOfWeek)
        binding.calendarView.scrollToMonth(currentMonth)

        // Setup day of week titles
        val daysOfWeek = daysOfWeek(firstDayOfWeek)
        setupDayOfWeekTitles(daysOfWeek)

        // Update month title when scrolling
        binding.calendarView.monthScrollListener = { month ->
            val yearMonth = month.yearMonth
            binding.monthTitle.text = "${yearMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${yearMonth.year}"
        }

        // Set initial month title
        binding.monthTitle.text = "${currentMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonth.year}"

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                val day = data.date
                container.dayText.text = day.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    container.dayText.visibility = View.VISIBLE

                    // Highlight selected day
                    if (day == selectedDate) {
                        container.dayText.setBackgroundResource(R.drawable.selected_day_bg)
                        container.dayText.setTextColor(
                            ContextCompat.getColor(requireContext(), R.color.white)
                        )
                    } else if (day == LocalDate.now()) {
                        container.dayText.setBackgroundResource(R.drawable.today_bg)
                        container.dayText.setTextColor(
                            ContextCompat.getColor(requireContext(), R.color.seed)
                        )
                    } else {
                        container.dayText.background = null
                        val typedValue = android.util.TypedValue()
                        requireContext().theme.resolveAttribute(
                            com.google.android.material.R.attr.colorOnSurface,
                            typedValue,
                            true
                        )
                        container.dayText.setTextColor(typedValue.data)
                    }

                    // Show dot if there are tasks
                    val tasksForDay = tasksByDate[day]
                    if (!tasksForDay.isNullOrEmpty()) {
                        container.dotIndicator.visibility = View.VISIBLE
                        val highestPriority = tasksForDay.minByOrNull { it.priority.tier }?.priority
                            ?: Priority.UNIMPORTANT
                        val dotColor = when (highestPriority) {
                            Priority.URGENT -> R.color.priority_urgent
                            Priority.IMPORTANT -> R.color.priority_important
                            Priority.UNIMPORTANT -> R.color.priority_unimportant
                        }
                        container.dotIndicator.backgroundTintList =
                            ContextCompat.getColorStateList(requireContext(), dotColor)
                    } else {
                        container.dotIndicator.visibility = View.INVISIBLE
                    }

                    container.view.setOnClickListener {
                        val oldDate = selectedDate
                        selectedDate = day
                        viewModel.selectDate(day)
                        binding.calendarView.notifyDateChanged(day)
                        binding.calendarView.notifyDateChanged(oldDate)
                    }
                } else {
                    container.dayText.visibility = View.INVISIBLE
                    container.dotIndicator.visibility = View.INVISIBLE
                    container.view.setOnClickListener(null)
                }
            }
        }
    }

    private fun setupDayOfWeekTitles(daysOfWeek: List<DayOfWeek>) {
        val dayLabels = listOf(
            binding.day1, binding.day2, binding.day3,
            binding.day4, binding.day5, binding.day6, binding.day7
        )
        daysOfWeek.forEachIndexed { index, dayOfWeek ->
            dayLabels[index].text = dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                val action = CalendarFragmentDirections
                    .actionCalendarFragmentToAddEditTaskFragment(taskId = task.id)
                findNavController().navigate(action)
            },
            onCheckChanged = { task ->
                viewModel.toggleTaskCompletion(task)
            }
        )

        binding.dayTasksRecyclerView.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            val action = CalendarFragmentDirections
                .actionCalendarFragmentToAddEditTaskFragment(
                    taskId = -1L,
                    preselectedDate = selectedDate.toString()
                )
            findNavController().navigate(action)
        }
    }

    private fun observeViewModel() {
        viewModel.tasksByDate.observe(viewLifecycleOwner) { map ->
            tasksByDate = map
            binding.calendarView.notifyCalendarChanged()
        }

        viewModel.selectedDayTasks.observe(viewLifecycleOwner) { tasks ->
            taskAdapter.submitList(tasks)
            binding.emptyDayText.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            binding.dayTasksRecyclerView.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE
        }

        viewModel.selectedDate.observe(viewLifecycleOwner) { date ->
            binding.selectedDateTitle.text = com.mip.agenda.util.DateTimeUtils.formatDateForDisplay(date)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
