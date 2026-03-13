package com.mip.agenda.ui.agenda

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.mip.agenda.AgendaApplication
import com.mip.agenda.data.model.Priority
import com.mip.agenda.data.model.Task
import kotlinx.coroutines.launch

class AgendaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as AgendaApplication).repository

    private val _selectedFilter = MutableLiveData<Priority?>(null)
    val selectedFilter: LiveData<Priority?> = _selectedFilter

    val tasks: LiveData<List<Task>> = _selectedFilter.switchMap { priority ->
        if (priority == null) {
            repository.getAllTasks().asLiveData()
        } else {
            repository.getTasksByPriority(priority).asLiveData()
        }
    }

    fun setFilter(priority: Priority?) {
        _selectedFilter.value = priority
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}
