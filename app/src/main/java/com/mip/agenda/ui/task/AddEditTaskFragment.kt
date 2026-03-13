package com.mip.agenda.ui.task

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.mip.agenda.R
import com.mip.agenda.data.model.Priority
import com.mip.agenda.databinding.FragmentAddEditTaskBinding
import com.mip.agenda.util.DateTimeUtils
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class AddEditTaskFragment : Fragment() {

    private var _binding: FragmentAddEditTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AddEditTaskViewModel by viewModels()
    private val args: AddEditTaskFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load existing task if editing
        viewModel.loadTask(args.taskId)
        viewModel.setPreselectedDate(args.preselectedDate)

        setupToolbar()
        setupPriorityToggle()
        setupDatePicker()
        setupTimePicker()
        observeViewModel()

        // Set initial date display
        updateDateDisplay(viewModel.dueDate)
        updateTimeDisplay(viewModel.dueTime)
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_save -> {
                    saveTask()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupPriorityToggle() {
        // Set initial selection
        when (viewModel.priority) {
            Priority.URGENT -> binding.btnUrgent.isChecked = true
            Priority.IMPORTANT -> binding.btnImportant.isChecked = true
            Priority.UNIMPORTANT -> binding.btnUnimportant.isChecked = true
        }

        binding.priorityToggleGroup.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                viewModel.priority = when (checkedId) {
                    R.id.btnUrgent -> Priority.URGENT
                    R.id.btnImportant -> Priority.IMPORTANT
                    else -> Priority.UNIMPORTANT
                }
            }
        }
    }

    private fun setupDatePicker() {
        binding.dateButton.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.select_date))
                .setSelection(
                    viewModel.dueDate.atStartOfDay(ZoneId.of("UTC"))
                        .toInstant().toEpochMilli()
                )
                .build()

            datePicker.addOnPositiveButtonClickListener { millis ->
                val date = Instant.ofEpochMilli(millis)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()
                viewModel.dueDate = date
                updateDateDisplay(date)
            }

            datePicker.show(parentFragmentManager, "datePicker")
        }
    }

    private fun setupTimePicker() {
        binding.timeButton.setOnClickListener {
            val currentTime = viewModel.dueTime ?: LocalTime.of(9, 0)
            val timePicker = MaterialTimePicker.Builder()
                .setTitleText(getString(R.string.select_time))
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(currentTime.hour)
                .setMinute(currentTime.minute)
                .build()

            timePicker.addOnPositiveButtonClickListener {
                val time = LocalTime.of(timePicker.hour, timePicker.minute)
                viewModel.dueTime = time
                updateTimeDisplay(time)
            }

            timePicker.show(parentFragmentManager, "timePicker")
        }

        binding.clearTimeButton.setOnClickListener {
            viewModel.dueTime = null
            updateTimeDisplay(null)
        }
    }

    private fun updateDateDisplay(date: LocalDate) {
        binding.dateButton.text = DateTimeUtils.formatDate(date)
    }

    private fun updateTimeDisplay(time: LocalTime?) {
        if (time != null) {
            binding.timeButton.text = DateTimeUtils.formatTime(time)
            binding.clearTimeButton.visibility = View.VISIBLE
        } else {
            binding.timeButton.text = getString(R.string.set_time)
            binding.clearTimeButton.visibility = View.GONE
        }
    }

    private fun saveTask() {
        viewModel.title = binding.titleInput.text.toString().trim()
        viewModel.description = binding.descriptionInput.text.toString().trim()

        if (viewModel.title.isBlank()) {
            binding.titleInputLayout.error = getString(R.string.title_required)
            return
        }

        binding.titleInputLayout.error = null
        viewModel.saveTask()
    }

    private fun observeViewModel() {
        viewModel.task.observe(viewLifecycleOwner) { task ->
            task?.let {
                binding.toolbar.title = getString(R.string.edit_task)
                binding.titleInput.setText(it.title)
                binding.descriptionInput.setText(it.description)
                updateDateDisplay(it.dueDate)
                updateTimeDisplay(it.dueTime)

                when (it.priority) {
                    Priority.URGENT -> binding.btnUrgent.isChecked = true
                    Priority.IMPORTANT -> binding.btnImportant.isChecked = true
                    Priority.UNIMPORTANT -> binding.btnUnimportant.isChecked = true
                }
            }
        }

        viewModel.saveComplete.observe(viewLifecycleOwner) { complete ->
            if (complete) {
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
