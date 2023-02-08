package com.example.turnip_media_creator.view.activity

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import com.example.turnip_media_creator.ExampleMetadataFragment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.AssetUtil.configureOverlay
import com.example.turnip_media_creator.view.SmartLinkTextSticker0
import com.example.turnip_media_creator.view.fragment.TurnipCustomStickersFragment
import com.example.turnip_media_creator.view.getFilterPackWithoutFolders
import com.example.turnip_media_creator.view.getFonts
import com.example.turnip_media_creator.view.getToolsList
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import kotlinx.coroutines.withContext
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.assets.font.basic.FontPackBasic
import ly.img.android.pesdk.assets.sticker.emoticons.StickerPackEmoticons
import ly.img.android.pesdk.assets.sticker.shapes.StickerPackShapes
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.layer.TextGlLayer
import ly.img.android.pesdk.backend.model.EditorSDKResult
import ly.img.android.pesdk.backend.model.config.ColorAsset
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.MultiImageStickerAsset
import ly.img.android.pesdk.backend.model.constant.OutputMode
import ly.img.android.pesdk.backend.model.state.CameraSettings
import ly.img.android.pesdk.backend.model.state.LoadSettings
import ly.img.android.pesdk.backend.model.state.PhotoEditorSaveSettings
import ly.img.android.pesdk.ui.activity.CameraPreviewBuilder
import ly.img.android.pesdk.ui.activity.PhotoEditorBuilder
import ly.img.android.pesdk.ui.model.state.UiConfigFilter
import ly.img.android.pesdk.ui.model.state.UiConfigMainMenu
import ly.img.android.pesdk.ui.model.state.UiConfigSticker
import ly.img.android.pesdk.ui.model.state.UiConfigText
import ly.img.android.pesdk.ui.panels.StickerOptionToolPanel
import ly.img.android.pesdk.ui.panels.item.*
import ly.img.android.pesdk.ui.utils.PermissionRequest
import ly.img.android.serializer._3.IMGLYFileWriter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.lang.Long
import kotlin.Array
import kotlin.Exception
import kotlin.Float
import kotlin.Int
import kotlin.IntArray
import kotlin.String
import kotlin.Throws
import kotlin.apply
import kotlin.let


class MediaCreatorActivity : FragmentActivity(), PermissionRequest.Response {

    // Important permission request for Android 6.0 and above, don't forget to add this!
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        PermissionRequest.onRequestPermissionsResult(requestCode, permissions, grantResults)
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun permissionGranted() {}

    override fun permissionDenied() {
        /* TODO: The Permission was rejected by the user. The Editor was not opened,
         * Show a hint to the user and try again. */
    }


    // Create a empty new SettingsList and apply the changes on this reference.
    // If you have included our asset Packs and you want to use our default UI you also need to add them to the UI config,
    // otherwise they are only available for the backend link serialisation.
    // See the specific feature sections of our guides if you want to know how to add your own assets.
    private fun createPESDKSettingsList(selectedImageUri: Uri?): PhotoEditorSettingsList {

        val settings = PhotoEditorSettingsList(true).configure<UiConfigText> {
                it.setFontList(FontPackBasic.getFontPack())
            }.configure<UiConfigSticker> {

            }.configure<UiConfigText> {
                it.setFontList(getFonts())
            }.configure<PhotoEditorSaveSettings> {
                it.setOutputToGallery(Environment.DIRECTORY_PICTURES)
            }.configure<UiConfigFilter> {
                it.setFilterList(getFilterPackWithoutFolders())
            }.configure<UiConfigMainMenu> {
                it.setToolList(getToolsList())
            }.configure<LoadSettings> {
                it.source = selectedImageUri
            }.configure<PhotoEditorSaveSettings> {
            it.outputMode = OutputMode.EXPORT_ONLY_SETTINGS_LIST
            }


        settings.configure<UiConfigSticker> {
            it.setStickerLists(
//                    StickerPackEmoticons.getStickerCategory(),
//                    StickerPackShapes.getStickerCategory()
//                )
                // highlight-personalized
                PersonalStickerAddItem(),
                // highlight-personalized
                StickerPackShapes.getStickerCategory(),
                // highlight-weather-category
                // Sticker category with emoticons and all smart stickers
                // Alternatively, you can use SmartStickerPack.getStickerCategory(settingsList, TestWeatherProvider::class.java)
                // to get only the smart stickers category
//                StickerPackEmoticons.getStickerCategory(settings, TestWeatherProvider::class.java),
                // highlight-weather-category
                // highlight-custom-stickers
//                CustomStickerCategoryItem(
//                    "custom_sticker_category",
//                    ExampleStickersFragment::class.java,
//                    "Custom Stickers",
//                    ImageSource.create(ly.img.android.pesdk.assets.sticker.emoticons.R.drawable.imgly_sticker_emoticons_hitman)
//                ),
                // highlight-custom-stickers
                // highlight-metadata-stickers
                StickerCategoryItem(
                    "custom_smart_sticker_category",
                    "Custom",
                    ImageSource.create(SmartLinkTextSticker0::class.java),
                    MetadataImageStickerItem(
                        "imgly_smart_sticker_custom_text",
                        ExampleMetadataFragment::class.java,
                        "Custom Link Text",
                        ImageSource.create(SmartLinkTextSticker0::class.java)
                    )
                )
            )
            // Add the asset for our custom smart sticker to the AssetConfig
            settings.config.addAsset(
                MultiImageStickerAsset(
                    id = "imgly_smart_sticker_custom_text", stickerAssets = arrayListOf(
                        ImageStickerAsset("imgly_smart_sticker_custom_text_0", ImageSource.create(SmartLinkTextSticker0::class.java)),
                    )
                )
            )
            // highlight-tools
            it.optionList.set(it.optionList.filter { item ->
                item.id == StickerOptionToolPanel.OPTION_REPLACE
                        || item.id == StickerOptionToolPanel.OPTION_COLOR_COLORIZED
            })

            it.setStickerColorList(
                ColorItem(ly.img.android.pesdk.ui.R.string.pesdk_common_title_whiteColor, ColorAsset(-0x1)),
                ColorItem(ly.img.android.pesdk.ui.R.string.pesdk_common_title_blackColor, ColorAsset(-0x1000000))
            )

        }
            configureZapOverlays(settings)
//        configureStickers(settings)
            TextGlLayer.ALLOW_SYSTEM_EMOJI = true
            TextGlLayer.BOUNDING_BOX_WIDTH_AUTO_FIT = false
            return settings
        }

    private fun configureZapOverlays(settings: PhotoEditorSettingsList) {
        ImglyConfigManager.overlays?.let {
            configureOverlay(settings, it)
        }
    }

    var stickers: List<CustomZapAsset>? = null

    private fun configureStickers(settings: PhotoEditorSettingsList) {

//        val customStickerCategory = StickerCategoryItem(
//            "custom_sticker_category",
//            "Custom",
//            ImageSource.create(R.drawable.sticker_icon),
//            getTurnipCustomStickers(settings,stickers))
//
//        settings.configure<UiConfigSticker> {
//            it.setStickerLists(PersonalStickerAddItem(),customStickerCategory)
//        }
        settings.configure<UiConfigSticker> {

            it.setStickerLists(
                CustomStickerCategoryItem(
                    "turnip_sticker_category",
                    TurnipCustomStickersFragment::class.java,
                    "Turnip Custom Stickers",
                    ImageSource.create(R.drawable.sticker_icon)
                )
            )
//
//            it.optionList.set(it.optionList.filter { item ->
//                item.id == StickerOptionToolPanel.OPTION_REPLACE
//                        || item.id == StickerOptionToolPanel.OPTION_COLOR_COLORIZED
//                        || item.id == StickerOptionToolPanel.OPTION_DURATION
//            })
        }
    }


    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: ")
    }


    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart: ")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: ")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_media_creator)
        openCamera()
        logFeedViewEvent()
    }

    private fun openCamera() {
        val cameraSettingsList = PhotoEditorSettingsList(false).configure<CameraSettings> {
                it.doOpenEditorAfterCapture = false
            }

        CameraPreviewBuilder(this).setSettingsList(cameraSettingsList)
            .startActivityForResult(this, PESDK_RESULT_IMAGE_CAPTURE_RESULT)

        cameraSettingsList.release()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)

        if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT) {
            // retrieve user selected Image.

            val data = EditorSDKResult(intent   !!)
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

            val originalBitmap: Bitmap = getBitmapFromUri(selectedImageUri!!)
            val scaledBitmap = scalePreserveRatio(originalBitmap, 768, 1024)
            val scaledFile = bitmapToFile(scaledBitmap!!, this)


            // Start imgly photo editor sdk.
            val settingsList = createPESDKSettingsList(scaledFile?.toUri())
            PhotoEditorBuilder(this).setSettingsList(settingsList)
                .startActivityForResult(this, PESDK_RESULT_IMAGE_PROCESSED_RESULT)
            settingsList.release()


        } else if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) {
            val data = EditorSDKResult(intent!!)
            Log.i("PESDK", "Result image is located here ${data.resultUri}")
            data.settingsList.use {settingsList->
                try {
                    val file = File(this.getExternalFilesDir(null), "pesdk.json")
                    if (file.exists()) {
                        file.delete()
                    }
                    file.createNewFile()
                    // Serialize the settingsList as JSON into the file
                    IMGLYFileWriter(settingsList).writeJson(file)

//                    withContext(Dispatchers.Main) {
//                        showMessage("Serialisation saved successfully")
//                    }
                } catch (e: IOException) {
                    e.printStackTrace()
//                    withContext(Dispatchers.Main) {
//                        showMessage("Error saving serialisation")
//                    }
                }
            }
            // send result back to our app activity that started imgly.
            setResult(RESULT_OK, Intent().apply {
                putExtra(MEDIA_PATH, data.resultUri)
            })
            finish()

        } else if (resultCode == RESULT_CANCELED && ((requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) || (requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT))) {
            finish()
            Log.d(TAG, "onActivityResult: ")
        }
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
                eventName = "creation_page",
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
        bitmap: Bitmap, context: Context
    ): File? {
        // File name like "image.png"
        //create a file to write bitmap data

        val filePath =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "turnip_zaps")
                .toString()

        val file = File(
            filePath, "Turnip-zap-" + Long.toHexString(System.currentTimeMillis()) + ".jpeg"
        )

        if (!file.parentFile.exists()) {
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
        imageToScale: Bitmap?, destinationWidth: Int, destinationHeight: Int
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
}