package com.example.turnip_media_creator.view.activity

import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCapture.*
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.AssetUtil.configureOverlay
import com.example.turnip_media_creator.view.fragment.TurnipCustomStickersFragment
import com.example.turnip_media_creator.view.getFilterPackWithoutFolders
import com.example.turnip_media_creator.view.getFonts
import com.example.turnip_media_creator.view.getToolsList
import com.example.turnip_media_creator.view.imagesearch.ImageSearchBottomsheetFragment
import com.turnipstyle.UiUtil.setBoldTextToTextView
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import kotlinx.android.synthetic.main.activity_media_creator.*
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.assets.font.basic.FontPackBasic
import ly.img.android.pesdk.assets.sticker.emoticons.StickerPackEmoticons
import ly.img.android.pesdk.assets.sticker.shapes.StickerPackShapes
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.layer.TextGlLayer
import ly.img.android.pesdk.backend.model.EditorSDKResult
import ly.img.android.pesdk.backend.model.state.CameraSettings
import ly.img.android.pesdk.backend.model.state.LoadSettings
import ly.img.android.pesdk.backend.model.state.PhotoEditorSaveSettings
import ly.img.android.pesdk.ui.activity.PhotoEditorBuilder
import ly.img.android.pesdk.ui.model.state.UiConfigFilter
import ly.img.android.pesdk.ui.model.state.UiConfigMainMenu
import ly.img.android.pesdk.ui.model.state.UiConfigSticker
import ly.img.android.pesdk.ui.model.state.UiConfigText
import ly.img.android.pesdk.ui.panels.item.CustomStickerCategoryItem
import ly.img.android.pesdk.ui.utils.PermissionRequest
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.Long
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.Array
import kotlin.Exception
import kotlin.Float
import kotlin.Int
import kotlin.IntArray
import kotlin.String
import kotlin.Throws
import kotlin.also
import kotlin.apply
import kotlin.let


class MediaCreatorActivity : FragmentActivity(), PermissionRequest.Response {


    private var imageCapture: ImageCapture? = null
    private lateinit var outputDirectory: File
    private lateinit var cameraExecutor: ExecutorService

    var cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

    private var imagePickerLauncher: ImagePickerLauncher? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_creator)

        actionBar?.hide()
        logFeedViewEvent()
        initImagePicker()
        startCamera()
        initView()
        setGalleryIcon()
        outputDirectory = getOutputDirectory()
        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    private fun initImagePicker() {
        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                onImageSelected(it[0].uri)
            }
        }
    }

    private fun initView() {
        camera_capture_button.setOnClickListener {
            camera_capture_button.setBackgroundResource(R.drawable.imgly_button_shutter_animation_frame_00005)
            takePhoto()
        }

        rotate_camera.setOnClickListener {
            flipCamera()
        }

        image_search.setOnClickListener {
            ImageSearchBottomsheetFragment.newInstance().show(supportFragmentManager,"imageSearch")
        }

        flash_icon.setOnClickListener {
            imageCapture?.let {
                if (it.flashMode == FLASH_MODE_ON) {
                    it.flashMode = FLASH_MODE_OFF
                    flash_icon.isActivated = false
                } else {
                    it.flashMode = FLASH_MODE_ON
                    flash_icon.isActivated = true
                }
            }
        }

        gallery_icon.setOnClickListener {
            imagePickerLauncher?.launch(
                ImagePickerConfig {
                    theme = R.style.ImageSelectorTheme
                    mode = ImagePickerMode.SINGLE
                    returnMode = ReturnMode.NONE // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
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

        setBoldTextToTextView(AuthPrefsUtil.getPrimaryClubName(),getString(R.string.user_zapping),zapper_name)
        Glide.with(baseContext).load(AuthPrefsUtil.getPrimaryClubIcon()).transform(CircleCrop()).into(zapper_profile)
    }

    private fun flipCamera() {
        if (cameraSelector === CameraSelector.DEFAULT_FRONT_CAMERA)
            cameraSelector =
            CameraSelector.DEFAULT_BACK_CAMERA else if (cameraSelector === CameraSelector.DEFAULT_BACK_CAMERA) cameraSelector =
            CameraSelector.DEFAULT_FRONT_CAMERA
        startCamera()
    }


    private fun takePhoto() {
        // Get a stable reference of the
        // modifiable image capture use case
        val imageCapture = imageCapture ?: return
        // Create time-stamped output file to hold the image
        val photoFile = File(
            outputDirectory,
            SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis()) + ".jpg"
        )

        // Create output options object which contains file + metadata
        val outputOptions = OutputFileOptions.Builder(photoFile)
            .build()

        // Set up image capture listener,
        // which is triggered after photo has
        // been taken
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    onImageSelected(savedUri)
                }
            })
    }

    // creates a folder inside internal storage
    private fun getOutputDirectory(): File {
        val mediaDir = externalMediaDirs.firstOrNull()?.let {
            File(it, resources.getString(R.string.app_name)).apply { mkdirs() }
        }
        return if (mediaDir != null && mediaDir.exists())
            mediaDir else filesDir
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener(Runnable {
            // Used to bind the lifecycle of cameras to the lifecycle owner
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder()
                .build()
                .also { it.setSurfaceProvider(viewFinder.surfaceProvider)
                }
            imageCapture = ImageCapture.Builder()
                .setFlashMode(FLASH_MODE_OFF)
                .build()

            // Select back camera as a default
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    // Create a empty new SettingsList and apply the changes on this reference.
    // If you have included our asset Packs and you want to use our default UI you also need to add them to the UI config,
    // otherwise they are only available for the backend link serialisation.
    // See the specific feature sections of our guides if you want to know how to add your own assets.
    private fun createPESDKSettingsList(selectedImageUri: Uri?): PhotoEditorSettingsList {

        val settings = PhotoEditorSettingsList(true)
            .configure<UiConfigText> {
                it.setFontList(FontPackBasic.getFontPack())
            }
            .configure<UiConfigSticker> {
                it.setStickerLists(
                    StickerPackEmoticons.getStickerCategory(),
                    StickerPackShapes.getStickerCategory()
                )
            }
            .configure<UiConfigText> {
                it.setFontList(getFonts())
            }
            .configure<PhotoEditorSaveSettings> {
                it.setOutputToGallery(Environment.DIRECTORY_PICTURES)
            }
            .configure<UiConfigFilter> {
                it.setFilterList(getFilterPackWithoutFolders())
            }
            .configure<UiConfigMainMenu> {
                it.setToolList(getToolsList())
            }
            .configure<LoadSettings> {
                it.source = selectedImageUri
            }


        configureZapOverlays(settings)
        configureStickers(settings)
        TextGlLayer.ALLOW_SYSTEM_EMOJI = true
        TextGlLayer.BOUNDING_BOX_WIDTH_AUTO_FIT = false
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
                )
            )

        }

    }

    private fun openCamera() {
        val cameraSettingsList = PhotoEditorSettingsList(false)
            .configure<CameraSettings> {
                it.doOpenEditorAfterCapture = false
            }

        PhotoEditorBuilder(this, CustomPhotoEditorActivity::class.java)
            .setSettingsList(cameraSettingsList)
            .startActivityForResult(this, PESDK_RESULT_IMAGE_CAPTURE_RESULT)

        cameraSettingsList.release()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)

        if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT) {
            // retrieve user selected Image.
            val data = EditorSDKResult(intent!!)
            // TODO: Do something with the result image
            // OPTIONAL: read the latest state to save it as a serialisation
//            val lastState = data.settingsList
//            try {
//                IMGLYFileWriter(lastState).writeJson(
//                    File(
//                    getExternalFilesDir(Environment.DIRECTORY_PICTURES),
//                    "serialisationReadyToReadWithPESDKFileReader.json"
//                )
//                )
//
//            } catch (e: IOException) {
//                e.printStackTrace()
//            }

//            lastState.release()

            val selectedImageUri = data.resultUri

            Log.i("PESDK", "Selected image is located here ${selectedImageUri}")

            onImageSelected(selectedImageUri)


        } else if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) {
            val data = EditorSDKResult(intent!!)
            Log.i("PESDK", "Result image is located here ${data.resultUri}")

            // send result back to our app activity that started imgly.
            setResult(RESULT_OK, Intent().apply {
                putExtra(MEDIA_PATH, data.resultUri)
            })
            finish()

        } else if (resultCode == RESULT_CANCELED && ((requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT)|| (requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT))) {
            //finish()
            Log.d(TAG, "onActivityResult: ")
        }
    }

    fun onImageSelected(selectedImageUri: Uri?) {
        if (selectedImageUri == null) {
            Toast.makeText(this,getString(R.string.error),Toast.LENGTH_SHORT).show()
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

        // Start imgly photo editor sdk.
        val settingsList = createPESDKSettingsList(scaledFile?.toUri())
        PhotoEditorBuilder(this, CustomPhotoEditorActivity::class.java)
            .setSettingsList(settingsList)
            .startActivityForResult(this, PESDK_RESULT_IMAGE_PROCESSED_RESULT)
        settingsList.release()
    }


    var pageViewTimeStamp : kotlin.Long? = null

    private fun logFeedViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ScreenViewEventsLogger(baseContext).trackPageViewEvent(pageType = "creation_page",AuthPrefsUtil.getPrimaryClubId(),AuthPrefsUtil.getUserId())
    }

    override fun onDestroy() {
        super.onDestroy()
        pageViewTimeStamp?.let {
            ScreenViewEventsLogger(baseContext).trackPageViewDuration(
                eventName =  "view_creation_page",
                startTime = pageViewTimeStamp,
                AuthPrefsUtil.getPrimaryClubId(),
                AuthPrefsUtil.getUserId()
            )
        }
    }

    companion object {
        const val TAG = "MediaCreatorActivity"
        const val PESDK_RESULT_IMAGE_CAPTURE_RESULT = 1
        const val PESDK_RESULT_IMAGE_PROCESSED_RESULT = 2
        const val MEDIA_PATH = "uri"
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


    fun bitmapToFile(
        bitmap: Bitmap,
        context: Context
    ): File? {
        // File name like "image.png"
        //create a file to write bitmap data

        val filePath =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "turnip_zaps")
                .toString()

        val file = File(
            filePath, "Turnip-zap-" +
                    Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )

        if(!file.parentFile.exists()){
            file.parentFile.mkdirs()
        }
//        val file =
//            File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "turnip_zap.jpeg")
        return try {
            //Convert bitmap to byte array
            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 0, bos) // YOU can also save it in JPEG
            val bitmapdata = bos.toByteArray()
            //write the bytes in file
            val fos = FileOutputStream(file)
            fos.write(bitmapdata)
            fos.flush()
            fos.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            file // it will return null
        }
    }

    fun scalePreserveRatio(
        imageToScale: Bitmap?, destinationWidth: Int,
        destinationHeight: Int
    ): Bitmap? {
        var imageToScale = imageToScale
        return if (destinationHeight > 0 && destinationWidth > 0 && imageToScale != null) {
            val width = imageToScale.width
            val height = imageToScale.height

            val widthRatio = destinationWidth.toFloat() / width.toFloat()
            val heightRatio = destinationHeight.toFloat() / height.toFloat()

            var finalWidth = Math.floor((width * widthRatio).toDouble()).toInt()
            var finalHeight = Math.floor((height * widthRatio).toDouble()).toInt()
            if (finalWidth > destinationWidth || finalHeight > destinationHeight) {
                finalWidth = Math.floor((width * heightRatio).toDouble()).toInt()
                finalHeight = Math.floor((height * heightRatio).toDouble()).toInt()
            }

            imageToScale = Bitmap.createScaledBitmap(imageToScale, finalWidth, finalHeight, true)

            val scaledImage =
                Bitmap.createBitmap(destinationWidth, destinationHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(scaledImage)

            val paint = Paint()
            paint.color = resources.getColor(R.color.black)
            paint.style = Paint.Style.FILL
            canvas.drawRect(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat(), paint)

            //Calculate the ratios and decide which part will have empty areas (width or height)
            val ratioBitmap = finalWidth.toFloat() / finalHeight.toFloat()
            val destinationRatio = destinationWidth.toFloat() / destinationHeight.toFloat()
            val left: Float =
                if (ratioBitmap >= destinationRatio) 0f else (destinationWidth - finalWidth).toFloat() / 2
            val top: Float =
                if (ratioBitmap < destinationRatio) 0f else (destinationHeight - finalHeight).toFloat() / 2
            canvas.drawBitmap(imageToScale, left, top, null)
            scaledImage
        } else {
            imageToScale
        }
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

    private fun setGalleryIcon(){
        val uriExternal: Uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.ImageColumns._ID,
            MediaStore.Images.Media._ID,
            MediaStore.Images.ImageColumns.DATE_ADDED,
            MediaStore.Images.ImageColumns.MIME_TYPE
        )
        val cursor: Cursor = applicationContext.contentResolver.query(uriExternal, projection, null,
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

}