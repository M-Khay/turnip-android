package gg.turnip.app.update

import android.app.Activity

interface AppUpdateApi {
    fun checkOrResumeForImmediateUpdate(activity: Activity, requestCode: Int, priority: (priority: Int) -> Unit)
    fun checkForImmediateUpdate(activity: Activity, requestCode: Int, priority: (priority: Int) -> Unit)
    fun handleUpdateResponse(activity: Activity, requestCode: Int, activityResultCode: Int, priority: (priority: Int) -> Unit, cancelCallback: () -> Unit)
}