package com.turnip.rooms_api.util

import android.util.Log

object AudioUtil {

    fun convertMonoToStereo(data: ByteArray?): ByteArray? {
        return try {
            val size = data!!.size
            val stereoSound = ByteArray(size * 2)
            var i = 0
            while (i < size) {
                stereoSound[i*2] = data[i]
                stereoSound[i*2 + 1] = data[i+ 1]
                stereoSound[i*2 + 2] = data[i]
                stereoSound[i*2 + 3] = data[i+ 1]
                i += 2
            }
            stereoSound
        } catch (e: Exception) {
            Log.e("convertMonoToStereo", e.localizedMessage, e)
            data
        }
    }
}