package com.example.pasosprohibidos.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

enum class FigureLevel {
    BEGINNER, IMPROVER, INTERMEDIATE
}

class StringListConverter {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Gson().toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val type = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, type)
    }
}

@Entity(tableName = "figures")
@TypeConverters(StringListConverter::class)
data class Figure(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val steps: List<String> = emptyList(),
    val videoUrl: String? = null,
    val level: FigureLevel = FigureLevel.BEGINNER
)
