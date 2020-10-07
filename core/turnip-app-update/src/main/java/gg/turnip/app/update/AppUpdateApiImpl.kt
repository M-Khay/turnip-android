package gg.turnip.app.update

import android.app.Activity
import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

class AppUpdateApiImpl(context: Context) : AppUpdateApi {
    private val appUpdateManager = AppUpdateManagerFactory.create(context)

    private var flexibleUpdateListener: InstallStateUpdatedListener? = null
    private var versionCode: Int = 0

    /*override fun checkOrResumeForImmediateUpdate(
        activity: Activity,
        requestCode: Int,
        callback: (state: DownloadState, updateType: Int?) -> Unit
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
    }*/

    override fun checkForUpdate(
        activity: Activity,
        requestCode: Int,
        cancelVersionCode: Int,
        callback: (state: DownloadState, updateType: UpdateType) -> Unit
    ) {
        // Checks that the platform will allow the specified type of update.
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            getUpdateType(appUpdateInfo.updatePriority())?.let { type ->

                if (appUpdateInfo.updateAvailability()
                    == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
                    && type == AppUpdateType.IMMEDIATE
                ) {
                    // If an in-app update is already running, resume the update.
                    appUpdateManager.startUpdateFlowForResult(
                        appUpdateInfo,
                        type,
                        activity,
                        requestCode
                    )
                } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    && appUpdateInfo.isUpdateTypeAllowed(type)
                ) {
                    versionCode = appUpdateInfo.availableVersionCode()
                    if (versionCode > cancelVersionCode || type == AppUpdateType.IMMEDIATE) {
                        // Request the update.
                        requestUpdate(activity, appUpdateInfo, requestCode, type)
                        callback.invoke(
                            getStatus(appUpdateInfo.installStatus()),
                            getCallbackUpdateType(type)
                        )
                    }
                } else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                    callback(
                        DownloadState.DOWNLOADED,
                        getCallbackUpdateType(type)
                    )
                }

                if (type == AppUpdateType.FLEXIBLE) {
                    flexibleUpdateListener = InstallStateUpdatedListener { installState ->
                        if (installState.installStatus() == InstallStatus.DOWNLOADED) {
                            // After the update is downloaded, show a notification
                            // and request user confirmation to restart the app.
                            callback(
                                DownloadState.DOWNLOADED,
                                getCallbackUpdateType(type)
                            )
                        }
                    }
                    flexibleUpdateListener?.let {
                        appUpdateManager.registerListener(it)
                    }
                }
            }
        }
    }

    private fun getStatus(state: Int): DownloadState = when (state) {
        InstallStatus.CANCELED -> DownloadState.CANCELED
        InstallStatus.DOWNLOADED -> DownloadState.DOWNLOADED
        InstallStatus.DOWNLOADING -> DownloadState.DOWNLOADING
        InstallStatus.FAILED -> DownloadState.FAILED
        InstallStatus.INSTALLED -> DownloadState.INSTALLED
        InstallStatus.INSTALLING -> DownloadState.INSTALLING
        InstallStatus.PENDING -> DownloadState.PENDING
        else -> DownloadState.UNKNOWN
    }

    private fun getUpdateType(priority: Int): Int? = when (priority) {
        in 1..4 -> AppUpdateType.FLEXIBLE
        5 -> AppUpdateType.IMMEDIATE
        else -> null
    }

    private fun getCallbackUpdateType(type:Int ?) :  UpdateType = when(type) {
        AppUpdateType.FLEXIBLE -> UpdateType.NON_BLOCKING
        AppUpdateType.IMMEDIATE -> UpdateType.BLOCKING
        else -> UpdateType.APP_STORE
    }


   /* override fun checkForFlexibleUpdate(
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
            } else if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                callback(DownloadState.DOWNLOADED)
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
*/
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
        callback: (state: DownloadState, updateType: UpdateType) -> Unit,
        cancelCallback: (versionCode: Int) -> Unit
    ) {
        when (activityResultCode) {
            Activity.RESULT_OK -> {
            }
            Activity.RESULT_CANCELED -> {
                cancelCallback(versionCode)
            }
            ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                checkForUpdate(activity, requestCode, 0, callback)
            }
        }
    }

    private fun requestUpdate(
        activity: Activity,
        appUpdateInfo: AppUpdateInfo,
        requestCode: Int,
        @AppUpdateType updateType: Int
    ) {

        appUpdateManager.startUpdateFlowForResult(
            appUpdateInfo,
            updateType,
            activity,
            requestCode
        )
    }
}