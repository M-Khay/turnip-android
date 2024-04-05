package com.example.turnip_media_creator.view.fragment

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.database.Cursor
import android.graphics.ImageFormat
import android.graphics.SurfaceTexture
import android.hardware.camera2.*
import android.media.AudioManager
import android.media.Image
import android.media.ImageReader
import android.media.MediaActionSound
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.view.*
import androidx.camera.core.CameraSelector
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.databinding.FragmentCameraCaptureBinding
import com.example.turnip_media_creator.util.AnalyticsEvents
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.activity.ZAPPING_USER_IMAGE
import com.example.turnip_media_creator.view.activity.ZAPPING_USER_NAME
import com.example.turnip_media_creator.view.imagesearch.ImageSearchBottomsheetFragment
import com.turnipstyle.UiUtil
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.permission.util.PermissionsUtil
import java.io.*
import java.lang.Long
import java.nio.ByteBuffer
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.Array
import kotlin.Boolean
import kotlin.ByteArray
import kotlin.Comparator
import kotlin.Exception
import kotlin.IllegalStateException
import kotlin.Int
import kotlin.RuntimeException
import kotlin.String
import kotlin.Throws
import kotlin.apply
import kotlin.arrayOf
import kotlin.isInitialized
import kotlin.let

class CameraCaptureFragment : Fragment() {

    lateinit var mBinding: FragmentCameraCaptureBinding

    lateinit var outputDirectory: File
    private lateinit var cameraExecutor: ExecutorService
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_BACK

    private var cameraId: String? = null
    protected var cameraDevice: CameraDevice? = null
    protected var cameraCaptureSessions: CameraCaptureSession? = null
    protected var captureRequestBuilder: CaptureRequest.Builder? = null
    private var imageDimension: Size? = null
    private var imageReader: ImageReader? = null
    private var mBackgroundHandler: Handler? = null
    private var mBackgroundThread: HandlerThread? = null
    private var file: File? = null
    private val REQUEST_CAMERA_PERMISSION = 200
    var overlaySelected: CategoryCoverDetails? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initImagePicker()
        cameraExecutor = Executors.newSingleThreadExecutor()

        outputDirectory = setUpOutputDirectory()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding =
            DataBindingUtil.inflate(inflater, R.layout.fragment_camera_capture, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding.textureView.surfaceTextureListener = textureListener
        initView()
    }

    private fun initView() {

        mBinding.closeButton.setOnClickListener {
            requireActivity().finish()
        }

        mBinding.cameraCaptureButton.clickWithDebounce {
            Log.d(MediaCreatorActivity.TAG, "initView: ")
            mBinding.cameraCaptureButton.setBackgroundResource(R.drawable.imgly_button_shutter_animation_frame_00005)
            takePicture()
        }

        mBinding.rotateCamera.setOnClickListener {
            flipCamera()
        }

        mBinding.imageSearch.setOnClickListener {
            MediaCreatorEventLogger(requireContext()).trackClickEvent(
                page_type,
                AnalyticsEvents.TRACK_CLICK_IMAGE_WEB_SEARCH
            )
            ImageSearchBottomsheetFragment.newInstance().show(parentFragmentManager, "imageSearch")
        }

        mBinding.flashIcon.setOnClickListener {
            captureRequestBuilder?.let {
                mBinding.flashIcon.isActivated = mBinding.flashIcon.isActivated.not()
//
//                if (flash_icon.isActivated) {
//                    captureRequestBuilder?.set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_SINGLE)
//                    captureRequestBuilder?.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON);
//                } else {
//                    captureRequestBuilder?.set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_OFF)
//                    captureRequestBuilder?.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_OFF);
//                }
//
//                cameraCaptureSessions?.setRepeatingRequest(captureRequestBuilder!!.build(),
//                    captureListener, null)
            }

        }

        mBinding.galleryIcon.clickWithDebounce {
            MediaCreatorEventLogger(requireContext()).trackClickEvent(page_type,AnalyticsEvents.TRACK_CLICK_GALLERY)
            imagePickerLauncher?.launch(
                ImagePickerConfig {
                    theme = R.style.ImageSelectorTheme
                    mode = ImagePickerMode.SINGLE
                    returnMode =
                        ReturnMode.NONE // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
                    isFolderMode = true // set folder mode (false by default)
                    folderTitle = "Folder" // folder selection title
                    imageTitle = "Tap to select" // image selection title
                    doneButtonText = "DONE"
                    isShowCamera = false
                    isIncludeVideo = false
                    // done button text
                }
            )
        }


    }

    fun setupYouAreZappingView() {
        val zappingUser = requireActivity().intent.getStringExtra(ZAPPING_USER_NAME)
        val zappingUserImage = requireActivity().intent.getStringExtra(ZAPPING_USER_IMAGE)

        mBinding.zappingSecretly.visibility = View.GONE
        Glide.with(requireContext()).load(AuthPrefsUtil.getPrimaryClubIcon())
            .transform(CircleCrop()).into(mBinding.zapperProfileMine)
        if (zappingUser.isNullOrEmpty()) {
            UiUtil.setBoldTextToTextView(
                "You",
                context?.resources?.getString(R.string.user_zapping_with_emoji)?:"are zapping 💥",
                mBinding.zapActionVerb
            )
            mBinding.zapperProfileOthers.visibility = View.GONE
            mBinding.zapperProfileOthersName.visibility = View.GONE
            if (overlaySelected != null) {
                val overlayVerb = overlaySelected?.presentVerb
                if (overlayVerb.isNullOrEmpty().not()) {
                    UiUtil.setBoldTextToTextView(
                        "You",
                        "are $overlayVerb",
                        mBinding.zapActionVerb
                    )
                }
                if (overlaySelected?.anonymous == true) {
                    mBinding.zappingSecretly.visibility = View.VISIBLE
                } else {
                    mBinding.zappingSecretly.visibility = View.GONE
                }
            }

        } else {
            UiUtil.setBoldTextToTextView(
                "You",
                context?.resources?.getString(R.string.user_zapping_without_emoji)?:"are zapping",
                mBinding.zapActionVerb
            )
            mBinding.zapperProfileOthers.visibility = View.VISIBLE
            mBinding.zapperProfileOthersName.visibility = View.VISIBLE
            Glide.with(requireContext()).load(zappingUserImage).transform(CircleCrop())
                .into(mBinding.zapperProfileOthers)
            UiUtil.setBoldTextToTextView(
                zappingUser,
                "",
                mBinding.zapperProfileOthersName
            )
            if (overlaySelected != null && overlaySelected?.anonymous == true
            ) {
                mBinding.zappingSecretly.visibility = View.VISIBLE
            } else {
                mBinding.zappingSecretly.visibility = View.GONE
            }
        }
    }

    // creates a folder inside internal storage
    private fun setUpOutputDirectory(): File {
        val mediaDir = requireActivity().externalMediaDirs.firstOrNull()?.let {
            File(it, resources.getString(R.string.app_name)).apply { mkdirs() }
        }
        return if (mediaDir != null && mediaDir.exists())
            mediaDir else requireActivity().filesDir
    }

    override fun onResume() {
        super.onResume()
        setGalleryIcon()
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(page_type)
        startBackgroundThread()
        if (mBinding.textureView.isAvailable) {
            openCamera(mBinding.textureView.width, mBinding.textureView.height)
        } else {
            mBinding.textureView.surfaceTextureListener = textureListener
        }
        mBinding.cameraCaptureButton.setBackgroundResource(R.drawable.camera_icon)
        updateSelectedCoverView()

    }

    private fun updateSelectedCoverView() {
        if (this::mBinding.isInitialized.not()) {
            return
        }
        if (overlaySelected == null) {
            mBinding.coverSelected.visibility = View.GONE
        } else {
            mBinding.coverSelected.visibility = View.VISIBLE
            Glide.with(requireContext()).load(overlaySelected!!.url).into(mBinding.coverSelected)
        }
        mBinding.cameraCaptureButton.setBackgroundResource(R.drawable.camera_icon)
        setupYouAreZappingView()
    }

    companion object {
        const val page_type = "camera_creation_page"
    }

    override fun onPause() {
        Log.e(MediaCreatorActivity.TAG, "onPause")
        //closeCamera();
        stopBackgroundThread()
        cameraDevice?.close()
        super.onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        closeCamera()
    }

    private fun initImagePicker() {
        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                (requireActivity() as MediaCreatorActivity).onCameraImageSelected(
                    it[0].uri,
                    "",
                    "gallery",
                    null
                )
            }
        }
    }

    private var textureListener: TextureView.SurfaceTextureListener =
        object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(
                surface: SurfaceTexture,
                width: Int,
                height: Int
            ) {
                openCamera(width, height)
            }

            override fun onSurfaceTextureSizeChanged(
                surface: SurfaceTexture,
                width: Int,
                height: Int
            ) {
            }

            override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                return false
            }

            override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {
            }
        }

    private val stateCallback: CameraDevice.StateCallback = object : CameraDevice.StateCallback() {
        override fun onOpened(camera: CameraDevice) {
            //This is called when the camera is open
            Log.e(MediaCreatorActivity.TAG, "onOpened")
            cameraDevice = camera
            createCameraPreview()
        }

        override fun onDisconnected(camera: CameraDevice) {
            cameraDevice?.close()
        }

        override fun onError(camera: CameraDevice, error: Int) {
            cameraDevice?.close()
            cameraDevice = null
        }

    }

    private fun startBackgroundThread() {
        mBackgroundThread = HandlerThread("Camera Background")
        mBackgroundThread!!.start()
        mBackgroundHandler = Handler(mBackgroundThread!!.looper)
    }

    private fun stopBackgroundThread() {
        mBackgroundThread!!.quitSafely()
        try {
            mBackgroundThread!!.join()
            mBackgroundThread = null
            mBackgroundHandler = null
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
    }

    fun takePicture() {
        if (null == cameraDevice) {
            Log.e(MediaCreatorActivity.TAG, "cameraDevice is null")
            return
        }
        MediaCreatorEventLogger(requireContext()).trackClickEvent(
            page_type,
            AnalyticsEvents.TRACK_CLICK_CAMERA
        )
        playShutterSound()
        try {

            val outputSurfaces: MutableList<Surface> = ArrayList(2)
            outputSurfaces.add(imageReader!!.surface)
            outputSurfaces.add(Surface(mBinding.textureView.surfaceTexture))
            captureBuilder =
                cameraDevice!!.createCaptureRequest(getCameraTemplate())

            captureBuilder.addTarget(imageReader!!.surface)

            captureBuilder[CaptureRequest.CONTROL_MODE] = CameraMetadata.CONTROL_MODE_AUTO

            if (mBinding.flashIcon.isActivated) {
                captureBuilder.set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_TORCH)
                captureBuilder.set(
                    CaptureRequest.CONTROL_AE_MODE,
                    CaptureRequest.CONTROL_AF_MODE_AUTO
                );
            } else {
                captureBuilder.set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_OFF)
                //captureBuilder.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.Aemo)
            }

            captureBuilder[CaptureRequest.JPEG_ORIENTATION] = getRotation()
            file = File(outputDirectory.path + File.separator + "new_zap.jpg")
            imageReader?.setOnImageAvailableListener(readerListener, mBackgroundHandler)

            cameraDevice!!.createCaptureSession(
                outputSurfaces,
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        try {
                            captureSession = session
                            session.capture(
                                captureBuilder.build(),
                                captureListener,
                                mBackgroundHandler
                            )

                            //captureBuilder.set(CaptureRequest.FLASH_MODE, CaptureRequest.FLASH_MODE_OFF)
                        } catch (e: CameraAccessException) {
                            e.printStackTrace()
                        }
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {

                    }

                },
                mBackgroundHandler
            )
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }


    val readerListener: ImageReader.OnImageAvailableListener =
        object : ImageReader.OnImageAvailableListener {
            override fun onImageAvailable(reader: ImageReader) {
                var image: Image? = null
                try {
                    image = reader.acquireLatestImage()
                    val buffer: ByteBuffer = image.getPlanes().get(0).getBuffer()
                    val bytes = ByteArray(buffer.capacity())
                    buffer.get(bytes)
                    save(bytes)
                    (requireActivity() as MediaCreatorActivity).onCameraImageSelected(
                        file!!.toUri(),
                        "",
                        "camera",
                        null
                    )
                    turnOffFlashLight()
                } catch (e: FileNotFoundException) {
                    e.printStackTrace()
                } catch (e: IOException) {
                    e.printStackTrace()
                } finally {
                    image?.close()
                }
            }

            @Throws(IOException::class)
            private fun save(bytes: ByteArray) {
                var output: OutputStream? = null
                try {
                    output = FileOutputStream(file)
                    output.write(bytes)
                } finally {
                    if (null != output) {
                        output.close()
                    }
                }
            }
        }

    val captureListener: CameraCaptureSession.CaptureCallback = object :
        CameraCaptureSession.CaptureCallback() {

        override fun onCaptureCompleted(
            session: CameraCaptureSession,
            request: CaptureRequest,
            result: TotalCaptureResult
        ) {
            super.onCaptureCompleted(session, request, result)
        }
    }

    lateinit var captureBuilder: CaptureRequest.Builder
    lateinit var captureSession: CameraCaptureSession

    private fun getRotation(): Int {
        return if (mCameraLensFacingDirection == CameraSelector.LENS_FACING_BACK) {
            90
        } else {
            270
        }
    }

    fun createCameraPreview() {
        try {
            val texture = mBinding.textureView.surfaceTexture!!
            texture.setDefaultBufferSize(imageDimension!!.width, imageDimension!!.height)
            val surface = Surface(texture)
            captureRequestBuilder =
                cameraDevice!!.createCaptureRequest(getCameraTemplate())
            captureRequestBuilder!!.addTarget(surface)

            captureRequestBuilder!![CaptureRequest.CONTROL_MODE] = CameraMetadata.CONTROL_MODE_AUTO

            cameraDevice!!.createCaptureSession(
                Arrays.asList(surface),
                object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(cameraCaptureSession: CameraCaptureSession) {
                        //The camera is already closed
                        if (null == cameraDevice) {
                            return
                        }
                        // When the session is ready, we start displaying the preview.
                        cameraCaptureSessions = cameraCaptureSession
                        updatePreview()
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {
                    }

                },
                null
            )
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        } catch (e: java.lang.NullPointerException) {
            e.printStackTrace()
        }
    }

    private fun getCameraTemplate() = CameraDevice.TEMPLATE_PREVIEW

    fun updatePreview() {
        if (null == cameraDevice) {
            Log.e(MediaCreatorActivity.TAG, "updatePreview error, return")
            return
        }
        captureRequestBuilder!!.set(
            CaptureRequest.CONTROL_MODE,
            CameraMetadata.CONTROL_MODE_AUTO
        )
        try {
            cameraCaptureSessions!!.setRepeatingRequest(
                captureRequestBuilder!!.build(),
                null,
                mBackgroundHandler
            )
        } catch (e: Exception) {
            e.printStackTrace()
        } catch (e : IllegalStateException){
            e.printStackTrace()
        }

    }

    private fun openCamera(width: Int, height: Int) {
        mBinding.flashIcon.isActivated = false
        val manager = requireActivity().getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            val cameraIds: Array<String> = manager.cameraIdList
            for (id in cameraIds) {
                val cameraCharacteristics = manager.getCameraCharacteristics(id)
                //If we want to choose the rear facing camera instead of the front facing one

                val facing: Int? = cameraCharacteristics.get(CameraCharacteristics.LENS_FACING)
                if (facing != null && facing !== mCameraLensFacingDirection) {
                    continue
                }

                //new
                val map =
                    cameraCharacteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
                        ?: throw RuntimeException("Cannot get available preview sizes")

                val previewSize = chooseOptimalSize(
                    map.getOutputSizes(SurfaceTexture::class.java),
                    width, height, Size(mBinding.textureView.width, mBinding.textureView.height)
                )


                previewSize.let {
                    if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                        Log.d(
                            MediaCreatorActivity.TAG,
                            "Preview size: width: ${it.width}  height: ${it.height}"
                        )
                        mBinding.textureView.setAspectRatio(it.width, it.height)
                    } else {
                        Log.d(
                            MediaCreatorActivity.TAG,
                            "Preview size: width: ${it.height}  height: ${it.width}"
                        )
                        mBinding.textureView.setAspectRatio(it.height, it.width)
                    }
                }

                imageDimension = Size(previewSize.width, previewSize.height)
                imageReader = ImageReader.newInstance(
                    previewSize.width,
                    previewSize.height,
                    ImageFormat.JPEG,
                    1
                )
                imageReader!!.setOnImageAvailableListener(readerListener, mBackgroundHandler)
                cameraId = id
            }

            var permissionsGranted = true;
            PermissionsUtil.getCameraStoragePermissions().forEach {
                    permissionsGranted = permissionsGranted && ActivityCompat.checkSelfPermission(
                        requireContext(),
                        it) == PackageManager.PERMISSION_GRANTED
            }

            // Add permission for camera and let user grant the permission
            if (permissionsGranted.not()
            ) {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    PermissionsUtil.getCameraStoragePermissions().toTypedArray(),
                    REQUEST_CAMERA_PERMISSION
                )
                return
            }
            manager.openCamera(cameraId!!, stateCallback, null)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
        Log.e(MediaCreatorActivity.TAG, "openCamera X")
    }

    private fun closeCamera() {
        if (null != cameraDevice) {
            cameraDevice!!.close()
            cameraDevice = null
        }
        if (null != imageReader) {
            imageReader!!.close()
            imageReader = null
        }
    }

    private fun flipCamera() {
        if (mCameraLensFacingDirection == CameraCharacteristics.LENS_FACING_BACK) {
            mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_FRONT;
        } else if (mCameraLensFacingDirection == CameraCharacteristics.LENS_FACING_FRONT) {
            mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_BACK;
        }
        closeCamera()
        openCamera(mBinding.textureView.width, mBinding.textureView.height)
    }

    private fun setGalleryIcon() {
        val uriExternal: Uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.ImageColumns._ID,
            MediaStore.Images.Media._ID,
            MediaStore.Images.ImageColumns.DATE_ADDED,
            MediaStore.Images.ImageColumns.MIME_TYPE
        )
        val cursor: Cursor = requireContext().contentResolver.query(
            uriExternal, projection, null,
            null, MediaStore.Images.ImageColumns.DATE_ADDED + " DESC"
        )!!

        Log.i("Cursor Last", cursor.moveToLast().toString())
        if (cursor.moveToFirst()) {
            val columnIndexID = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val imageId: kotlin.Long = cursor.getLong(columnIndexID)
            val imageURI = Uri.withAppendedPath(uriExternal, "" + imageId)

            val radius = UiUtil.dpToPx(16f,requireContext())
            Glide.with(requireContext())
                .load(imageURI)
                .transform(CenterCrop(), RoundedCorners(radius))
                .into(mBinding.galleryIcon)

            Glide.with(requireContext())
                .load(R.drawable.white_boundary_rectangle)
                .transform(RoundedCorners(radius))
                .into(mBinding.galleryStroke)
        }

        cursor.close()
    }

    fun turnOffFlashLight() {
        try {
            captureBuilder.set(CaptureRequest.FLASH_MODE, CameraMetadata.FLASH_MODE_OFF)
            captureSession.setRepeatingRequest(captureBuilder.build(), null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playShutterSound() {
        val audio = requireActivity().getSystemService(Context.AUDIO_SERVICE) as AudioManager
        when (audio.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> {
                val sound = MediaActionSound()
                sound.play(MediaActionSound.SHUTTER_CLICK)
            }
            AudioManager.RINGER_MODE_SILENT -> {}
            AudioManager.RINGER_MODE_VIBRATE -> {}
        }
    }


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
        if (bigEnough.isNotEmpty()) {
            return Collections.min(bigEnough, CompareSizesByArea())
        }
        val matchRatio = choices.filter {
            it.width == it.height * h / w && it.width >= width
        }

        if (matchRatio.isNotEmpty()) {
            return matchRatio[0]
        } else {
            return choices[1]
        }
    }

    fun onCoverSelected(asset: CategoryCoverDetails?) {
        overlaySelected = asset
        updateSelectedCoverView()
    }

    fun startAsFrontCamera() {
        mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_FRONT;
    }

    class CompareSizesByArea : Comparator<Size> {

        override fun compare(lhs: Size, rhs: Size) =
            Long.signum(lhs.width.toLong() * lhs.height - rhs.width.toLong() * rhs.height)
    }


}