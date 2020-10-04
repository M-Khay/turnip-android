package gg.turnip.app.update

import android.app.Activity
import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

class AppUpdateApiImpl(context: Context) : AppUpdateApi {
    private val appUpdateManager = AppUpdateManagerFactory.create(context)

    override fun checkOrResumeForImmediateUpdate(
        activity: Activity,
        requestCode: Int,
        priority: (priority: Int) -> Unit
    ) {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability()
                == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                // If an in-app update is already running, resume the update.
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    AppUpdateType.IMMEDIATE,
                    activity,
                    requestCode
                )
            } else {
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    // For a flexible update, use AppUpdateType.FLEXIBLE
                    && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                ) {
                    // Request the update.
                    requestUpdate(activity, appUpdateInfo, requestCode)
                }
            }
        }
    }

    override fun checkForImmediateUpdate(
        activity: Activity,
        requestCode: Int,
        priority: (priority: Int) -> Unit
    ) {
        // Checks that the platform will allow the specified type of update.
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                // For a flexible update, use AppUpdateType.FLEXIBLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                // Request the update.
                requestUpdate(activity, appUpdateInfo, requestCode)
                priority.invoke(appUpdateInfo.updatePriority())
            }
        }
    }

    override fun handleUpdateResponse(
        activity: Activity,
        requestCode: Int,
        activityResultCode: Int,
        priority: (priority: Int) -> Unit,
        cancelCallback: () -> Unit
    ) {
        when (activityResultCode) {
            Activity.RESULT_OK -> {
            }
            Activity.RESULT_CANCELED -> {
                cancelCallback()
            }
            ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                checkForImmediateUpdate(activity, requestCode, priority)
            }
        }
    }

    private fun requestUpdate(activity: Activity, appUpdateInfo: AppUpdateInfo, requestCode: Int) {

        appUpdateManager.startUpdateFlowForResult(
            appUpdateInfo,
            AppUpdateType.IMMEDIATE,
            activity,
            requestCode
        )
    }
}