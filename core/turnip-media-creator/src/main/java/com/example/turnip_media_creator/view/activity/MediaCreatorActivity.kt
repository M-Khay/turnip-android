package com.example.turnip_media_creator.view.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.database.Cursor
import android.graphics.*
import android.hardware.camera2.*
import android.media.*
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture.*
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.*
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.AssetUtil.configureOverlay
import com.example.turnip_media_creator.view.AssetUtil.getOverlayForCustomType
import com.example.turnip_media_creator.view.SmartStickerForTagging
import com.example.turnip_media_creator.view.fragment.NoTagsWarningDialog
import com.example.turnip_media_creator.view.fragment.TurnipCustomStickersFragment
import com.example.turnip_media_creator.view.getFonts
import com.example.turnip_media_creator.view.getToolsList
import com.example.turnip_media_creator.view.imagesearch.ImageSearchBottomsheetFragment
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.turnipstyle.UiUtil.setBoldTextToTextView
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import kotlinx.android.synthetic.main.activity_media_creator.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.assets.font.basic.FontPackBasic
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.layer.TextGlLayer
import ly.img.android.pesdk.backend.model.EditorSDKResult
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.MultiImageStickerAsset
import ly.img.android.pesdk.backend.model.state.LoadSettings
import ly.img.android.pesdk.backend.model.state.OverlaySettings
import ly.img.android.pesdk.backend.model.state.PhotoEditorSaveSettings
import ly.img.android.pesdk.backend.model.state.TransformSettings
import ly.img.android.pesdk.ui.activity.PhotoEditorBuilder
import ly.img.android.pesdk.ui.model.state.*
import ly.img.android.pesdk.ui.panels.StickerToolPanel
import ly.img.android.pesdk.ui.panels.item.*
import ly.img.android.pesdk.ui.utils.PermissionRequest
import ly.img.android.serializer._3.IMGLYFileReader
import ly.img.android.serializer._3.IMGLYFileWriter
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
import kotlin.Int
import kotlin.IntArray
import kotlin.RuntimeException
import kotlin.String
import kotlin.Throws
import kotlin.apply
import kotlin.arrayOf
import kotlin.let


const val ZAPPING_USER = "zapping_user"
const val OVERLAY_FILTERS = "overlay_filers"

class MediaCreatorActivity : FragmentActivity(), PermissionRequest.Response {


    private lateinit var outputDirectory: File
    private lateinit var cameraExecutor: ExecutorService
    private var imagePickerLauncher: ImagePickerLauncher? = null

    private var isCustomOverlayZapBack = false

    private var mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_BACK

    var settingsList: EditorSDKResult? = null
    var serializedFile: File? = null


    private fun getRotation(): Int {
        return if (mCameraLensFacingDirection == CameraSelector.LENS_FACING_BACK) {
            90
        } else {
            270
        }
    }

    private var cameraId: String? = null
    protected var cameraDevice: CameraDevice? = null
    protected var cameraCaptureSessions: CameraCaptureSession? = null
    protected var captureRequestBuilder: CaptureRequest.Builder? = null
    private var imageDimension: Size? = null
    private var imageReader: ImageReader? = null
    private var file: File? = null
    private val REQUEST_CAMERA_PERMISSION = 200
    private var mBackgroundHandler: Handler? = null
    private var mBackgroundThread: HandlerThread? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_creator)

        actionBar?.hide()
        logFeedViewEvent()
        initImagePicker()
        initView()
        setGalleryIcon()
        outputDirectory = getOutputDirectory()
        cameraExecutor = Executors.newSingleThreadExecutor()

        textureView.surfaceTextureListener = textureListener
    }

    private fun initImagePicker() {
        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                onImageSelected(it[0].uri)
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
            Log.e(TAG, "onOpened")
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
            Log.e(TAG, "cameraDevice is null")
            return
        }
        playShutterSound()
        try {

            val outputSurfaces: MutableList<Surface> = ArrayList(2)
            outputSurfaces.add(imageReader!!.surface)
            outputSurfaces.add(Surface(textureView.surfaceTexture))
            captureBuilder =
                cameraDevice!!.createCaptureRequest(getCameraTemplate())

            captureBuilder.addTarget(imageReader!!.surface)

            captureBuilder[CaptureRequest.CONTROL_MODE] = CameraMetadata.CONTROL_MODE_AUTO

            if (flash_icon.isActivated) {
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

    lateinit var captureBuilder: CaptureRequest.Builder
    lateinit var captureSession: CameraCaptureSession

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
                    onImageSelected(file!!.toUri())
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


    fun createCameraPreview() {
        try {
            val texture = textureView.surfaceTexture!!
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
        }
    }

    private fun getCameraTemplate() = CameraDevice.TEMPLATE_PREVIEW

    fun updatePreview() {
        if (null == cameraDevice) {
            Log.e(TAG, "updatePreview error, return")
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
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    private fun openCamera(width: Int, height: Int) {
        flash_icon.isActivated = false
        val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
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
                    width, height, Size(textureView.width, textureView.height)
                )


                previewSize.let {
                    if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                        Log.d(TAG, "Preview size: width: ${it.width}  height: ${it.height}")
                        textureView.setAspectRatio(it.width, it.height)
                    } else {
                        Log.d(TAG, "Preview size: width: ${it.height}  height: ${it.width}")
                        textureView.setAspectRatio(it.height, it.width)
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


            // Add permission for camera and let user grant the permission
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.CAMERA
                ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(
                        Manifest.permission.CAMERA,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ),
                    REQUEST_CAMERA_PERMISSION
                )
                return
            }
            manager.openCamera(cameraId!!, stateCallback, null)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
        Log.e(TAG, "openCamera X")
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

    class CompareSizesByArea : Comparator<Size> {

        override fun compare(lhs: Size, rhs: Size) =
            Long.signum(lhs.width.toLong() * lhs.height - rhs.width.toLong() * rhs.height)
    }

    override fun onResume() {
        super.onResume()
        Log.e(TAG, "onResume")
        startBackgroundThread()
        if (textureView.isAvailable) {
            openCamera(textureView.width, textureView.height)
        } else {
            textureView.surfaceTextureListener = textureListener
        }
    }

    override fun onPause() {
        Log.e(TAG, "onPause")
        //closeCamera();
        stopBackgroundThread()
        super.onPause()
    }

    private fun initView() {
        camera_capture_button.setOnClickListener {
            Log.d(TAG, "initView: ")
            camera_capture_button.setBackgroundResource(R.drawable.imgly_button_shutter_animation_frame_00005)
            takePicture()
        }

        rotate_camera.setOnClickListener {
            flipCamera()
        }

        image_search.setOnClickListener {
            ImageSearchBottomsheetFragment.newInstance().show(supportFragmentManager, "imageSearch")
        }

        flash_icon.setOnClickListener {
            captureRequestBuilder?.let {
                flash_icon.isActivated = flash_icon.isActivated.not()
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

        gallery_icon.setOnClickListener {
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

        val zappingUser = intent.getStringExtra(ZAPPING_USER)
        setBoldTextToTextView(
            AuthPrefsUtil.getPrimaryClubName(),
            if (zappingUser.isNullOrEmpty()) getString(R.string.user_zapping) else getString(
                R.string.user_zapping_back,
                zappingUser
            ),
            zapper_name
        )
        Glide.with(baseContext).load(AuthPrefsUtil.getPrimaryClubIcon()).transform(CircleCrop())
            .into(zapper_profile)

        intent.getStringArrayExtra(OVERLAY_FILTERS)?.let {
            isCustomOverlayZapBack = true
            openEditorForCustomOverlay(it[0])
        }
    }

    private fun flipCamera() {
        if (mCameraLensFacingDirection == CameraCharacteristics.LENS_FACING_BACK) {
            mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_FRONT;
        } else if (mCameraLensFacingDirection == CameraCharacteristics.LENS_FACING_FRONT) {
            mCameraLensFacingDirection = CameraCharacteristics.LENS_FACING_BACK;
        }
        closeCamera()
        openCamera(textureView.width, textureView.height)
    }

    // creates a folder inside internal storage
    private fun getOutputDirectory(): File {
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, resources.getString(R.string.app_name)).apply { mkdirs() }
        }
        return if (mediaDir != null && mediaDir.exists())
            mediaDir else filesDir
    }


    // Create a empty new SettingsList and apply the changes on this reference.
    // If you have included our asset Packs and you want to use our default UI you also need to add them to the UI config,
    // otherwise they are only available for the backend link serialisation.
    // See the specific feature sections of our guides if you want to know how to add your own assets.
    private fun createPESDKSettingsList(selectedImageUri: Uri?): PhotoEditorSettingsList {

        val settings = PhotoEditorSettingsList(true)
            .configure<UiConfigText> {
                it.setFontList(FontPackBasic.getFontPack())
            }.configure<UiConfigText> {
                it.setFontList(getFonts())
            }.configure<PhotoEditorSaveSettings> {
                it.setOutputToGallery(Environment.DIRECTORY_PICTURES)
            }.configure<UiConfigMainMenu> {
                it.setToolList(getToolsList())
            }.configure<UiConfigAspect> {
                // This ensures that the transform tool is always presented first
                // before being able to use other features of the editor.
                //it.forceCropMode = UiConfigAspect.ForceCrop.SHOW_TOOL_NEVER;
                it.aspectList.clear()
                it.aspectList.add(
                    CropAspectItem("imgly_crop_3_4", "Standard")
                )
            }.configure<TransformSettings> {
                // The backend automatically forces one of the specified crop ratios
                // that best matches the input photo. However, you can also force a specific crop ratio.
                it.setForceCrop("imgly_crop_3_4", "my_crop_3_4")

            }

        selectedImageUri?.let { uri ->
            settings.configure<LoadSettings> {
                it.source = uri
            }
        }


        configureZapOverlays(settings)
        configureStickers(settings)
        TextGlLayer.ALLOW_SYSTEM_EMOJI = true
        //TextGlLayer.BOUNDING_BOX_WIDTH_AUTO_FIT = false
        return settings
    }

    private fun configureZapOverlays(settings: PhotoEditorSettingsList) {
        ImglyConfigManager.overlays?.let {
            configureOverlay(settings, it, this)
        }
    }

    var stickers: List<CustomZapAsset>? = null

    private fun configureStickers(settings: PhotoEditorSettingsList) {

        settings.configure<UiConfigSticker> {
            it.setStickerLists(
                CustomStickerCategoryItem(
                    "turnip_sticker_category",
                    TurnipCustomStickersFragment::class.java,
                    "Turnip Custom Stickers",
                    ImageSource.create(R.drawable.sticker_icon)
                ),
            )

            // Add the asset for our custom smart sticker to the AssetConfig
            settings.config.addAsset(
                MultiImageStickerAsset(
                    id = "imgly_smart_sticker_custom_text", stickerAssets = arrayListOf(
                        ImageStickerAsset(
                            "imgly_smart_sticker_custom_text_0",
                            ImageSource.create(SmartStickerForTagging::class.java)
                        ),
                    )
                )
            )

        }

    }

    @SuppressLint("StringFormatMatches")
    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)

        if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT) {
            // retrieve user selected Image.

            val data = EditorSDKResult(intent!!)

            val selectedImageUri = data.resultUri

            Log.i("PESDK", "Selected image is located here ${selectedImageUri}")

            onImageSelected(selectedImageUri)


        } else if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) {
            val data = EditorSDKResult(intent!!)
            val overlayData = data.settingsList[OverlaySettings::class.java].overlayAsset
            var coverAsset: CustomZapAsset? = null
            if (overlayData?.id != null) {
                ImglyConfigManager.overlays?.firstOrNull { it.tag == overlayData.id }
                    ?.let { asset ->
                        coverAsset = asset
                    }
            }
            Log.i("PESDK", "Result image is located here ${data.resultUri}")
            val file =
                File(
                    this.getExternalFilesDir(null),
                    "${SystemClock.elapsedRealtime()}pesdk_temp.json"
                )

            var imageMetadata: StringBuilder? = null;

            data.settingsList.use { settingsList ->
                try {
                    if (file.exists()) {
                        file.delete()
                    }
                    file.createNewFile()
                    IMGLYFileWriter(settingsList).writeJson(file)
                    imageMetadata = StringBuilder()
                    file.forEachLine {
                        imageMetadata!!.append(it)
                    }
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }

            val minTags = coverAsset?.minimumTagCount ?: 0
            val minImages = coverAsset?.minimumImageCount ?: 0
            var minTagsDone = minTags == 0
            var minImagesDone = minImages == 0
            try {
                var tagsAdded = 0
                var imageAdded = 0
                val array = Gson().fromJson(imageMetadata.toString(), JsonObject::class.java)
                    .get("assetLibrary").asJsonObject.get("assets").asJsonObject.get("stickers").asJsonArray
                array.forEach {
                    if (it.asJsonObject.get("raster").asJsonObject.get("type").toString()
                            .contains("image")
                    ) {
                        imageAdded++
                    } else {
                        tagsAdded++
                    }
                }
                minTagsDone = minTags <= tagsAdded
                minImagesDone = minImages <= imageAdded
            } catch (e: java.lang.Exception) {
            } catch (e: java.lang.Exception) {
                Log.e(CustomOverlayZapActivity.TAG, "onActivityResult: ", e)
            }

            if (minTagsDone.not()) {
                settingsList = data
                serializedFile = file
                NoTagsWarningDialog.newInstance(
                    if (minTags > 1) getString(
                        R.string.tag_multiple_friend,
                        minTags
                    ) else getString(R.string.tag_a_friend),
                    if (minTags > 1) getString(
                        R.string.desc_multiple_invisible_friends,
                        minTags
                    ) else getString(R.string.desc_invisible_friends)
                ).show(supportFragmentManager, "no_tags")
                return
            } else if (minImagesDone.not()) {
                settingsList = data
                serializedFile = file
                NoTagsWarningDialog.newInstance(
                    if (minImages > 1) getString(
                        R.string.add_multiple_image,
                        minTags
                    ) else getString(R.string.add_an_image),
                    if (minImages > 1) getString(
                        R.string.add_multiple_image_desc,
                        minTags
                    ) else getString(R.string.add_an_image_desc)
                ).show(supportFragmentManager, "no_images")
                return
            } else {
                setResult(RESULT_OK, Intent().apply {
                    putExtra(
                        META_INFO,
                        ZapImageInfo(
                            data.resultUri,
                            coverAsset?._id,
                            file.path,
                            coverAsset?.type,
                            coverAsset?.getAttributesString(),
                            null,
                            null
                        )
                    )
                })
                finish()
            }

            // send result back to our app activity that started imgly.


        } else if (resultCode == RESULT_CANCELED && ((requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) || (requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT))) {
            Log.d(TAG, "onActivityResult: ")
        }
    }

    private fun openEditorForCustomOverlay(type: String) {
//        val uri = Uri.parse("android.resource://gg.turnip.android/drawable/default_bg_zap")
//        val stream = contentResolver.openInputStream(uri)
        val file = getOverlayForCustomType(baseContext, type, ImglyConfigManager.overlays!!)
        file?.let {
            val settingsList = createPESDKSettingsList(file.first.toUri())
            launchEditor(settingsList)
        }
    }

    fun onImageSelected(selectedImageUri: Uri?) {
        Log.d(TAG, "onImageSelected: ")
        if (selectedImageUri == null) {
            Toast.makeText(this, getString(R.string.error), Toast.LENGTH_SHORT).show()
            return
        }

        val originalBitmap: Bitmap = getBitmapFromUri(selectedImageUri)
        val originalBitmapRotationRestored =
            MediaUtil.rotateImageIfRequired(this, originalBitmap, selectedImageUri)
        val scaledBitmap = MediaUtil.scaleImageWhilePreservingAspectRatio(
            originalBitmapRotationRestored,
            768,
            1024,
            this
        )
        val scaledFile = MediaUtil.bitmapToFile(scaledBitmap!!, this)

        Log.d(TAG, "onImageSelected: 2")
        // Start imgly photo editor sdk.
        val settingsList = createPESDKSettingsList(scaledFile?.toUri())
        launchEditor(settingsList)
    }

    private fun launchEditor(settingsList: PhotoEditorSettingsList) {
        val photoEditorIntent = Intent(this, CustomPhotoEditorActivity::class.java)
        val zappingUser = intent.getStringExtra(ZAPPING_USER)
        photoEditorIntent.putExtra(ZAPPING_USER, zappingUser)
        PhotoEditorBuilder(photoEditorIntent)
            .setSettingsList(settingsList)
            .startActivityForResult(this, PESDK_RESULT_IMAGE_PROCESSED_RESULT)
        settingsList.release()
    }


    var pageViewTimeStamp: kotlin.Long? = null

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ScreenViewEventsLogger(baseContext).trackPageViewEvent(
            pageType = "creation_page", AuthPrefsUtil.getPrimaryClubId(), AuthPrefsUtil.getUserId()
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        pageViewTimeStamp?.let {
            ScreenViewEventsLogger(baseContext).trackPageViewDuration(
                eventName = "view_creation_page",
                startTime = pageViewTimeStamp,
                AuthPrefsUtil.getPrimaryClubId(),
                AuthPrefsUtil.getUserId()
            )
        }
        closeCamera()
    }

    companion object {
        const val TAG = "MediaCreatorActivity"
        const val PESDK_RESULT_IMAGE_CAPTURE_RESULT = 1
        const val PESDK_RESULT_IMAGE_PROCESSED_RESULT = 2
        const val META_INFO = "meta_info"
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"
        private const val REQUEST_CODE_PERMISSIONS = 20
    }

    override fun onBackPressed() {
        Log.d(TAG, "onBackPressed: ")
        super.onBackPressed()
        setResult(RESULT_CANCELED)
        finish()
    }

    @Throws(IOException::class)
    fun getBitmapFromUri(uri: Uri): Bitmap {
        val parcelFileDescriptor = this.getContentResolver().openFileDescriptor(uri, "r")
        val fileDescriptor = parcelFileDescriptor?.getFileDescriptor()
        val image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
        parcelFileDescriptor?.close()
        return image
    }


    // Important permission request for Android 6.0 and above, don't forget to add this!
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        PermissionRequest.onRequestPermissionsResult(requestCode, permissions, grantResults)
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun permissionGranted() {}

    override fun permissionDenied() {
        /* TODO: The Permission was rejected by the user. The Editor was not opened,
         * Show a hint to the user and try again. */
    }

    private fun setGalleryIcon() {
        val uriExternal: Uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.ImageColumns._ID,
            MediaStore.Images.Media._ID,
            MediaStore.Images.ImageColumns.DATE_ADDED,
            MediaStore.Images.ImageColumns.MIME_TYPE
        )
        val cursor: Cursor = applicationContext.contentResolver.query(
            uriExternal, projection, null,
            null, MediaStore.Images.ImageColumns.DATE_ADDED + " DESC"
        )!!

        Log.i("Cursor Last", cursor.moveToLast().toString())
        if (cursor.moveToFirst()) {
            val columnIndexID = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val imageId: kotlin.Long = cursor.getLong(columnIndexID)
            val imageURI = Uri.withAppendedPath(uriExternal, "" + imageId)

            Glide.with(applicationContext)
                .load(imageURI)
                .transform(CenterCrop(), RoundedCorners(12))
                .into(gallery_icon)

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
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        when (audio.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> {
                val sound = MediaActionSound()
                sound.play(MediaActionSound.SHUTTER_CLICK)
            }
            AudioManager.RINGER_MODE_SILENT -> {}
            AudioManager.RINGER_MODE_VIBRATE -> {}
        }
    }

    fun onActionClicked() {
        val settings = createPESDKSettingsList(settingsList!!.sourceUri)
        if (serializedFile!!.exists()) {
            try {
                // Deserialize JSON file and read it into SettingsList
                IMGLYFileReader(settings).readJson(serializedFile!!)
            } catch (e: IOException) {
                Log.d(TAG, "onActionClicked:Error reading serialisation")
            }
        } else {
            Log.d(TAG, "onActionClicked: Serialisation file not found")
        }
        launchEditor(settings)
        parent_container.visibility = View.VISIBLE
    }

}