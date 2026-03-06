package com.maksymhorobets.agendanure.domain.repository

import com.maksymhorobets.agendanure.domain.model.EntryType
import com.maksymhorobets.agendanure.domain.model.LessonLink
import kotlinx.coroutines.flow.Flow

interface LessonLinkRepository {
    fun linksForSubjectFlow(subjectId: Int, type: EntryType): Flow<List<LessonLink>>
    suspend fun linksForSubject(subjectId: Int, type: EntryType): List<LessonLink>
    
    fun allLinksForSubjectFlow(subjectId: Int): Flow<List<LessonLink>>
    suspend fun allLinksForSubject(subjectId: Int): List<LessonLink>
    
    suspend fun addLink(link: LessonLink)
    suspend fun removeLink(link: LessonLink)
    suspend fun updateLink(link: LessonLink)
}
