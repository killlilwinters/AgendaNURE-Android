package com.maksymhorobets.agendanure.data.repository

import com.maksymhorobets.agendanure.data.local.LessonLinkDao
import com.maksymhorobets.agendanure.domain.model.EntryType
import com.maksymhorobets.agendanure.domain.model.LessonLink
import com.maksymhorobets.agendanure.domain.repository.LessonLinkRepository
import kotlinx.coroutines.flow.Flow

class LiveLessonLinkRepository(
    private val dao: LessonLinkDao
) : LessonLinkRepository {
    
    override fun linksForSubjectFlow(subjectId: Int, type: EntryType): Flow<List<LessonLink>> {
        return dao.getLinksForSubjectFlow(subjectId, type, EntryType.Shared)
    }

    override suspend fun linksForSubject(subjectId: Int, type: EntryType): List<LessonLink> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        return@withContext dao.getLinksForSubject(subjectId, type, EntryType.Shared)
    }

    override fun allLinksForSubjectFlow(subjectId: Int): Flow<List<LessonLink>> {
        return dao.getAllLinksForSubjectFlow(subjectId)
    }

    override suspend fun allLinksForSubject(subjectId: Int): List<LessonLink> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
         return@withContext dao.getAllLinksForSubject(subjectId)
    }

    override suspend fun addLink(link: LessonLink) {
         kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { dao.insertLink(link) }
    }

    override suspend fun removeLink(link: LessonLink) {
         kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { dao.deleteLink(link) }
    }

    override suspend fun updateLink(link: LessonLink) {
         kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { dao.updateLink(link) }
    }
}
