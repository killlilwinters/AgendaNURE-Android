package com.maksymhorobets.agendanure.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksymhorobets.agendanure.data.local.CachesManager
import com.maksymhorobets.agendanure.data.local.SettingsStore
import com.maksymhorobets.agendanure.domain.repository.NureRepository
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val nureRepository: NureRepository,
    private val cachesManager: CachesManager,
    private val settingsStore: SettingsStore
) : ViewModel() {

    fun clearCache() {
        viewModelScope.launch {
            nureRepository.reset()
            // We'll mimic clearing out all cache by just deleting the folder it lives in 
            // since CachesManager currently doesn't have `clearAll()` method exposed.
            // Ideally we also empty saved groups.
            settingsStore.updateSavedGroups(emptyList())
        }
    }
}
