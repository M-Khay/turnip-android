package gg.turnip.streamer.utils

import android.util.Log
import gg.turnip.streamer.BuildConfig

interface Logger {
    fun v(tag: String?, msg: String?)
    fun v(tag: String?, msg: String, tr: Throwable?)
    fun d(tag: String?, msg: String?)
    fun d(tag: String?, msg: String, tr: Throwable?)
    fun i(tag: String?, msg: String?)
    fun i(tag: String?, msg: String, tr: Throwable?)
    fun w(tag: String?, msg: String?)
    fun w(tag: String?, msg: String, tr: Throwable?)
    fun w(tag: String?, tr: Throwable?)
    fun e(tag: String?, msg: String?)
    fun e(tag: String?, msg: String, tr: Throwable?)
}


class Log {
    companion object {
        @JvmStatic
        fun v(tag: String?, msg: String?) {
            if (BuildConfig.DEBUG) {
                Log.v(tag, msg.toString())
            }
        }

        @JvmStatic
        fun v(tag: String?, msg: String, tr: Throwable?) {
            if (BuildConfig.DEBUG) {
                Log.v(tag, msg, tr)
            }
        }

        @JvmStatic
        fun d(tag: String?, msg: String?) {
            if (BuildConfig.DEBUG) {
                Log.d(tag, msg.toString())
            }
        }

        @JvmStatic
        fun d(tag: String?, msg: String, tr: Throwable?) {
            if (BuildConfig.DEBUG) {
                Log.d(tag, msg, tr)
            }
        }

        @JvmStatic
        fun i(tag: String?, msg: String?) {
            if (BuildConfig.DEBUG) {
                Log.i(tag, msg.toString())
            }
        }

        @JvmStatic
        fun i(tag: String?, msg: String, tr: Throwable?) {
            if (BuildConfig.DEBUG) {
                Log.i(tag, msg, tr)
            }
        }

        @JvmStatic
        fun w(tag: String?, msg: String?) {
            if (BuildConfig.DEBUG) {
                Log.w(tag, msg.toString())
            }
        }

        @JvmStatic
        fun w(tag: String?, msg: String, tr: Throwable?) {
            if (BuildConfig.DEBUG) {
                Log.w(tag, msg, tr)
            }
        }

        @JvmStatic
        fun w(tag: String?, tr: Throwable?) {
            if (BuildConfig.DEBUG) {
                Log.w(tag, tr)
            }
        }

        @JvmStatic
        fun e(tag: String?, msg: String?) {
            if (BuildConfig.DEBUG) {
                Log.e(tag, msg.toString())
            }
        }

        @JvmStatic
        fun e(tag: String?, msg: String, tr: Throwable?) {
            if (BuildConfig.DEBUG) {
                Log.e(tag, msg, tr)
            }
        }
    }
}