package com.mip.agenda.ui.calendar

import android.os.Bundle
import androidx.navigation.NavDirections
import com.mip.agenda.R
import kotlin.Int
import kotlin.Long
import kotlin.String

public class CalendarFragmentDirections private constructor() {
  private data class ActionCalendarFragmentToAddEditTaskFragment(
    public val taskId: Long = -1L,
    public val preselectedDate: String? = null,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_calendarFragment_to_addEditTaskFragment

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("taskId", this.taskId)
        result.putString("preselectedDate", this.preselectedDate)
        return result
      }
  }

  public companion object {
    public fun actionCalendarFragmentToAddEditTaskFragment(taskId: Long = -1L,
        preselectedDate: String? = null): NavDirections =
        ActionCalendarFragmentToAddEditTaskFragment(taskId, preselectedDate)
  }
}
