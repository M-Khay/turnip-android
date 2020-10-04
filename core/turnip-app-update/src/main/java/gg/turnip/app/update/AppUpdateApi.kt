package gg.turnip.app.update

import android.app.Activity

interface AppUpdateApi {
    fun checkOrResumeForImmediateUpdate(activity: Activity, requestCode: Int, priority: (priority: Int) -> Unit)
    fun checkForImmediateUpdate(activity: Activity, requestCode: Int, priority: (priority: Int) -> Unit)
    fun checkForFlexibleUpdate(activity: Activity, requestCode: Int, callback: (state: DownloadState) -> Unit)
    fun unRegisterFlexibleUpdateListener()
    fun restartApp()
    fun handleUpdateResponse(activity: Activity, requestCode: Int, activityResultCode: Int, priority: (priority: Int) -> Unit, cancelCallback: () -> Unit)
}

enum class DownloadState {
    DOWNLOADED
}