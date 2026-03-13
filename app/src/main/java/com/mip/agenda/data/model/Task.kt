package com.mip.agenda.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class Priority(val tier: Int) {
    URGENT(0),
    IMPORTANT(1),
    UNIMPORTANT(2)
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.UNIMPORTANT,
    val dueDate: LocalDate,
    val dueTime: LocalTime? = null,
    val isCompleted: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now()
)
