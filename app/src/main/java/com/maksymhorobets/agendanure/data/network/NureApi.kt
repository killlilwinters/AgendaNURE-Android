package com.maksymhorobets.agendanure.data.network

import com.maksymhorobets.agendanure.domain.model.Group
import com.maksymhorobets.agendanure.domain.model.Response
import com.maksymhorobets.agendanure.domain.model.ScheduleEntry
import retrofit2.http.GET
import retrofit2.http.Path

interface NureApi {
    @GET("groups")
    suspend fun getGroups(): Response<Group>

    @GET("groups/{groupId}/schedule")
    suspend fun getScheduleEntries(
        @Path("groupId") groupId: Int
    ): Response<ScheduleEntry>
}
