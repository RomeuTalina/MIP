package com.mip.agenda.ui.task

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.Long
import kotlin.String
import kotlin.jvm.JvmStatic

public data class AddEditTaskFragmentArgs(
  public val taskId: Long = -1L,
  public val preselectedDate: String? = null,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putLong("taskId", this.taskId)
    result.putString("preselectedDate", this.preselectedDate)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("taskId", this.taskId)
    result.set("preselectedDate", this.preselectedDate)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): AddEditTaskFragmentArgs {
      bundle.setClassLoader(AddEditTaskFragmentArgs::class.java.classLoader)
      val __taskId : Long
      if (bundle.containsKey("taskId")) {
        __taskId = bundle.getLong("taskId")
      } else {
        __taskId = -1L
      }
      val __preselectedDate : String?
      if (bundle.containsKey("preselectedDate")) {
        __preselectedDate = bundle.getString("preselectedDate")
      } else {
        __preselectedDate = null
      }
      return AddEditTaskFragmentArgs(__taskId, __preselectedDate)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): AddEditTaskFragmentArgs {
      val __taskId : Long?
      if (savedStateHandle.contains("taskId")) {
        __taskId = savedStateHandle["taskId"]
        if (__taskId == null) {
          throw IllegalArgumentException("Argument \"taskId\" of type long does not support null values")
        }
      } else {
        __taskId = -1L
      }
      val __preselectedDate : String?
      if (savedStateHandle.contains("preselectedDate")) {
        __preselectedDate = savedStateHandle["preselectedDate"]
      } else {
        __preselectedDate = null
      }
      return AddEditTaskFragmentArgs(__taskId, __preselectedDate)
    }
  }
}
