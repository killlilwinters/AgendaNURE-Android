package com.maksymhorobets.agendanure.ui.savedgroups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksymhorobets.agendanure.domain.model.Group
import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import com.maksymhorobets.agendanure.domain.model.Subject
import com.maksymhorobets.agendanure.domain.repository.NureRepository
import com.maksymhorobets.agendanure.domain.repository.LessonLinkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GroupSubjectsState {
    object Loading : GroupSubjectsState()
    data class HasSubjects(val subjects: List<Subject>, val entries: List<ScheduleEntry>) : GroupSubjectsState()
    data class Error(val error: String) : GroupSubjectsState()
}

class GroupSubjectsViewModel(
    private val nureRepository: NureRepository,
    private val linksRepository: LessonLinkRepository
) : ViewModel() {

    private val _contentState = MutableStateFlow<GroupSubjectsState>(GroupSubjectsState.Loading)
    val contentState: StateFlow<GroupSubjectsState> = _contentState.asStateFlow()

    fun loadSubjects(groupId: Int) {
        viewModelScope.launch {
            _contentState.value = GroupSubjectsState.Loading
            try {
                // Ensure entries are fetched
                nureRepository.getEntries(groupId)
                val schedule = nureRepository.schedules.value[groupId]
                if (schedule != null) {
                    val entries = schedule.entries
                    val subjects = entries.map { it.subject }.distinctBy { it.id }.sortedBy { it.title }
                    _contentState.value = GroupSubjectsState.HasSubjects(subjects, entries)
                } else {
                    _contentState.value = GroupSubjectsState.HasSubjects(emptyList(), emptyList())
                }
            } catch (e: Exception) {
                _contentState.value = GroupSubjectsState.Error(e.message ?: "Failed to load subjects")
            }
        }
    }
}
