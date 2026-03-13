package com.mip.agenda.ui.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.mip.agenda.AgendaApplication
import com.mip.agenda.data.model.Task
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as AgendaApplication).repository

    private val _selectedDate = MutableLiveData(LocalDate.now())
    val selectedDate: LiveData<LocalDate> = _selectedDate

    // All tasks grouped by date for dot indicators
    val tasksByDate: LiveData<Map<LocalDate, List<Task>>> =
        repository.getAllTasks().map { tasks ->
            tasks.groupBy { it.dueDate }
        }.asLiveData()

    // Tasks for the selected day
    val selectedDayTasks: LiveData<List<Task>> = _selectedDate.switchMap { date ->
        repository.getTasksByDate(date).asLiveData()
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }
}
