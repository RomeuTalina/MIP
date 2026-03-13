package com.mip.agenda.ui.agenda

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.mip.agenda.R
import com.mip.agenda.data.model.Priority
import com.mip.agenda.data.model.Task
import com.mip.agenda.databinding.FragmentAgendaBinding

class AgendaFragment : Fragment() {

    private var _binding: FragmentAgendaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AgendaViewModel by viewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAgendaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterChips()
        setupFab()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            onTaskClick = { task ->
                val action = AgendaFragmentDirections
                    .actionAgendaFragmentToAddEditTaskFragment(taskId = task.id)
                findNavController().navigate(action)
            },
            onCheckChanged = { task ->
                viewModel.toggleTaskCompletion(task)
            }
        )

        binding.tasksRecyclerView.apply {
            adapter = taskAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        // Swipe to delete
        val swipeHandler = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val task = taskAdapter.currentList[position]
                viewModel.deleteTask(task)
                Snackbar.make(binding.root, R.string.task_deleted, Snackbar.LENGTH_SHORT).show()
            }
        }
        ItemTouchHelper(swipeHandler).attachToRecyclerView(binding.tasksRecyclerView)
    }

    private fun setupFilterChips() {
        binding.chipAll.isChecked = true

        binding.filterChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val priority = when {
                checkedIds.contains(R.id.chipUrgent) -> Priority.URGENT
                checkedIds.contains(R.id.chipImportant) -> Priority.IMPORTANT
                checkedIds.contains(R.id.chipUnimportant) -> Priority.UNIMPORTANT
                else -> null
            }
            viewModel.setFilter(priority)
        }
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            val action = AgendaFragmentDirections
                .actionAgendaFragmentToAddEditTaskFragment(taskId = -1L)
            findNavController().navigate(action)
        }
    }

    private fun observeViewModel() {
        viewModel.tasks.observe(viewLifecycleOwner) { tasks ->
            taskAdapter.submitList(tasks)
            binding.emptyStateText.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
            binding.tasksRecyclerView.visibility = if (tasks.isEmpty()) View.GONE else View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
