package gg.turnip.app.update

import android.app.Activity
import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability

class AppUpdateApiImpl(context: Context) : AppUpdateApi {
    private val appUpdateManager = AppUpdateManagerFactory.create(context)

    private var flexibleUpdateListener: InstallStateUpdatedListener? = null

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
                    requestUpdate(activity, appUpdateInfo, requestCode, AppUpdateType.IMMEDIATE)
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
                requestUpdate(activity, appUpdateInfo, requestCode, AppUpdateType.IMMEDIATE)
                priority.invoke(appUpdateInfo.updatePriority())
            }
        }
    }

    override fun checkForFlexibleUpdate(
        activity: Activity,
        requestCode: Int,
        callback: (state: DownloadState) -> Unit
    ) {
        // Checks that the platform will allow the specified type of update.
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                // For a flexible update, use AppUpdateType.FLEXIBLE
                && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                // Request the update.
                requestUpdate(activity, appUpdateInfo, requestCode, AppUpdateType.FLEXIBLE)
            }
        }

        flexibleUpdateListener = InstallStateUpdatedListener { installState ->
            if (installState.installStatus() == com.google.android.play.core.install.model.InstallStatus.DOWNLOADED) {
                // After the update is downloaded, show a notification
                // and request user confirmation to restart the app.
                callback(DownloadState.DOWNLOADED)
            }
        }
        flexibleUpdateListener?.let {
            appUpdateManager.registerListener(it)
        }
    }

    override fun unRegisterFlexibleUpdateListener() {
        flexibleUpdateListener?.let {
            appUpdateManager.unregisterListener(it)
        }
    }

    override fun restartApp() {
        appUpdateManager.completeUpdate()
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

    private fun requestUpdate(activity: Activity, appUpdateInfo: AppUpdateInfo, requestCode: Int, @AppUpdateType updateType: Int) {

        appUpdateManager.startUpdateFlowForResult(
            appUpdateInfo,
            updateType,
            activity,
            requestCode
        )
    }
}