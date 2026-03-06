package com.maksymhorobets.agendanure.domain.repository

import com.maksymhorobets.agendanure.domain.model.Group
import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import kotlinx.coroutines.flow.StateFlow

interface NureRepository {
    val groups: StateFlow<List<Group>>
    val schedules: StateFlow<Map<Int, Schedule>>
    
    suspend fun getGroups()
    suspend fun getEntries(groupIdentifier: Int)
    suspend fun forceRefreshEntries(groupIdentifier: Int)
    fun reset()
}

@kotlinx.serialization.Serializable
data class GroupsCache(
    val groups: List<Group>,
    val fetchedAt: Long // Epoch millis
)

@kotlinx.serialization.Serializable
data class Schedule(
    val groupId: Int,
    val entries: List<ScheduleEntry>,
    val fetchedAt: Long // Epoch millis
)
