package gg.turnip.android.remote

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers


object ApiConstant {

    //endpoints
    const val GAME_LIST = "test"

    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}