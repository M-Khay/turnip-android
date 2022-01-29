package gg.turnip.streamer.camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.media.MediaRecorder
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import gg.turnip.streamer.utils.Log
import android.util.Size
import android.view.Surface
import android.view.TextureView
import android.view.WindowManager
import androidx.annotation.RequiresPermission
import gg.turnip.streamer.camera.ui.AutoFitTextureView
import gg.turnip.streamer.camera.ui.CompareSizesByArea
import gg.turnip.streamer.utils.PermissionHelper
import java.util.*
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit


class TurnipCameraManager(
    val context: Context,
    val textureView: AutoFitTextureView,
    val turnipCameraManagerStateListener: TurnipCameraManagerStateListener?,
    val bubbleView: Boolean = false
) {

    interface TurnipCameraManagerStateListener{
        fun onCameraAccessSuccessful()
        fun onCameraAccessFailed(exception: Exception)
    }
    private val TAG = TurnipCameraManager::class.java.name

    private var previewSurface: Surface? = null

    private var cameraRunning = false
    private var cameraDisconnected = false
    private var selectedCameraId: String? = null
    private var streamSurface: Surface? = null
    private var showCameraPreview: Boolean = false

    /**
     * [TextureView.SurfaceTextureListener] handles several lifecycle events on a
     * [TextureView].
     */
    private val surfaceTextureListener = object : TextureView.SurfaceTextureListener {

        @SuppressLint("MissingPermission")
        override fun onSurfaceTextureAvailable(texture: SurfaceTexture, width: Int, height: Int) {
            if (PermissionHelper.hasPermissionsGranted(context, listOf(Manifest.permission.CAMERA))) {
                openCamera(width, height)
            } else {
                Log.d(TAG,"Camera Permission not granted")
            }
        }

        override fun onSurfaceTextureSizeChanged(texture: SurfaceTexture, width: Int, height: Int) {
            configureTransform(width, height)
        }

        override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture) = true

        override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit

    }

    /**
     * A reference to the opened [android.hardware.camera2.CameraDevice].
     */
    private var cameraDevice: CameraDevice? = null

    /**
     * A reference to the current [android.hardware.camera2.CameraCaptureSession] for
     * preview.
     */
    private var captureSession: CameraCaptureSession? = null

    /**
     * The [android.util.Size] of camera preview.
     */
    private var previewSize: Size? = null

    /**
     * An additional thread for running tasks that shouldn't block the UI.
     */
    private var backgroundThread: HandlerThread? = null

    /**
     * A [Handler] for running tasks in the background.
     */
    private var backgroundHandler: Handler? = null

    private val mainHandler: Handler = Handler(context.mainLooper)

    /**
     * A [Semaphore] to prevent the app from exiting before closing the camera.
     */
    private val cameraOpenCloseLock = Semaphore(1)

    /**
     * [CaptureRequest.Builder] for the camera preview
     */
    private lateinit var previewRequestBuilder: CaptureRequest.Builder

    /**
     * Orientation of the camera sensor
     */
    private var sensorOrientation = 0

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private val availabilityCallback = object : CameraManager.AvailabilityCallback() {
        override fun onCameraUnavailable(cameraId: String) {
            Log.d(TAG, "onCameraUnavailable cameraId: $cameraId")
            super.onCameraUnavailable(cameraId)
        }

        override fun onCameraAccessPrioritiesChanged() {
            Log.d(TAG, "onCameraAccessPrioritiesChanged")
            super.onCameraAccessPrioritiesChanged()
        }

        @SuppressLint("MissingPermission")
        override fun onCameraAvailable(cameraId: String) {
            Log.d(TAG, "onCameraAvailable cameraId: $cameraId")
            super.onCameraAvailable(cameraId)
            selectedCameraId?.let {
                // we are not checking for cameraId to be same of selected cameraId cause when camera
                // app opens(showing back camera preview) then onCameraUnavailable for cameraId of front camera is not called
                // but preview is blacked out, so the hack is if any camera gets available try to open previous selected camera (Front)
                if (cameraDisconnected && bubbleView) {
                    try {
                        (context.getSystemService(Context.CAMERA_SERVICE) as CameraManager).openCamera(
                            it,
                            stateCallback,
                            backgroundHandler
                        )
                        Log.d(TAG, "onCameraAvailable reopening camera")
                    } catch (e: CameraAccessException) {
                        Log.e(TAG, "CameraAccessException: " + e.stackTrace)
                    }

//                stopCamera()
//                startCamera()
                }
            }
        }
    }

    /**
     * [CameraDevice.StateCallback] is called when [CameraDevice] changes its status.
     */
    private val stateCallback = object : CameraDevice.StateCallback() {

        override fun onOpened(cameraDevice: CameraDevice) {
            Log.d(TAG, "onOpened")
            cameraOpenCloseLock.release()
            this@TurnipCameraManager.cameraDevice = cameraDevice
            cameraRunning = true
            cameraDisconnected = false
            streamSurface?.let { streamCamera(it) } ?: startPreview()
            configureTransform(textureView.width, textureView.height)
        }

        override fun onDisconnected(cameraDevice: CameraDevice) {
            Log.d(TAG, "onDisconnected")
            cameraOpenCloseLock.release()
            cameraDisconnected = true && cameraRunning
            cameraRunning = false
            cameraDevice.close()
            this@TurnipCameraManager.cameraDevice = null
        }

        override fun onError(cameraDevice: CameraDevice, error: Int) {
            Log.d(TAG, "onError $error")
            cameraOpenCloseLock.release()
            cameraDevice.close()
            this@TurnipCameraManager.cameraDevice = null
//            activity?.finish()
        }
    }

    private fun attachTextureViewListener() {
        textureView.surfaceTextureListener = surfaceTextureListener
    }

    @SuppressLint("MissingPermission")
    fun startCamera() {
        if (PermissionHelper.hasPermissionsGranted(context, listOf(Manifest.permission.CAMERA))) {
            mainHandler.post {
                showCameraPreview = true
                startBackgroundThread()
                if (textureView.isAvailable) {
                    openCamera(textureView.width, textureView.height)
                } else {
                    attachTextureViewListener()
                }
            }
        } else {
            Log.d(TAG,"camera permission not granted")
        }
    }

    fun stopCamera() {
        showCameraPreview = false
        backgroundHandler?.post {
            closeCamera()
            stopBackgroundThread()
        }
    }

    fun closePreview() {
        closePreviewSession()
    }

    fun configurationChange() {
        configureTransform(textureView.width, textureView.height)
    }

    fun streamCamera(surface: Surface) {
        streamSurface = surface

        if (showCameraPreview) {
            closePreviewSession()
            try {
                cameraDevice?.let {
                    previewRequestBuilder = it.createCaptureRequest(CameraDevice.TEMPLATE_RECORD)
                }
            } catch (e: CameraAccessException) {
                Log.e(TAG, "CameraAccessException: " + e.stackTrace)
            }
            if (previewSurface == null) {
                val texture = textureView.surfaceTexture
                previewSize?.let { texture?.setDefaultBufferSize(it.width, it.height) }
                previewSurface = Surface(texture)
            }
            previewSurface?.let { try {
                bindSurfaceToCamera(listOf(it, surface))
            } catch (e: Exception) {
                Log.e(TAG, e.message!!)
            }
            }
        } else {
            startCamera()
        }
    }

    /**
     * Starts a background thread and its [Handler].
     */
    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground")
        backgroundThread?.start()
        backgroundHandler = backgroundThread?.looper?.let {
            Handler(it)
        }
    }

    /**
     * Stops the background thread and its [Handler].
     */
    private fun stopBackgroundThread() {
        backgroundThread?.quitSafely()
        try {
            backgroundThread?.join()
            backgroundThread = null
            backgroundHandler = null
        } catch (e: InterruptedException) {
            Log.e(TAG, e.toString())
        }
    }

    private fun getFrontCamera(manager: CameraManager): String? {
        manager.cameraIdList.forEach { cameraId ->
            val cameraCharacteristics: CameraCharacteristics =
                manager.getCameraCharacteristics(cameraId)
            if (cameraCharacteristics.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT)
                return cameraId
        }
        return null
    }

    /**
     * Call this method once you have permission to use camera
     * Tries to open a [CameraDevice]. The result is listened by [stateCallback].
     *
     * Lint suppression - permission is checked in [hasPermissionsGranted]
     */
    @RequiresPermission(Manifest.permission.CAMERA)
    private fun openCamera(width: Int, height: Int) {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        Log.d(TAG, "registering AvailabilityCallback")
        manager.registerAvailabilityCallback(
            availabilityCallback,
            backgroundHandler
        )
        try {
            if (!cameraOpenCloseLock.tryAcquire(2500, TimeUnit.MILLISECONDS)) {
                turnipCameraManagerStateListener?.onCameraAccessFailed(RuntimeException("Time out waiting to lock camera opening."))
            }
            getFrontCamera(manager)?.let { cameraId ->
                Log.d(TAG, "camera id: $cameraId")
                selectedCameraId = cameraId
                // Choose the sizes for camera preview and video recording
                val characteristics = manager.getCameraCharacteristics(cameraId)
                val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                    ?: throw RuntimeException("Cannot get available preview/video sizes")
                sensorOrientation =
                    characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
                val videoSize = chooseVideoSize(map.getOutputSizes(MediaRecorder::class.java))
                previewSize = chooseOptimalSize(
                    map.getOutputSizes(SurfaceTexture::class.java),
                    width, height, Size(textureView.width, textureView.height)
                )

                previewSize?.let {
                    if (context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                        Log.d(TAG, "Preview size: width: ${it.width}  height: ${it.height}")
                        textureView.setAspectRatio(it.width, it.height)
                    } else {
                        Log.d(TAG, "Preview size: width: ${it.height}  height: ${it.width}")
                        textureView.setAspectRatio(it.height, it.width)
                    }
                }

                configureTransform(width, height)
                manager.openCamera(cameraId, stateCallback, backgroundHandler)
            }
        } catch (e: CameraAccessException) {
            turnipCameraManagerStateListener?.onCameraAccessFailed(e)
            // TODO: add listener to update
            Log.e(TAG, "CameraAccessException: " + e.stackTrace)
            /*showToast("Cannot access the camera.")
            cameraActivity.finish()*/
        } catch (e: NullPointerException) {
            Log.e(TAG, "NullPointerException: " + e.stackTrace)
            turnipCameraManagerStateListener?.onCameraAccessFailed(e)

            // Currently an NPE is thrown when the Camera2API is used but not supported on the
            // device this code runs.
            //TODO: add listener to update
            /* ErrorDialog.newInstance(getString(R.string.camera_error))
                 .show(childFragmentManager, FRAGMENT_DIALOG)*/
        } catch (e: InterruptedException) {
            turnipCameraManagerStateListener?.onCameraAccessFailed(e)
            Log.e(TAG, "InterruptedException: " + e.stackTrace)
        }
    }

    private fun unregisterCallback() {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        manager.unregisterAvailabilityCallback(availabilityCallback)
    }

    /**
     * Close the [CameraDevice].
     */
    private fun closeCamera() {
        try {
            cameraOpenCloseLock.acquire()
            closePreviewSession()
            unregisterCallback()
            cameraDevice?.close()
            cameraDevice = null
            streamSurface = null
        } catch (e: InterruptedException) {
            throw RuntimeException("Interrupted while trying to lock camera closing.", e)
        } catch (e: CameraAccessException) {
            Log.e(TAG, "CameraAccessException: " + e.stackTrace)
        } finally {
            cameraOpenCloseLock.release()
        }
    }

    /**
     * Start the camera preview.
     */
    private fun startPreview() {
        if (cameraDevice == null || !textureView.isAvailable) return
        cameraDevice?.let {
            try {
                closePreviewSession()
                val texture = textureView.surfaceTexture
                previewSize?.let { texture?.setDefaultBufferSize(it.width, it.height) }
                previewRequestBuilder =
                    it.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)

                previewSurface = Surface(texture)
                previewSurface?.let { surface ->
                    bindSurfaceToCamera(listOf(surface))
                }
            } catch (e: CameraAccessException) {
                Log.e(TAG, "CameraAccessException: " + e.stackTrace)
            }
        }
    }

    private fun bindSurfaceToCamera(surfaceList: List<Surface>) {
        surfaceList.forEach {
            previewRequestBuilder.addTarget(it)
        }
        cameraDevice?.createCaptureSession(surfaceList,
            object : CameraCaptureSession.StateCallback() {

                override fun onConfigured(session: CameraCaptureSession) {
                    captureSession = session
                    updatePreview()
                }

                override fun onConfigureFailed(session: CameraCaptureSession) {
                    Log.e(TAG, "capturesession failed")
                    //TODO: add listener
//                        if (activity != null) showToast("Failed")
                }
            }, backgroundHandler
        )

    }

    /**
     * Update the camera preview. [startPreview] needs to be called in advance.
     */
    private fun updatePreview() {
        if (cameraDevice == null) return

        try {
            setUpCaptureRequestBuilder(previewRequestBuilder)
            captureSession?.setRepeatingRequest(
                previewRequestBuilder.build(),
                null, backgroundHandler
            )
        } catch (e: CameraAccessException) {
            Log.e(TAG, "CameraAccessException: " + e.stackTrace)
        } catch (e: IllegalStateException) {
            Log.e(TAG, "CameraAccessException: " + e.stackTrace);
        }

    }

    private fun setUpCaptureRequestBuilder(builder: CaptureRequest.Builder?) {
        builder?.set(CaptureRequest.CONTROL_MODE, CameraMetadata.CONTROL_MODE_AUTO)
    }

    /**
     * Configures the necessary [android.graphics.Matrix] transformation to `textureView`.
     * This method should not to be called until the camera preview size is determined in
     * openCamera, or until the size of `textureView` is fixed.
     *
     * @param viewWidth  The width of `textureView`
     * @param viewHeight The height of `textureView`
     */
    private fun configureTransform(viewWidth: Int, viewHeight: Int) {
        previewSize?.let {
            val rotation = windowManager.defaultDisplay.rotation
            val matrix = Matrix()
            val viewRect = RectF(0f, 0f, viewWidth.toFloat(), viewHeight.toFloat())
            val bufferRect = RectF(0f, 0f, it.height.toFloat(), it.width.toFloat())
            val centerX = viewRect.centerX()
            val centerY = viewRect.centerY()

            if (Surface.ROTATION_90 == rotation || Surface.ROTATION_270 == rotation) {
                bufferRect.offset(centerX - bufferRect.centerX(), centerY - bufferRect.centerY())
                matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL)
                val scale = Math.max(
                    viewHeight.toFloat() / it.height,
                    viewWidth.toFloat() / it.width
                )
                with(matrix) {
                    postScale(scale, scale, centerX, centerY)
                    postRotate((90 * (rotation - 2)).toFloat(), centerX, centerY)
                }
            }
            mainHandler.post { textureView.setTransform(matrix) }
        }
    }

    private fun closePreviewSession() {
        captureSession?.close()
        captureSession = null
    }

    /**
     * In this sample, we choose a video size with 3x4 aspect ratio. Also, we don't use sizes
     * larger than 1080p, since MediaRecorder cannot handle such a high-resolution video.
     *
     * @param choices The list of available sizes
     * @return The video size
     */
    private fun chooseVideoSize(choices: Array<Size>) = choices.firstOrNull {
        it.width == it.height * 4 / 3 && it.width <= 1080
    } ?: choices[choices.size - 1]

    /**
     * Given [choices] of [Size]s supported by a camera, chooses the smallest one whose
     * width and height are at least as large as the respective requested values, and whose aspect
     * ratio matches with the specified value.
     *
     * @param choices     The list of sizes that the camera supports for the intended output class
     * @param width       The minimum desired width
     * @param height      The minimum desired height
     * @param aspectRatio The aspect ratio
     * @return The optimal [Size], or an arbitrary one if none were big enough
     */
    private fun chooseOptimalSize(
        choices: Array<Size>,
        width: Int,
        height: Int,
        aspectRatio: Size
    ): Size {

        // Collect the supported resolutions that are at least as big as the preview Surface
        val w = aspectRatio.width
        val h = aspectRatio.height
        val bigEnough = choices.filter {
            it.height == it.width * h / w && it.width >= width && it.height >= height
        }

        // Pick the smallest of those, assuming we found any
        return if (bigEnough.isNotEmpty()) {
            Collections.min(bigEnough, CompareSizesByArea())
        } else {
            choices[0]
        }
    }
}