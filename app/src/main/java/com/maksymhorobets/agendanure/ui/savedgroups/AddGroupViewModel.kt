package com.maksymhorobets.agendanure.ui.savedgroups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksymhorobets.agendanure.data.local.SettingsStore
import com.maksymhorobets.agendanure.domain.model.Group
import com.maksymhorobets.agendanure.domain.repository.NureRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AddGroupState {
    object Loading : AddGroupState()
    data class HasGroups(val groups: List<Group>) : AddGroupState()
    data class Error(val error: String) : AddGroupState()
}

class AddGroupViewModel(
    private val nureRepository: NureRepository,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val _searchText = MutableStateFlow("")
    val searchText: StateFlow<String> = _searchText.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)

    val contentState: StateFlow<AddGroupState> = combine(
        nureRepository.groups,
        _searchText,
        _error
    ) { groups, search, error ->
        if (error != null) return@combine AddGroupState.Error(error)
        if (groups.isEmpty()) return@combine AddGroupState.Loading

        val filtered = if (search.isEmpty()) {
            groups
        } else {
            groups.filter { it.name.contains(search, ignoreCase = true) }
        }
        AddGroupState.HasGroups(filtered)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AddGroupState.Loading)

    init {
        loadGroups()
    }

    fun loadGroups() {
        viewModelScope.launch {
            _error.value = null
            try {
                nureRepository.getGroups()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load groups"
            }
        }
    }

    fun onSearchTextChange(text: String) {
        _searchText.value = text
    }

    fun addGroup(group: Group) {
        viewModelScope.launch {
            val currentSaved = settingsStore.savedGroupsFlow.first()
            if (!currentSaved.any { it.id == group.id }) {
                settingsStore.updateSavedGroups(currentSaved + group)
            }
        }
    }
}
