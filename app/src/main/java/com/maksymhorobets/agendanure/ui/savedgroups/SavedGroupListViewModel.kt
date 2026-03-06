package com.maksymhorobets.agendanure.ui.savedgroups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksymhorobets.agendanure.data.local.CachesManager
import com.maksymhorobets.agendanure.data.local.SettingsStore
import com.maksymhorobets.agendanure.domain.model.Group
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedGroupListViewModel(
    private val settingsStore: SettingsStore,
    private val cachesManager: CachesManager
) : ViewModel() {

    val savedGroups: StateFlow<List<Group>> = settingsStore.savedGroupsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun removeGroup(group: Group) {
        viewModelScope.launch {
            val updated = savedGroups.value.filter { it.id != group.id }
            settingsStore.updateSavedGroups(updated)
            // Ideally clear cache for this group as well
            // Since cachesManager doesn't have `clear` method in our translation yet, we can add it or ignore for now
        }
    }
}
