package com.example.emurge.data.local.converter

import androidx.room.TypeConverter

class StringListConverter {
    private val separator = "\u001F"

    @TypeConverter
    fun fromList(values: List<String>): String = values.joinToString(separator)

    @TypeConverter
    fun toList(value: String): List<String> {
        if (value.isBlank()) return emptyList()
        return value.split(separator)
    }
}
