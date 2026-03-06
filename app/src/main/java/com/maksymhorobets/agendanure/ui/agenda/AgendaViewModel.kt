package com.maksymhorobets.agendanure.ui.agenda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksymhorobets.agendanure.data.local.SettingsStore
import com.maksymhorobets.agendanure.domain.model.Group
import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import com.maksymhorobets.agendanure.domain.repository.LessonLinkRepository
import com.maksymhorobets.agendanure.domain.repository.NureRepository
import com.maksymhorobets.agendanure.domain.repository.NextEventTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AgendaContentState {
    object NoGroupSelected : AgendaContentState()
    object Loading : AgendaContentState()
    object EmptySchedule : AgendaContentState()
    data class HasEntries(val entries: List<ScheduleEntry>) : AgendaContentState()
    data class Error(val message: String) : AgendaContentState()
}

class AgendaViewModel(
    private val nureRepository: NureRepository,
    private val nextEventTracker: NextEventTracker,
    private val settingsStore: SettingsStore,
    private val lessonLinkRepository: LessonLinkRepository
) : ViewModel() {

    val savedGroups: StateFlow<List<Group>> = settingsStore.savedGroupsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedGroup = MutableStateFlow<Group?>(null)
    val selectedGroup: StateFlow<Group?> = _selectedGroup.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)

    val contentState: StateFlow<AgendaContentState> = combine(
        _selectedGroup,
        nureRepository.schedules,
        _lastError
    ) { group, schedules, error ->
        if (error != null) return@combine AgendaContentState.Error(error)
        if (group == null) return@combine AgendaContentState.NoGroupSelected

        val schedule = schedules[group.id]
        if (schedule == null) return@combine AgendaContentState.Loading

        if (schedule.entries.isEmpty()) {
            AgendaContentState.EmptySchedule
        } else {
            AgendaContentState.HasEntries(schedule.entries)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AgendaContentState.Loading)

    val nextEvent = nextEventTracker.nextEvent

    init {
        // Automatically select the first group when savedGroups changes
        viewModelScope.launch {
            savedGroups.collect { groups ->
                if (groups.isEmpty()) {
                    _selectedGroup.value = null
                } else if (_selectedGroup.value == null) {
                    selectGroup(groups.first())
                }
            }
        }
        
        // Pass the updated schedule to NextEventTracker
        viewModelScope.launch {
            combine(_selectedGroup, nureRepository.schedules) { group, schedules ->
                group?.let { schedules[it.id]?.entries } ?: emptyList()
            }.collect { entries ->
                nextEventTracker.updateSchedule(entries)
            }
        }
    }

    fun selectGroup(group: Group) {
        _selectedGroup.value = group
        loadEntries(group)
    }

    fun retry() {
        _lastError.value = null
        _selectedGroup.value?.let { loadEntries(it) }
    }

    private fun loadEntries(group: Group) {
        viewModelScope.launch {
            _lastError.value = null
            try {
                nureRepository.getEntries(group.id)
            } catch (e: Exception) {
                _lastError.value = e.localizedMessage ?: "Unknown error"
            }
        }
    }
}
