package com.mip.agenda.ui.calendar

import android.view.View
import android.widget.TextView
import com.kizitonwose.calendar.view.ViewContainer
import com.mip.agenda.R

class DayViewContainer(view: View) : ViewContainer(view) {
    val dayText: TextView = view.findViewById(R.id.calendarDayText)
    val dotIndicator: View = view.findViewById(R.id.dotIndicator)
}
