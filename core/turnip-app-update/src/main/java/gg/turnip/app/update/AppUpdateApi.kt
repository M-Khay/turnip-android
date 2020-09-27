package gg.turnip.app.update

import android.app.Activity

interface AppUpdateApi {
    fun checkOrResumeForImmediateUpdate(activity: Activity, requestCode: Int)
    fun checkForImmediateUpdate(activity: Activity, requestCode: Int)
    fun handleUpdateResponse(activity: Activity, requestCode: Int, activityResultCode: Int)
}