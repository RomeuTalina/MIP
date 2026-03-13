package com.mip.agenda.ui.common

import com.google.android.material.chip.Chip
import com.mip.agenda.R
import com.mip.agenda.data.model.Priority

object PriorityChipHelper {

    fun styleChip(chip: Chip, priority: Priority) {
        val context = chip.context
        when (priority) {
            Priority.URGENT -> {
                chip.text = context.getString(R.string.priority_urgent)
                chip.setChipBackgroundColorResource(R.color.priority_urgent)
                chip.setTextColor(context.getColor(R.color.white))
            }
            Priority.IMPORTANT -> {
                chip.text = context.getString(R.string.priority_important)
                chip.setChipBackgroundColorResource(R.color.priority_important)
                chip.setTextColor(context.getColor(R.color.white))
            }
            Priority.UNIMPORTANT -> {
                chip.text = context.getString(R.string.priority_unimportant)
                chip.setChipBackgroundColorResource(R.color.priority_unimportant)
                chip.setTextColor(context.getColor(R.color.on_surface_variant))
            }
        }
    }

    fun getColorForPriority(priority: Priority): Int {
        return when (priority) {
            Priority.URGENT -> R.color.priority_urgent
            Priority.IMPORTANT -> R.color.priority_important
            Priority.UNIMPORTANT -> R.color.priority_unimportant
        }
    }
}
