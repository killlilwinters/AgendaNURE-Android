package com.maksymhorobets.agendanure.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.maksymhorobets.agendanure.domain.model.EntryType
import com.maksymhorobets.agendanure.domain.model.LessonLink
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonLinkDao {
    @Query("SELECT * FROM lesson_links WHERE subjectId = :subjectId AND (type = :type OR type = :sharedType)")
    fun getLinksForSubjectFlow(
        subjectId: Int, 
        type: EntryType, 
        sharedType: EntryType
    ): Flow<List<LessonLink>>
    
    @Query("SELECT * FROM lesson_links WHERE subjectId = :subjectId AND (type = :type OR type = :sharedType)")
    fun getLinksForSubject(
        subjectId: Int, 
        type: EntryType, 
        sharedType: EntryType
    ): List<LessonLink>

    @Query("SELECT * FROM lesson_links WHERE subjectId = :subjectId")
    fun getAllLinksForSubjectFlow(subjectId: Int): Flow<List<LessonLink>>
    
    @Query("SELECT * FROM lesson_links WHERE subjectId = :subjectId")
    fun getAllLinksForSubject(subjectId: Int): List<LessonLink>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertLink(link: LessonLink): Long

    @Update
    fun updateLink(link: LessonLink): Int

    @Delete
    fun deleteLink(link: LessonLink): Int
}
