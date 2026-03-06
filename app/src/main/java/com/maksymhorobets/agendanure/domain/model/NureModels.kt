package com.maksymhorobets.agendanure.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Response<T>(
    val success: Boolean,
    val data: List<T>,
    val message: String?,
    val error: String?
)

@Serializable
data class Group(
    val id: Int,
    val name: String,
    @SerialName("directionID") val directionId: Int? = null,
    @SerialName("specialityID") val specialityId: Int? = null
)

@Serializable
data class Subject(
    val id: Int,
    val title: String,
    val brief: String
)

@Serializable
data class Teacher(
    val id: Int,
    val fullName: String,
    val shortName: String
)

@Serializable
data class Auditorium(
    val id: Int,
    val name: String
)

@Serializable
enum class EntryType(val rawValue: String) {
    @SerialName("Shared") Shared("Shared"),
    @SerialName("Лк") Lecture("Лк"),
    @SerialName("Пз") Practical("Пз"),
    @SerialName("Лб") Laboratory("Лб"),
    @SerialName("Конс") Consultation("Конс"),
    @SerialName("Зал") Pass("Зал"),
    @SerialName("Екз") Exam("Екз"),
    @SerialName("КП/КР") TermPaper("КП/КР");

    companion object {
        fun fromValue(value: String): EntryType {
            return entries.find { it.rawValue == value } ?: Shared
        }
    }
}

@Serializable
data class ScheduleEntry(
    val id: Int,
    val startedAt: Long,
    val endedAt: Long,
    val type: EntryType = EntryType.Lecture,
    val auditorium: Auditorium,
    val numberPair: Int,
    val subject: Subject,
    val groups: List<Group>,
    val teachers: List<Teacher>,
    val isDummy: Boolean = false
) {
    companion object {
        val dummy = ScheduleEntry(
            id = (0..Int.MAX_VALUE).random(),
            startedAt = 0,
            endedAt = 0,
            type = EntryType.Shared,
            auditorium = Auditorium(id = 0, name = ""),
            numberPair = 0,
            subject = Subject(id = 0, title = "", brief = ""),
            groups = emptyList(),
            teachers = emptyList(),
            isDummy = true
        )
        
        val mock = ScheduleEntry(
            id = 36890,
            startedAt = 1765278600,
            endedAt = 1765284300,
            type = EntryType.Practical,
            auditorium = Auditorium(id = -3, name = "DL"),
            numberPair = 4,
            subject = Subject(id = 11252162, title = "Finances / Фінанси", brief = "Fin"),
            groups = listOf(Group(id = 11624675, name = "ЕЕКі-24-1", directionId = null, specialityId = null)),
            teachers = listOf(Teacher(id = 2372, fullName = "Овсюченко Юрій Вікторович", shortName = "Овсюченко Ю. В.")),
            isDummy = true
        )
    }
}

@Entity(tableName = "lesson_links")
data class LessonLink(
    @PrimaryKey val id: String, // UUID as String
    val subjectId: Int,
    var type: EntryType,
    val title: String,
    val url: String
)
