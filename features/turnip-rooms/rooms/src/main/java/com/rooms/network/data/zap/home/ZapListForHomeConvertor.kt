package com.rooms.network.data.zap.home

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.rooms.network.data.zap.ZapListForHome
import com.rooms.network.data.zap.ZapListForHomeBody
import com.rooms.network.remote.data.MeData

class ZapListForHomeConvertor {
    @TypeConverter
    fun toZapListForHomeObject(value: String?): ZapListForHomeBody? {
        if(value?.contains("null") == true || value.isNullOrEmpty() ){
            return ZapListForHomeBody(null,null,null)
        }
        val type = object : TypeToken<ZapListForHomeBody>() {}.type
        return Gson().fromJson<ZapListForHomeBody>(value, type)
    }

    @TypeConverter
    fun toZapListForHomeJson(value: ZapListForHomeBody?): String {
        val type = object : TypeToken<ZapListForHomeBody>() {}.type
        return Gson().toJson(value, type)
    }
}