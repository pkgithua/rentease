package com.smartrent.manager.data.local

import androidx.room.TypeConverter

class SmartRentTypeConverters {

    @TypeConverter
    fun fromStringList(value: String?): List<String>? =
        value?.takeIf { it.isNotBlank() }?.split("|")

    @TypeConverter
    fun toStringList(list: List<String>?): String? =
        list?.joinToString("|")
}

