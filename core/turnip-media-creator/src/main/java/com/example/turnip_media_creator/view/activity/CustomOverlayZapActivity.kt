package com.example.turnip_media_creator.view.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import androidx.core.net.toUri
import androidx.fragment.app.FragmentActivity
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.data.ZapImageInfo
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.SmartStickerForTagging
import com.example.turnip_media_creator.view.fragment.NoTagsWarningDialog
import com.example.turnip_media_creator.view.fragment.TurnipCustomStickersFragment
import com.example.turnip_media_creator.view.getToolsListCustomOverlayZap
import com.google.gson.Gson
import com.google.gson.JsonObject
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import kotlinx.android.synthetic.main.activity_media_creator.*
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.assets.font.basic.FontPackBasic
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.layer.TextGlLayer
import ly.img.android.pesdk.backend.model.EditorSDKResult
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.MultiImageStickerAsset
import ly.img.android.pesdk.backend.model.state.BrushSettings
import ly.img.android.pesdk.backend.model.state.LoadSettings
import ly.img.android.pesdk.backend.model.state.OverlaySettings
import ly.img.android.pesdk.backend.model.state.PhotoEditorSaveSettings
import ly.img.android.pesdk.ui.activity.PhotoEditorBuilder
import ly.img.android.pesdk.ui.model.state.UiConfigMainMenu
import ly.img.android.pesdk.ui.model.state.UiConfigSticker
import ly.img.android.pesdk.ui.model.state.UiConfigText
import ly.img.android.pesdk.ui.panels.item.CustomStickerCategoryItem
import ly.img.android.pesdk.ui.utils.PermissionRequest
import ly.img.android.serializer._3.IMGLYFileReader
import ly.img.android.serializer._3.IMGLYFileWriter
import java.io.File
import java.io.IOException

const val SOURCE_ZAP_ID ="sourceZapID"
const val CTA_SUBTYPE = "ctaSubType"
const val ALLOWED_MODULE = "allowedModule"

class CustomOverlayZapActivity : FragmentActivity(), PermissionRequest.Response {


    private lateinit var outputDirectory: File

    var ctaSubType : String? = null
    var sourceZapId : String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_custom_zap_overlay)
        actionBar?.hide()
        logFeedViewEvent()
        initView()
        outputDirectory = getOutputDirectory()
        type = intent.getStringArrayExtra(OVERLAY_FILTERS)
        openEditorForCustomOverlay()
    }

    var type : Array<String>? = null

    private fun initView() {
        ctaSubType = intent.getStringExtra(CTA_SUBTYPE)
        sourceZapId = intent.getStringExtra(SOURCE_ZAP_ID)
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
    private fun createPESDKSettingsList(uri: Uri?, type: Array<String>?): PhotoEditorSettingsList {

        val settings = PhotoEditorSettingsList(true)
            .configure<UiConfigText> {
            it.setFontList(FontPackBasic.getFontPack())
        }.configure<PhotoEditorSaveSettings> {
            it.setOutputToGallery(Environment.DIRECTORY_PICTURES)
        }.configure<BrushSettings> {
                it.brushSize = 0.01f
        }
        var listOfModules : Array<String>? = intent.getStringArrayExtra(ALLOWED_MODULE)

        val selectedOverlayPair =
            AssetUtil.configureOverlayCustomZap(settings,ImglyConfigManager.overlays!!,baseContext,type)
        if (selectedOverlayPair == null) {
            settings.configure<UiConfigMainMenu> {
                it.setToolList(getToolsListCustomOverlayZap(listOfModules))
            }
            return  settings
        } else {
            settings.configure<LoadSettings> {
                it.source = selectedOverlayPair.first.toUri()
            }.configure<UiConfigMainMenu> {
                it.setToolList(getToolsListCustomOverlayZap(listOfModules))
            }
            selectedOverlay = selectedOverlayPair.second
        }
        settings.configure<LoadSettings> {
            it.source = uri
        }

        MediaCreatorEventLogger(baseContext).trackOpenEditor("image_based_cover","",
            coverId = ( selectedOverlay)?._id ?: "",
            coverType = (selectedOverlay)?.type ?: "",
            anonymous = (selectedOverlay)?.attributes?.get("anonymous")?.toString() ?: "false"
        )


        configureStickers(settings)
        TextGlLayer.ALLOW_SYSTEM_EMOJI = true
        TextGlLayer.BOUNDING_BOX_WIDTH_AUTO_FIT = false
        return settings
    }

    var stickers: List<CustomZapAsset>? = null

    var selectedOverlay : CustomZapAsset? = null

    var settingsList : EditorSDKResult? = null

    var serializedFile : File? = null

    @SuppressLint("StringFormatMatches")
    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {

        super.onActivityResult(requestCode, resultCode, intent)

        if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) {
            val data = EditorSDKResult(intent!!)

            Log.i("PESDK", "Result image is located here ${data.resultUri}")
            val file =
                File(
                    this.getExternalFilesDir(null),
                    "${SystemClock.elapsedRealtime()}pesdk_temp.json"
                )

            val overlayData = data.settingsList[OverlaySettings::class.java].overlayAsset
            var coverAsset: CustomZapAsset? = null;
            ImglyConfigManager.overlays?.firstOrNull { it.tag == overlayData.id }?.let {
                    asset -> coverAsset = asset
            }

            if (coverAsset != null) {
                selectedOverlay = coverAsset

            }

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
            val minTags = selectedOverlay?.minimumTagCount ?: 0
            val minImages = selectedOverlay?.minimumImageCount ?: 0
            var minTagsDone = minTags == 0
            var minImagesDone = minImages == 0
            val textArray : MutableList<String> = mutableListOf()
            val metaDataObject = Gson().fromJson(imageMetadata.toString(), JsonObject::class.java)

            try {
                var tagsAdded = 0
                var imageAdded = 0
                val array = metaDataObject.get("assetLibrary").asJsonObject.get("assets").asJsonObject.get("stickers").asJsonArray
                array.forEach {
                    if (it.asJsonObject.get("raster").asJsonObject.get("type").toString().contains("image")) {
                        imageAdded++
                    } else {
                        tagsAdded++
                    }
                }
                minTagsDone = minTags <= tagsAdded
                minImagesDone = minImages <= imageAdded
            } catch (e : java.lang.Exception) {
            }catch (e :java.lang.Exception) {
                Log.e(TAG, "onActivityResult: ", e)
            }

            try {
                metaDataObject.get("operations").asJsonArray.forEach {
                    if (it.asJsonObject.get("type").asString == "sprite") {
                        it.asJsonObject.get("options").asJsonObject.get("sprites").asJsonArray.forEach { element ->
                            if (element.asJsonObject.get("type").asString == "text") {
                                val text = element.asJsonObject.get("options").asJsonObject.get("text").asString
                                textArray.add(text)
                            }

                        }
                    }
                }

            } catch (e : Exception) {

            }

            if (minTagsDone.not()) {
                settingsList = data
                serializedFile= file
                NoTagsWarningDialog.newInstance(
                    if (minTags > 1) getString(R.string.tag_multiple_friend,minTags) else getString(R.string.tag_a_friend),
                    if (minTags > 1) getString(R.string.desc_multiple_invisible_friends,minTags) else getString(R.string.desc_invisible_friends)
                ).show(supportFragmentManager,"no_tags")
                return
            } else if (minImagesDone.not()) {
                settingsList = data
                serializedFile= file
                NoTagsWarningDialog.newInstance(
                    if (minImages > 1) getString(R.string.add_multiple_image,minTags) else getString(R.string.add_an_image),
                    if (minImages > 1) getString(R.string.add_multiple_image_desc,minTags) else getString(R.string.add_an_image_desc)
                ).show(supportFragmentManager,"no_images")
                return
            } else{
                setResult(RESULT_OK, Intent().apply {
                putExtra(META_INFO, ZapImageInfo(data.resultUri,selectedOverlay?._id,file.path,coverType = selectedOverlay?.type, selectedOverlay?.getAttributesString(),
                    sourceZapId =sourceZapId, sourceCtaSubType = ctaSubType, texts = textArray.toTypedArray()))
            })
            finish()
            }

        } else if (resultCode == RESULT_CANCELED && ((requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT)|| (requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT))) {
            finish()
            Log.d(TAG, "onActivityResult: ")
        }
    }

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

    private fun openEditorForCustomOverlay() {
//        val uri = Uri.parse("android.resource://gg.turnip.android/drawable/default_bg_zap")
//        val stream = contentResolver.openInputStream(uri)
        val selectedOverlayPair =
            AssetUtil.getOverlayForCustomType(baseContext, type, ImglyConfigManager.overlays!!)
        selectedOverlay = selectedOverlayPair?.second
        selectedOverlayPair?.first?.let {
            onImageSelected(it.toUri(), type)
        }
    }

    private fun onImageSelected(selectedImageUri: Uri?, type: Array<String>?) {
        Log.d(MediaCreatorActivity.TAG, "onImageSelected: ")
        if (selectedImageUri == null) {
            Toast.makeText(this,getString(R.string.error), Toast.LENGTH_SHORT).show()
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

        Log.d(MediaCreatorActivity.TAG, "onImageSelected: 2")
        // Start imgly photo editor sdk.
        val settingsList = createPESDKSettingsList(scaledFile?.toUri(),type)
        launchEditor(settingsList)
    }

    private fun launchEditor(settingsList: PhotoEditorSettingsList) {
        PhotoEditorBuilder(this, CustomPhotoEditorActivity::class.java)
            .setSettingsList(settingsList)
            .startActivityForResult(this, PESDK_RESULT_IMAGE_PROCESSED_RESULT)
        settingsList.release()
    }

    @Throws(IOException::class)
    fun getBitmapFromUri(uri: Uri): Bitmap {
        val parcelFileDescriptor = this.getContentResolver().openFileDescriptor(uri, "r")
        val fileDescriptor = parcelFileDescriptor?.getFileDescriptor()
        val image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
        parcelFileDescriptor?.close()
        return image
    }

    var pageViewTimeStamp : Long? = null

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
    }

    companion object {
        const val TAG = "MediaCreatorActivity"
        const val PESDK_RESULT_IMAGE_CAPTURE_RESULT = 1
        const val PESDK_RESULT_IMAGE_PROCESSED_RESULT = 2
        const val META_INFO = "meta_info"
    }

    override fun onBackPressed() {
        Log.d(TAG, "onBackPressed: ")
        super.onBackPressed()
        setResult(RESULT_CANCELED)
        finish()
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

    fun onActionClicked() {

        val settings = createPESDKSettingsList(settingsList!!.sourceUri,type ?: arrayOf())
        if (serializedFile!!.exists()) {
            try {
                // Deserialize JSON file and read it into SettingsList
                IMGLYFileReader(settings).readJson(serializedFile!!)
            } catch (e: IOException) {
                Log.d(MediaCreatorActivity.TAG, "onActionClicked:Error reading serialisation")
            }
        } else {
            Log.d(MediaCreatorActivity.TAG, "onActionClicked: Serialisation file not found")
        }
        launchEditor(settings)
    }
}