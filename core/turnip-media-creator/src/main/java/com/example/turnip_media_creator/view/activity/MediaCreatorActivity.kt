package com.example.turnip_media_creator.view.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.*
import android.graphics.drawable.Drawable
import android.hardware.camera2.*
import android.media.*
import android.net.Uri
import android.os.*
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.camera.core.ImageCapture.*
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.*
import com.example.turnip_media_creator.databinding.ActivityMediaCreatorBinding
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.AssetUtil.configureOverlay
import com.example.turnip_media_creator.view.SmartStickerForTagging
import com.example.turnip_media_creator.view.fragment.*
import com.example.turnip_media_creator.view.fragment.CoverListForCategoryFragment.CoverListForCategoryFragmentListener
import com.example.turnip_media_creator.view.getFonts
import com.example.turnip_media_creator.view.getToolsList
import com.example.turnip_media_creator.view.getToolsListCustomOverlayZap
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import com.google.gson.JsonObject
import gg.turnip.analytics.ScreenViewEventsLogger
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants.CAMERA_FRAME_CATEGORY_ID
import gg.turnip.auth.util.Constants.TEXT_COVER_CATEGORY_ID
import gg.turnip.auth.util.Prefs
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.layer.TextGlLayer
import ly.img.android.pesdk.backend.model.EditorSDKResult
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.MultiImageStickerAsset
import ly.img.android.pesdk.backend.model.config.OverlayAsset
import ly.img.android.pesdk.backend.model.constant.BlendMode
import ly.img.android.pesdk.backend.model.state.*
import ly.img.android.pesdk.ui.activity.PhotoEditorBuilder
import ly.img.android.pesdk.ui.model.state.*
import ly.img.android.pesdk.ui.panels.item.*
import ly.img.android.pesdk.ui.utils.PermissionRequest
import ly.img.android.serializer._3.IMGLYFileReader
import ly.img.android.serializer._3.IMGLYFileWriter
import java.io.*
import java.util.*


const val ZAPPING_USER_NAME = "zapping_user_name"
const val ZAPPING_USER_IMAGE = "zapping_user_image"
const val IS_ZAPPING_ANONYMOUSLY = "is_zapping_anonymously"
const val OVERLAY_FILTERS = "overlay_filers"
const val DEFAULT_TAB = "default_tab"
const val ADDITIONAL_PARAMS = "additionalParams"
const val CATEGORY_ID_FETCH = "fetch_category_id"

class MediaCreatorActivity : FragmentActivity(), PermissionRequest.Response {
    
    var settingsList: EditorSDKResult? = null
    var serializedFile: File? = null
    
    lateinit var mBinding: ActivityMediaCreatorBinding
    var selectedOverlay: CategoryCoverDetails? = null
    var selectedOverlayCategoryId: String? = null
    
    var mAdapter: MediaSelectTabAdapter? = null

    var imageInputOverlay: CategoryCoverDetails? = null
    var parentZapBackId: String? = null
    var allowedModules : String? = null
    val aiCoverCreatorViewModel: AICoverCreatorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_media_creator)
        actionBar?.hide()
        logFeedViewEvent()
        wireObservers()
        initView()
        aiCoverCreatorViewModel.getCustomStickers()
    }


    private fun wireObservers() {
        aiCoverCreatorViewModel.coverDetails.observe(this) {
            when (it) {
                is Success<CoverDetailsResponse> -> {
                    onOverlayForTextSelected(
                        it.data.data,
                        coverProperty = "text_based_cover",
                        imageInput = "",
                        overlaysToShow = null
                    )
                }

                is Loading -> {
                }

                else -> {}
            }
        }

        aiCoverCreatorViewModel.customStickers.observe(this) {
            when (it) {
                is gg.turnip.streamer.network.remote.Success<CustomZapAssetsResponse> -> {
                    ImglyConfigManager.stickers = it.data.data.stickers
                }
                else -> {
                    //do nothing
                }
            }
        }
    }

    private fun initView() {
        
        
        var tab: String? = null
        var coverCategory: String? = null
        var coverCategoryId: String? = null
        var coverClassId: String? = null
        var coverId: String? = null
        var cameraTabWithFrontCamera: Boolean = false
        intent.getStringExtra(ADDITIONAL_PARAMS)?.let {
            it.split("&").forEach { config ->
                val keyParms = config.split("=")
                if (keyParms.size == 2) {
                    when (keyParms.first()) {
                        "tab" -> {
                            tab = keyParms.last()
                        }
                        "cameraTab" -> {
                            if (keyParms.last() == "front") {
                                cameraTabWithFrontCamera = true
                            }
                        }
                        
                        "coverId" -> {
                            coverId = keyParms.last()
                        }
                        
                        "coverCategory" -> {
                            coverCategory = keyParms.last()
                        }
                        
                        "coverClassId" -> {
                            coverClassId = keyParms.last()
                        }
                        
                        "coverCategoryId" -> {
                            coverCategoryId = keyParms.last()
                        }
                        "zapBackParentId" -> {
                            parentZapBackId = keyParms.last()
                        }
                        "allowedModules" -> {
                            allowedModules = keyParms.last()
                        }
                    }
                }
            }
        }
        coverCategoryId?.let {
            openCoverListForCategoryId(it)
            return
        // don't go further, user has came on this screen from deeplink or widget click
        // and so we take them to cover list for category page.
        }
        
        val tabOptions = getTabOptions(coverClassId)
        mAdapter = MediaSelectTabAdapter(this, tabOptions.second)
        mBinding.fragmentViewPager.adapter = mAdapter
        mBinding.fragmentViewPager.isUserInputEnabled = false
        
        val cameraFragment: CameraCaptureFragment? =
            mAdapter!!.getFragmentAt(mAdapter!!.getCameraFragmentIndex()) as? CameraCaptureFragment
        mBinding.cancelImagePreview.setOnClickListener {
            imageInputOverlay = null
            mBinding.tabsContainerLayout.visibility = View.VISIBLE
            mBinding.cancelImagePreview.visibility = View.GONE
            cameraFragment?.onCoverSelected(null)
        }
        TabLayoutMediator(
            mBinding.tabLayout,
            mBinding.fragmentViewPager,
            true,
            false
        ) { tab, position ->
            tab.text = tabOptions.first[position]
        }.attach()
        
        mBinding.fragmentViewPager.post {
            mBinding.fragmentViewPager.setCurrentItem(
                getTabIndex(
                    tab ?: intent.getStringExtra(
                        DEFAULT_TAB
                    )
                ), false
            )
        }


        coverId?.trim()?.let { id ->
            aiCoverCreatorViewModel.getCoverDetails(id,baseContext)
        }

        coverCategory?.let {
            tabOptions.second.firstOrNull { it is CoverBackgroundFragment }?.let { fragment ->
                (fragment as CoverBackgroundFragment).setCategorySelected(it)
            }
        }

        if (cameraTabWithFrontCamera) {
            cameraFragment?.startAsFrontCamera()
        }

//        coverClassId?.let {
//            tabOptions.second.firstOrNull { it is CoverSelectionContainerFragment }
//                ?.let { fragment ->
//                    (fragment as CoverSelectionContainerFragment).openCoverClassForId(it)
//                }
//        }
//
    }
    
    private fun openCoverListForCategoryId(categoryId: String) {
        CoverListForCategoryFragment.newInstance(categoryId,  "", "",
            object : CoverListForCategoryFragmentListener{
                override fun onCoverListForCategoryDialogFragmentClosed() {
                    finish()
                }
                
                override fun onCoverListForCategoryDialogFragmentOpened() {
                }
                
            })
            .show(supportFragmentManager, "CoverListForCategoryFragment")
    }
    
    private fun getTabIndex(tab: String?): Int {
        return when (tab) {
            "covers" -> 0
            "camera" -> 1
            "text" -> 2
            else -> 0
        }
    }
    
    private fun getTabOptions(
        preSelectedCoverClassId: String?,
    ): Pair<List<String>, List<Fragment>> {
        val tabNames = mutableListOf<String>()
        val tabFragments = mutableListOf<Fragment>()
        
        tabNames.add("Covers")
//        tabFragments.add(CoverBackgroundFragment())
        tabFragments.add(
            CoverSelectionContainerFragment.newInstance(
                preSelectedCoverClassId,
            )
        )
        
        tabNames.add("Camera")
        tabFragments.add(CameraCaptureFragment())
        
        tabNames.add("Text")
        tabFragments.add(TextBackgroundFragment())
        
        return Pair(tabNames, tabFragments)
    }
    
    // Create a empty new SettingsList and apply the changes on this reference.
    // If you have included our asset Packs and you want to use our default UI you also need to add them to the UI config,
    // otherwise they are only available for the backend link serialisation.
    // See the specific feature sections of our guides if you want to know how to add your own assets.
    private fun createPESDKSettingsList(
        selectedImageUri: Uri?,
        coverProperty: String,
        imageInput: String,
        overlaysToShow: List<CategoryCoverDetails>?
    ): PhotoEditorSettingsList {
        
        val settings = PhotoEditorSettingsList(true)
            .configure<UiConfigText> {
                it.setFontList(getFonts())
            }.configure<PhotoEditorSaveSettings> {
                it.setOutputToGallery(Environment.DIRECTORY_PICTURES)
            }.configure<UiConfigMainMenu> {
                if (allowedModules == null) {
                    it.setToolList(getToolsList())

                } else {
                    val listOfModules = allowedModules!!.split(",").toTypedArray()
                    it.setToolList(getToolsListCustomOverlayZap(listOfModules))
                }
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
                
            }.configure<BrushSettings> {
                it.brushSize = 0.01f
            }
        
        selectedImageUri?.let { uri ->
            settings.configure<LoadSettings> {
                it.source = uri
            }
        }
        if (imageInputOverlay != null) {
            settings.configure<OverlaySettings> {
                it.overlayAsset = OverlayAsset(
                    imageInputOverlay!!.name,
                    ImageSource.create(Uri.parse(imageInputOverlay!!.url)),
                    BlendMode.NORMAL,
                    1f
                )
                it.intensity = 1f
            }
        }
        
        cProperty = coverProperty
        iInput = imageInput
//        overlaysToShow?.let {
//            overlaysConfigured = it
//        }
        MediaCreatorEventLogger(baseContext).trackOpenEditor(
            coverProperty, imageInput,
            coverId = imageInputOverlay?.coverId ?: selectedOverlay?.coverId ?: "",
            coverType = imageInputOverlay?.coverType ?: selectedOverlay?.coverType ?: "",
            anonymous = imageInputOverlay?.anonymous?.toString() ?: selectedOverlay?.anonymous?.toString() ?:"false"
        )
        
        if (overlaysToShow == null) {
            configureZapOverlays(settings)
        } else {
            configureSelectedOverlays(settings, overlaysToShow)
        }
        configureStickers(settings)
        TextGlLayer.ALLOW_SYSTEM_EMOJI = true
        TextGlLayer.BOUNDING_BOX_WIDTH_AUTO_FIT = false
        return settings
    }
    
    private fun configureSelectedOverlays(
        settings: PhotoEditorSettingsList,
        overlaysToShow: List<CategoryCoverDetails>?
    ) {
        AssetUtil.configureSelectedOverlay(settings, overlaysToShow, baseContext)
        
    }
    
    private var cProperty: String? = null
    private var iInput: String? = null

    private var overlaysConfigured: List<CategoryCoverDetails>? = null

    private fun configureZapOverlays(settings: PhotoEditorSettingsList) {
            configureOverlay(
                settings,
                overlaysConfigured,
                this,
                onlyImageCovers = ((imageInputOverlay == null && selectedOverlay == null) || imageInputOverlay?.imageRequired == true ||  selectedOverlay?.imageRequired == true)
            )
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
    
    @SuppressLint("StringFormatMatches")
    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        
        super.onActivityResult(requestCode, resultCode, intent)
        
        if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT) {
            // retrieve user selected Image.
            
            val data = EditorSDKResult(intent!!)
            
            val selectedImageUri = data.resultUri
            
            Log.i("PESDK", "Selected image is located here ${selectedImageUri}")
            
            onImageSelected(selectedImageUri, "non_image_non_text_cover", "camera", null)
            
            
        } else if (resultCode == RESULT_OK && requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) {
            val data = EditorSDKResult(intent!!)
            val overlayData = data.settingsList[OverlaySettings::class.java].overlayAsset
            val coverAsset = selectedOverlay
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
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }


            val minTags = coverAsset?.minimumTagCount?.toInt() ?: 0
            val minImages = coverAsset?.minimumImageCount?.toInt() ?: 0
            var minTagsDone = minTags == 0
            var minImagesDone = minImages == 0
            val textArray: MutableList<String> = mutableListOf()
            val metaDataObject = Gson().fromJson(imageMetadata.toString(), JsonObject::class.java)
            
            try {
                var tagsAdded = 0
                var imageAdded = 0
                val array =
                    metaDataObject.get("assetLibrary").asJsonObject.get("assets").asJsonObject.get("stickers").asJsonArray
                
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
                Log.e(CustomOverlayZapActivity.TAG, "onActivityResult: ", e)
            }
            
            try {
                metaDataObject.get("operations").asJsonArray.forEach {
                    if (it.asJsonObject.get("type").asString == "sprite") {
                        it.asJsonObject.get("options").asJsonObject.get("sprites").asJsonArray.forEach { element ->
                            if (element.asJsonObject.get("type").asString == "text") {
                                val text =
                                    element.asJsonObject.get("options").asJsonObject.get("text").asString
                                textArray.add(text)
                            }
                            
                        }
                    }
                }
                
            } catch (e: Exception) {
            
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
                            selectedOverlay?.coverId,
                            selectedOverlayCategoryId,
                            file.path,
                            selectedOverlay?.coverType,
                            "",
                            null,
                            null,
                            texts = textArray.toTypedArray(),
                            parentZapBackId = parentZapBackId
                        )
                    )
                })
                finish()
            }
            // send result back to our app activity that started imgly.
            
        } else if (resultCode == RESULT_CANCELED && ((requestCode == PESDK_RESULT_IMAGE_PROCESSED_RESULT) || (requestCode == PESDK_RESULT_IMAGE_CAPTURE_RESULT))) {
            Log.d(TAG, "onActivityResult: ")
        } else if (resultCode == RESULT_OK && requestCode == CREATE_AI_COVER_RESULT) {
            setResult(RESULT_OK, intent)
            finish()
        }
    }
    
    fun onCameraImageSelected(
        selectedImageUri: Uri?,
        coverProperty: String,
        imageInput: String,
        overlaysToShow: MutableList<CategoryCoverDetails>?
    ) {
        if (imageInputOverlay == null) {
            overlaysConfigured  = null
        }
        selectedOverlay = null
        onImageSelected(selectedImageUri, coverProperty,imageInput, overlaysToShow)
    }
    
    fun onImageSelected(
        selectedImageUri: String,
        coverProperty: String,
        imageInput: String,
        overlaysToShow: List<CategoryCoverDetails>?,
        isZappingAnonymously: Boolean = false
    ) {

        Glide.with(baseContext)
            .load(selectedImageUri)
            .format(DecodeFormat.PREFER_ARGB_8888)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(object : CustomTarget<Drawable>() {
                override fun onLoadFailed(errorDrawable: Drawable?) {
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                }

                override fun onResourceReady(
                    resource: Drawable,
                    transition: Transition<in Drawable>?
                ) {
                    val tempFile = MediaUtil.bitmapToFileInInternalStorage(
                        resource.toBitmap(),
                        baseContext
                    )

                    tempFile?.toUri()?.let { fileUri ->
                        onImageSelected(fileUri,coverProperty,imageInput,overlaysToShow,isZappingAnonymously)
                    }

                    // Start imgly photo editor sdk.
//                    val settingsList =
//                        createPESDKSettingsList(
//                            Uri.parse(),
//                            coverProperty,
//                            imageInput,
//                            overlaysToShow
//                        )
//                    launchEditor(settingsList, isZappingAnonymously)
                }
            })
    }

    fun onImageSelected(
        selectedImageUri: Uri?,
        coverProperty: String,
        imageInput: String,
        overlaysToShow: List<CategoryCoverDetails>?,
        isZappingAnonymously: Boolean = false
    ) {
        Log.d(TAG, "onImageSelected: ")
        overlaysConfigured = overlaysToShow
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
        val settingsList =
            createPESDKSettingsList(scaledFile?.toUri(), coverProperty, imageInput, overlaysToShow)
        launchEditor(settingsList, isZappingAnonymously)
    }
    
    private fun launchEditor(
        settingsList: PhotoEditorSettingsList,
        isZappingAnonymously: Boolean = false
    ) {
        val photoEditorIntent = Intent(this, CustomPhotoEditorActivity::class.java)
        val zappingUserName = intent.getStringExtra(ZAPPING_USER_NAME)
        val zappingUserImage = intent.getStringExtra(ZAPPING_USER_IMAGE)
        photoEditorIntent.putExtra(ZAPPING_USER_NAME, zappingUserName)
        photoEditorIntent.putExtra(ZAPPING_USER_IMAGE, zappingUserImage)
        photoEditorIntent.putExtra(IS_ZAPPING_ANONYMOUSLY, isZappingAnonymously)
        if (overlaysConfigured.isNullOrEmpty()) {
            photoEditorIntent.putExtra(CATEGORY_ID_FETCH, if (selectedOverlay?.textCover == true) Prefs.getString( TEXT_COVER_CATEGORY_ID) else selectedOverlayCategoryId ?: Prefs.getString(CAMERA_FRAME_CATEGORY_ID ))
        }
        PhotoEditorBuilder(photoEditorIntent)
            .setSettingsList(settingsList)
            .startActivityForResult(this, PESDK_RESULT_IMAGE_PROCESSED_RESULT)
        settingsList.release()
    }
    
    
    var pageViewTimeStamp: Long? = null
    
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
        const val CREATE_AI_COVER_RESULT = 77
        const val META_INFO = "meta_info"
        const val AI_COVER_INFO = "ai_cover_info"
        const val COVER_TYPE = "cover_type"
        const val COVER_URL = "cover_url"
        const val COVER_THUMBNAIL_URL = "thumbnail_url"
        const val PARENT_ZAP_BACK_ID = "parentZapBackId"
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
    
    
    fun onActionClicked() {
        val settings = createPESDKSettingsList(
            settingsList!!.sourceUri,
            cProperty ?: "",
            iInput ?: "",
            overlaysConfigured
        );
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
        //parent_container.visibility = View.VISIBLE
    }
    
    fun onOverlayForTextSelected(
        asset: CategoryCoverDetails?,
        coverProperty: String,
        imageInput: String,
        overlaysToShow: MutableList<CategoryCoverDetails>?
    ) {
        imageInputOverlay = null
        overlaysConfigured = overlaysToShow
        asset?.let {
            if (asset.imageRequired) {
                val cameraFragmentIndex: Int = mAdapter!!.getCameraFragmentIndex()
                mBinding.fragmentViewPager.setCurrentItem(cameraFragmentIndex, false)
                imageInputOverlay = asset
                mBinding.cancelImagePreview.visibility = View.VISIBLE
                mBinding.tabsContainerLayout.visibility = View.GONE
                (mAdapter!!.getFragmentAt(cameraFragmentIndex) as? CameraCaptureFragment)?.onCoverSelected(
                    asset
                )
            } else {

                selectedOverlay = it
                onImageSelected(it.url, coverProperty,imageInput, overlaysToShow)
            }
        }
    }
    
    fun onoverlayForAiZapCreated(
        aiProperties: AiProperties?,
        categoryId: String?,
        coverId: String,
        coverType: String?,
        coverUrl: String?,
        coverThumbnailUrl: String?
    ) {
        startActivityForResult(Intent(this, AICoverCreatorActivity::class.java).apply {
            putExtra("data", aiProperties)
            putExtra("coverId", coverId)
            putExtra("categoryId", categoryId)
            putExtra(COVER_TYPE, coverType)
            putExtra(COVER_URL, coverUrl)
            putExtra(COVER_THUMBNAIL_URL, coverThumbnailUrl)
            putExtra(PARENT_ZAP_BACK_ID, parentZapBackId)
        }, CREATE_AI_COVER_RESULT)
        /*  startActivityForResult(Intent(this, AICoverCreatorActivity::class.java).apply {
              putExtra("categoryId", categoryId)
          }, CREATE_AI_COVER_RESULT)*/
    }
    
    fun onOverlayForZapSelected(
        asset: CategoryCoverDetails?,
        categoryId: String?,
        coverProperty: String,
        imageInput: String,
        overlaysToShow: List<CategoryCoverDetails>?,
        isZappingAnonymously: Boolean
    ) {
        imageInputOverlay = null
        overlaysConfigured = overlaysToShow
        asset?.let {
            if (asset.aiCover) {
                /*startActivityForResult(Intent(this, AICoverCreatorActivity::class.java).apply {
                    putExtra("data", asset.first.aiProperties)
                    putExtra("coverId", asset.first._id)
                    putExtra("categoryId", categoryId)
                    putExtra(COVER_TYPE, asset.first.type)
                    putExtra(COVER_URL, asset.first.url)
                    putExtra(COVER_THUMBNAIL_URL, asset.second)
                }, CREATE_AI_COVER_RESULT) */
            } else if (asset.imageRequired) {
                mBinding.fragmentViewPager.currentItem = 1
                imageInputOverlay = asset
                selectedOverlayCategoryId = categoryId
                (mAdapter!!.getFragmentAt(1) as CameraCaptureFragment).onCoverSelected(asset)
            } else {
                selectedOverlay = it
                selectedOverlayCategoryId = categoryId
                onImageSelected(
                    it.url,
                    coverProperty,
                    imageInput,
                    overlaysToShow,
                    isZappingAnonymously
                )
            }
        }
    }
    
    
    fun getCoverFragment(): CoverBackgroundFragment? {
        return mAdapter?.getCoverFragment()
    }
    
}

class MediaSelectTabAdapter(activity: FragmentActivity, val list: List<Fragment>) :
    FragmentStateAdapter(activity) {
    
    fun getFragmentAt(index: Int): Fragment {
        return list[index]
    }
    
    override fun getItemCount(): Int {
        return list.size
    }
    
    override fun createFragment(position: Int): Fragment {
        return list[position]
    }
    
    fun getCameraFragmentIndex(): Int {
        return list.indexOfFirst { it is CameraCaptureFragment }
    }
    
    fun getCoverFragment(): CoverBackgroundFragment? {
        return list.firstOrNull { it is CoverBackgroundFragment } as CoverBackgroundFragment?
    }
    
}