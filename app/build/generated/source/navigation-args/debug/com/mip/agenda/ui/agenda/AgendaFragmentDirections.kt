package com.mip.agenda.ui.agenda

import android.os.Bundle
import androidx.navigation.NavDirections
import com.mip.agenda.R
import kotlin.Int
import kotlin.Long
import kotlin.String

public class AgendaFragmentDirections private constructor() {
  private data class ActionAgendaFragmentToAddEditTaskFragment(
    public val taskId: Long = -1L,
    public val preselectedDate: String? = null,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_agendaFragment_to_addEditTaskFragment

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("taskId", this.taskId)
        result.putString("preselectedDate", this.preselectedDate)
        return result
      }
  }

  public companion object {
    public fun actionAgendaFragmentToAddEditTaskFragment(taskId: Long = -1L,
        preselectedDate: String? = null): NavDirections =
        ActionAgendaFragmentToAddEditTaskFragment(taskId, preselectedDate)
  }
}
