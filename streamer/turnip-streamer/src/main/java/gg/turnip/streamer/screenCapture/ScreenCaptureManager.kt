package gg.turnip.streamer.screenCapture

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.view.Surface
import androidx.fragment.app.Fragment
import gg.turnip.streamer.StreamerNavHostFragment.Companion.STARTING_ACTIVITY
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.service.StreamService.Companion.EXTRA_RESULT_CODE
import kotlin.math.max

/**
 * Uses MediaProjection api to create Virtual Display
 * if surface need to be passed then use #capture method
 * if surface is require from VirtualDisplay then user #prepareSurface method
 */
class ScreenCaptureManager(
    val mediaProjection: MediaProjection,
    private val dimension: ProjectionDimensions,
    private val listener: ScreenCaptureListener? = null
) {
    data class ProjectionDimensions(val width: Int, val height: Int, val density: Int)

    private var width = dimension.width
    private var height = dimension.height
    private var density = dimension.density
    private var vDisplay:VirtualDisplay? = null

    init {
        //Calculate Screen dimensions
        var scale = if (width > height) {
            val scale_x: Float = width / 1920f
            val scale_y: Float = height / 1080f
            max(scale_x, scale_y)
        } else {
            val scale_x: Float = width / 1080f
            val scale_y: Float = height / 1920f
            max(scale_x, scale_y)
        }
        width = (width / scale).toInt()
        height = (height / scale).toInt()
    }
    
    val mediaProjectionCallback = object  : MediaProjection.Callback() {
        override fun onStop() {
            super.onStop()
        }

        override fun onCapturedContentVisibilityChanged(isVisible: Boolean) {
            super.onCapturedContentVisibilityChanged(isVisible)
        }
    }

    /**
     * Display the content on the provided Surface
     */
    fun capture(
        surface: Surface,
        streamWidth: Int,
        streamHeight: Int,
        handler: Handler? = null,
        callback: VirtualDisplay.Callback? = null
    ) {
        mediaProjection.registerCallback(mediaProjectionCallback, null)
        vDisplay = mediaProjection.createVirtualDisplay(
            "Capturing Display",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            surface, callback, handler
        )

        vDisplay?.resize(streamWidth, streamHeight, density)
        listener?.captureStarted()
    }

    fun changeOutputSurface(surface: Surface) {
        vDisplay?.surface = surface
    }

    fun freeOutputSurface() {
        vDisplay?.surface = null
    }

    /**
     * Create the Virtual Display and return Surface associated to it
     */
    fun prepareSurface(handler: Handler? = null, callback: VirtualDisplay.Callback?) {
        mediaProjection.createVirtualDisplay(
            "Capturing Display",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            null, callback, handler
        ).surface

        listener?.captureStarted()
    }

    fun stopCapture() {
        mediaProjection.unregisterCallback(mediaProjectionCallback)

        mediaProjection.stop()
        listener?.captureStopped()
    }

    enum class ScreenCaptureStatusBroadcast(val action: String) {
        ACTION_CAPTURE_STARTED("gg.turnip.android.ACTION_CAPTURE_STARTED"),
        ACTION_CAPTURE_STOPPED("gg.turnip.android.ACTION_CAPTURE_STOPPED")
    }

    companion object {
        fun requestPermission(fragment: Fragment, requestCode: Int) {
            val manager =
                fragment.requireContext().getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val permissionIntent = manager.createScreenCaptureIntent()
            fragment.startActivityForResult(permissionIntent, requestCode)
        }

        fun startService(context: Context, resultCode: Int, data: Intent?) =
            context.startService(Intent(context, StreamService::class.java).apply {
                action = StreamService.Action.START_CAPTURE.name
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtras(data ?: Intent())
            })

        fun stopService(context: Context) =
            context.startService(Intent(context, StreamService::class.java).apply {
                action = StreamService.Action.STOP_CAPTURE.name
            })

        fun stopServiceBeforeLive(context: Context, classType: Class<Activity>) {
            val intent = Intent(context, StreamService::class.java).apply {
                action = StreamService.Action.STOP_CAPTURE_BEFORE_LIVE.name
                putExtra(STARTING_ACTIVITY, classType)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    interface ScreenCaptureListener {
        fun captureStarted()
        fun captureStopped()
    }

}