package com.maksymhorobets.agendanure.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maksymhorobets.agendanure.data.local.SettingsStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val settingsStore: SettingsStore) : ViewModel() {

    val launchTimes: StateFlow<Int> = settingsStore.launchTimesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    fun onLaunch() {
        viewModelScope.launch {
            settingsStore.incrementLaunchTimes()
        }
    }

    fun triggerReviewAndReset() {
        viewModelScope.launch {
            settingsStore.resetLaunchTimes()
            // Here you'd interact with Play Core In-App Review API
            // using a shared mechanism or activity context.
        }
    }
}
