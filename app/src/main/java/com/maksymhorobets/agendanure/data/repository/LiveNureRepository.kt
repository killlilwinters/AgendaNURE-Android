package com.maksymhorobets.agendanure.data.repository

import com.maksymhorobets.agendanure.data.local.CachesManager
import com.maksymhorobets.agendanure.data.network.NureApi
import com.maksymhorobets.agendanure.domain.model.Group
import com.maksymhorobets.agendanure.domain.repository.GroupsCache
import com.maksymhorobets.agendanure.domain.repository.NureRepository
import com.maksymhorobets.agendanure.domain.repository.Schedule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.serializer

class LiveNureRepository(
    private val api: NureApi,
    private val cache: CachesManager
) : NureRepository {

    private val ttl: Long = 24L * 60L * 60L * 1000L // 1 day in millis

    private val _groups = MutableStateFlow<List<Group>>(emptyList())
    override val groups: StateFlow<List<Group>> = _groups.asStateFlow()

    private val _schedules = MutableStateFlow<Map<Int, Schedule>>(emptyMap())
    override val schedules: StateFlow<Map<Int, Schedule>> = _schedules.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            val cached = cache.load("groups_list", serializer<GroupsCache>())
            if (cached != null) {
                _groups.value = cached.groups
            }
        }
    }

    override suspend fun getGroups() {
        val cached = cache.load("groups_list", serializer<GroupsCache>())
        if (cached != null && !isCacheExpired(cached.fetchedAt)) {
            _groups.value = cached.groups
            return
        }
        try {
            refreshGroups()
        } catch (e: Exception) {
            if (cached != null) {
                _groups.value = cached.groups
            } else {
                throw e
            }
        }
    }

    override suspend fun getEntries(groupIdentifier: Int) {
        val inMemory = _schedules.value[groupIdentifier]
        if (inMemory != null && !isCacheExpired(inMemory.fetchedAt)) {
            return
        }
        
        val cached = cache.load("schedule_$groupIdentifier", serializer<Schedule>())
        if (cached != null && !isCacheExpired(cached.fetchedAt)) {
            _schedules.value = _schedules.value.toMutableMap().apply { put(groupIdentifier, cached) }
            return
        }
        
        try {
            refreshEntries(groupIdentifier)
        } catch (e: Exception) {
            if (cached != null) {
                _schedules.value = _schedules.value.toMutableMap().apply { put(groupIdentifier, cached) }
            } else if (inMemory != null) {
                // Keep in memory
            } else {
                throw e
            }
        }
    }

    override suspend fun forceRefreshEntries(groupIdentifier: Int) {
        refreshEntries(groupIdentifier)
    }

    override fun reset() {
        _groups.value = emptyList()
        _schedules.value = emptyMap()
    }

    private suspend fun refreshGroups() {
        try {
            val fetchedResponse = api.getGroups()
            val fetchedGroups = fetchedResponse.data
            val groupCache = GroupsCache(groups = fetchedGroups, fetchedAt = System.currentTimeMillis())
            cache.save(groupCache, "groups_list", serializer<GroupsCache>())
            _groups.value = fetchedGroups
        } catch (e: Exception) {
            throw e
        }
    }

    private suspend fun refreshEntries(groupIdentifier: Int) {
        try {
            val entriesResponse = api.getScheduleEntries(groupIdentifier)
            val entries = entriesResponse.data
            val newSchedule = Schedule(groupId = groupIdentifier, entries = entries, fetchedAt = System.currentTimeMillis())
            
            if (_schedules.value[groupIdentifier] != newSchedule) {
                 cache.save(newSchedule, "schedule_$groupIdentifier", serializer<Schedule>())
                 _schedules.value = _schedules.value.toMutableMap().apply { put(groupIdentifier, newSchedule) }
            }
        } catch (e: Exception) {
            throw e
        }
    }

    private fun isCacheExpired(fetchTime: Long): Boolean {
        return (System.currentTimeMillis() - fetchTime) > ttl
    }
}
