package com.mip.agenda.ui.agenda

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.mip.agenda.data.model.Task
import com.mip.agenda.databinding.ItemTaskBinding
import com.mip.agenda.ui.common.PriorityChipHelper
import com.mip.agenda.util.DateTimeUtils

class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onCheckChanged: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.taskTitle.text = task.title
            binding.taskDate.text = DateTimeUtils.formatDateForDisplay(task.dueDate)

            if (task.dueTime != null) {
                binding.taskTime.text = DateTimeUtils.formatTime(task.dueTime)
                binding.taskTime.visibility = android.view.View.VISIBLE
            } else {
                binding.taskTime.visibility = android.view.View.GONE
            }

            PriorityChipHelper.styleChip(binding.priorityChip, task.priority)

            binding.taskCheckbox.isChecked = task.isCompleted
            updateStrikethrough(task.isCompleted)

            binding.taskCheckbox.setOnClickListener {
                onCheckChanged(task)
            }

            binding.root.setOnClickListener {
                onTaskClick(task)
            }
        }

        private fun updateStrikethrough(isCompleted: Boolean) {
            if (isCompleted) {
                binding.taskTitle.paintFlags =
                    binding.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.taskTitle.alpha = 0.5f
            } else {
                binding.taskTitle.paintFlags =
                    binding.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.taskTitle.alpha = 1.0f
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean {
            return oldItem == newItem
        }
    }
}
