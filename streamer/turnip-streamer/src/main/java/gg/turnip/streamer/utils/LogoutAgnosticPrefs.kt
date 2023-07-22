package gg.turnip.streamer.utils

import android.content.Context
import android.content.SharedPreferences

object LogoutAgnosticPrefs {

    private var mPrefs: SharedPreferences? = null

    fun build(context: Context) {
        mPrefs = context.getSharedPreferences("logout_agnostic",Context.MODE_PRIVATE)
    }

    fun getInt(key: String, defValue: Int): Int {
        return mPrefs!!.getInt(key, defValue)
    }

    fun getString(key: String, defValue: String): String? {
        return mPrefs!!.getString(key, defValue)
    }

    fun putString(key: String, value: String) {
        val editor = mPrefs!!.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun putBoolean(key: String, value: Boolean) {
        val editor = mPrefs!!.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }

    fun getBoolean(key: String, defValue: Boolean): Boolean {
        return mPrefs!!.getBoolean(key, defValue)
    }
}