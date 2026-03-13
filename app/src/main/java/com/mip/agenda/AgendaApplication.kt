package com.mip.agenda

import android.app.Application
import com.google.android.material.color.DynamicColors
import com.mip.agenda.data.local.AppDatabase
import com.mip.agenda.data.repository.TaskRepository

class AgendaApplication : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { TaskRepository(database.taskDao()) }

    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
