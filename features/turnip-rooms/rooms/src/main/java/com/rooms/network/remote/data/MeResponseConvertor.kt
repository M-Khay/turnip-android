package com.rooms.network.remote.data

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MeResponseConvertor {
    @TypeConverter
    fun toMeDataObject(meData: String): MeData {
        val type = object : TypeToken<MeData>() {}.type
        return Gson().fromJson(meData, type)
    }

    @TypeConverter
    fun toMeDataJson(meData: MeData): String {
        val type = object : TypeToken<MeData>() {}.type
        return Gson().toJson(meData, type)
    }
}