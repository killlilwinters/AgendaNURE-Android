package com.maksymhorobets.agendanure.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.maksymhorobets.agendanure.domain.model.EntryType
import com.maksymhorobets.agendanure.domain.model.LessonLink

class EntryTypeConverter {
    @TypeConverter
    fun fromEntryType(type: EntryType): String = type.rawValue
    
    @TypeConverter
    fun toEntryType(value: String): EntryType = EntryType.fromValue(value)
}

@Database(entities = [LessonLink::class], version = 1, exportSchema = false)
@TypeConverters(EntryTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonLinkDao(): LessonLinkDao
}
