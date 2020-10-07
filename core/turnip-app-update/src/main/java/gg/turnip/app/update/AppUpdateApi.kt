package gg.turnip.app.update

import android.app.Activity

interface AppUpdateApi {
    fun checkForUpdate(activity: Activity, requestCode: Int, cancelVersionCode: Int, callback: (state: DownloadState, updateType: UpdateType) -> Unit)
    fun unRegisterFlexibleUpdateListener()
    fun restartApp()
    fun handleUpdateResponse(activity: Activity, requestCode: Int, activityResultCode: Int, callback: (state: DownloadState, updateType: UpdateType) -> Unit, cancelCallback: (versionCode: Int) -> Unit)
}

enum class DownloadState {
    DOWNLOADED,
    CANCELED,
    DOWNLOADING,
    FAILED,
    INSTALLED,
    INSTALLING,
    PENDING,
    UNKNOWN
}

enum class UpdateType {
    BLOCKING,
    NON_BLOCKING,
    APP_STORE
}