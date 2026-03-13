package com.mip.agenda.ui.task

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.mip.agenda.AgendaApplication
import com.mip.agenda.data.model.Priority
import com.mip.agenda.data.model.Task
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class AddEditTaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as AgendaApplication).repository

    private val _task = MutableLiveData<Task?>()
    val task: LiveData<Task?> = _task

    private val _saveComplete = MutableLiveData(false)
    val saveComplete: LiveData<Boolean> = _saveComplete

    var title: String = ""
    var description: String = ""
    var priority: Priority = Priority.UNIMPORTANT
    var dueDate: LocalDate = LocalDate.now()
    var dueTime: LocalTime? = null

    private var taskId: Long = -1L
    private var isEditing = false

    fun loadTask(id: Long) {
        if (id == -1L) return
        taskId = id
        isEditing = true

        viewModelScope.launch {
            repository.getTaskById(id)?.let { existingTask ->
                _task.value = existingTask
                title = existingTask.title
                description = existingTask.description
                priority = existingTask.priority
                dueDate = existingTask.dueDate
                dueTime = existingTask.dueTime
            }
        }
    }

    fun setPreselectedDate(dateString: String?) {
        if (!isEditing && dateString != null) {
            try {
                dueDate = LocalDate.parse(dateString)
            } catch (_: Exception) {
                // Use default (today)
            }
        }
    }

    fun saveTask() {
        if (title.isBlank()) return

        viewModelScope.launch {
            if (isEditing) {
                _task.value?.let { existingTask ->
                    repository.updateTask(
                        existingTask.copy(
                            title = title,
                            description = description,
                            priority = priority,
                            dueDate = dueDate,
                            dueTime = dueTime
                        )
                    )
                }
            } else {
                repository.insertTask(
                    Task(
                        title = title,
                        description = description,
                        priority = priority,
                        dueDate = dueDate,
                        dueTime = dueTime
                    )
                )
            }
            _saveComplete.postValue(true)
        }
    }
}
