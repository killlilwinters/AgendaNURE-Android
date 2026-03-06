package com.maksymhorobets.agendanure.data.repository

import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import com.maksymhorobets.agendanure.domain.repository.NextEvent
import com.maksymhorobets.agendanure.domain.repository.NextEventTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LiveNextEventTracker : NextEventTracker {

    private val _currentDate = MutableStateFlow(System.currentTimeMillis())
    override val currentDate: StateFlow<Long> = _currentDate.asStateFlow()

    private val _nextEvent = MutableStateFlow<NextEvent?>(null)
    override val nextEvent: StateFlow<NextEvent?> = _nextEvent.asStateFlow()

    private var currentSchedule: List<ScheduleEntry> = emptyList()
    
    private var timerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        startTimer()
    }

    override fun updateSchedule(schedule: List<ScheduleEntry>) {
        currentSchedule = schedule.sortedBy { it.startedAt }
        recomputeNextEvent(System.currentTimeMillis())
    }

    private fun recomputeNextEvent(now: Long) {
        // Entries use Unix timestamps (seconds) but `now` is millis
        // assuming standard startedAt in seconds. Wait, the iOS models `startedAt` is Int, so it's seconds.
        val nowSeconds = now / 1000

        var foundEvent: NextEvent? = null

        for (entry in currentSchedule) {
            if (entry.startedAt <= nowSeconds && nowSeconds <= entry.endedAt) {
                foundEvent = NextEvent.InProgress(entry, entry.endedAt * 1000L)
                break
            } else if (entry.startedAt > nowSeconds) {
                foundEvent = NextEvent.Waiting(entry, entry.startedAt * 1000L)
                break
            }
        }

        _nextEvent.value = foundEvent
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _currentDate.value = now
                recomputeNextEvent(now)
                delay(5000)
            }
        }
    }
}
