package com.taskreminder.data.database

import androidx.room.TypeConverter
import com.taskreminder.data.model.Priority
import com.taskreminder.data.model.Recurrence
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? = value?.let { Date(it) }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? = date?.time

    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority = Priority.valueOf(value)

    @TypeConverter
    fun fromRecurrence(value: Recurrence?): String? = value?.name

    @TypeConverter
    fun toRecurrence(value: String?): Recurrence? = value?.let { Recurrence.valueOf(it) }
}
