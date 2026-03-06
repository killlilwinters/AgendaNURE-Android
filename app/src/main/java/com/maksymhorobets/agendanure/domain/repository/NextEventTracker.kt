package com.maksymhorobets.agendanure.domain.repository

import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import kotlinx.coroutines.flow.StateFlow

sealed class NextEvent {
    data class InProgress(val entry: ScheduleEntry, val nextDate: Long) : NextEvent()
    data class Waiting(val nextEntry: ScheduleEntry, val nextDate: Long) : NextEvent()
}

interface NextEventTracker {
    val currentDate: StateFlow<Long>
    val nextEvent: StateFlow<NextEvent?>
    
    fun updateSchedule(schedule: List<ScheduleEntry>)
}
