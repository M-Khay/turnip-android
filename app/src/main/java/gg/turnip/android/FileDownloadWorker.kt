package gg.turnip.android

import android.app.NotificationChannel
import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class FileDownloadWorker(context: Context, workerParams: WorkerParameters)  : Worker(context, workerParams) {
    override fun doWork(): Result {
        TODO("Not yet implemented")
        return Result.success()
    }


//    private fun displayNotification() {
//        val channel = NotificationChannel(
//            CHANNEL_NAME,
//            CHANNEL_NAME,
//            NotificationManager.IMPORTANCE_DEFAULT
//        )
//        channel.enableVibration(false)
//        notificationManager.createNotificationChannel(channel)
//
//        val notificationBuilder =
//            NotificationCompat.Builder(applicationContext, CHANNEL_NAME)
//
//
//        notificationBuilder
//            .setContentTitle(CHANNEL_DESC)
//            .setSmallIcon(R.drawable.ic_launcher_background)
//
//        notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
//    }
}