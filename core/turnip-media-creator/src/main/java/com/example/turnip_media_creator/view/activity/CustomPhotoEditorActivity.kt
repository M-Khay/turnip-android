package com.example.turnip_media_creator.view.activity

import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.activity.viewModels
import androidx.annotation.MainThread
import androidx.core.graphics.drawable.toBitmap
import androidx.core.net.toUri
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DecodeFormat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CategoryCoverDetails
import com.example.turnip_media_creator.data.CoverListForCategoryResponse
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.databinding.WhosZappingViewBinding
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.fragment.AddTextDialog
import com.example.turnip_media_creator.view.fragment.CoverSelectionContainerViewModel
import com.turnipstyle.UiUtil
import gg.turnip.auth.util.AuthPrefsUtil
import ly.img.android.pesdk.annotations.OnEvent
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.OverlayAsset
import ly.img.android.pesdk.backend.model.constant.BlendMode
import ly.img.android.pesdk.backend.model.state.*
import ly.img.android.pesdk.backend.model.state.layer.ImageStickerLayerSettings
import ly.img.android.pesdk.backend.model.state.layer.SpriteLayerSettings
import ly.img.android.pesdk.ui.activity.PhotoEditorActivity
import ly.img.android.pesdk.ui.model.state.UiConfigOverlay
import ly.img.android.pesdk.ui.model.state.UiStateMenu
import ly.img.android.pesdk.ui.panels.OverlayToolPanel
import ly.img.android.pesdk.ui.panels.TextToolPanel
import ly.img.android.pesdk.ui.panels.item.OverlayItem
import ly.img.android.pesdk.ui.widgets.EditorRootView

class CustomPhotoEditorActivity : PhotoEditorActivity() {

    private var imagePickerLauncher: ImagePickerLauncher? = null
    var selectedImageUri: Uri? = null
    var showDialog = true
    var fragment: AddTextDialog? = null
    var whosZappingView: WhosZappingViewBinding? = null
    val coverSelectionContainerViewModel: CoverSelectionContainerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                selectedImageUri = it[0].uri as Uri
                onStickerSelected(ImageSource.create(selectedImageUri))
            }
        }
        setupAdditionalViewItems()
        wireObservers()
        intent.getStringExtra(CATEGORY_ID_FETCH)?.let {
            fetchCoversForCategory(it)
        }
    }

    private fun wireObservers() {
        coverSelectionContainerViewModel.coverListForCategoryResponse.observe(this) { state ->
            when (state) {
                is Success<CoverListForCategoryResponse> -> {
                    //stopLoadingEffectWithShimmer()
                    addCoversForSelection(state.data.data.coverList)
                }

                is Loading -> {
                }

                else -> {
                }
            }
        }
    }

    private fun addCoversForSelection(coverList: List<CategoryCoverDetails>) {
        val overlayList = mutableListOf<OverlayItem>()
        coverList.forEach {
            Glide.with(baseContext)
                .load(it.url)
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
                            val source = ImageSource.create(fileUri)
                            val asset = OverlayAsset(it.coverId,source, BlendMode.NORMAL,1f)
                            stateHandler[AssetConfig::class.java].addAsset(asset)
                            overlayList.add(OverlayItem(it.coverId, it.name, source))

                            if (coverList.size == overlayList.size || overlayList.size == 2) {
                                Log.d(TAG, "onResourceReady: ")
                                stateHandler.getSettingsModel(UiConfigOverlay::class.java).setOverlayList(overlayList)
                            }
                        }
                    }

                })
        }
    }

    fun attachOverlay(config: OverlayAsset) {
        val layerSettings =
            stateHandler.getSettingsModel<LayerListSettings>(LayerListSettings::class.java)
        val spriteLayerSettings = stateHandler.createLayerSettingsModel(
            ImageStickerLayerSettings::class.java, *arrayOf<Any>(config)
        ) as SpriteLayerSettings
        val selectLayer =
            stateHandler.getStateModel(CanvasSettings::class.java).autoSelectSprites
        if (selectLayer) {
            layerSettings.addAndSelectLayer(spriteLayerSettings)
        } else {
            layerSettings.addLayer(spriteLayerSettings)
            stateHandler.getStateModel(UiStateMenu::class.java).goBackwards(false)
        }
    }


    private fun fetchCoversForCategory(it: String) {
        coverSelectionContainerViewModel.getCoverListForCoverCategory(it, pageSize = 30)
    }

    private fun setupAdditionalViewItems() {
        whosZappingView = DataBindingUtil.inflate(LayoutInflater.from(this),R.layout.whos_zapping_view, null, false)
        val params = RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
        params.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
        params.topMargin = 32
        findViewById<EditorRootView>(R.id.rootView).addView(whosZappingView!!.root, params)
        val isZappingAnonymously = intent.getBooleanExtra(IS_ZAPPING_ANONYMOUSLY, false)
        setWhosZappingView(isZappingAnonymously, "")

    }

    private fun setWhosZappingView(isAnonymnous: Boolean, overlayVerb: String?) {
        whosZappingView?.let { zappingView ->
        val zappingUser = intent.getStringExtra(ZAPPING_USER_NAME)
        val zappingUserImage = intent.getStringExtra(ZAPPING_USER_IMAGE)

        Glide.with(baseContext).load(AuthPrefsUtil.getPrimaryClubIcon())
            .transform(CircleCrop())
            .into(zappingView.zapperProfileMine)
        if (zappingUser.isNullOrEmpty()) {
            if (overlayVerb.isNullOrEmpty() || overlayVerb.contains("zapping", true)) {
                UiUtil.setBoldTextToTextView(
                    "You",
                    resources?.getString(R.string.user_zapping_with_emoji)?:"are zapping 💥",
                    zappingView.zapActionVerb
                )
            } else {
                UiUtil.setBoldTextToTextView(
                    "You",
                    getString(
                        R.string.are_text,
                        overlayVerb
                    ),
                    zappingView.zapActionVerb
                )
            }
            zappingView.zapperProfileOthers.visibility = View.GONE
            zappingView.zapperProfileOthersName.visibility = View.GONE

        } else {
            UiUtil.setBoldTextToTextView(
                "You",
                resources?.getString(R.string.user_zapping_without_emoji)?:"are zapping",
                whosZappingView!!.zapActionVerb
            )
            zappingView.zapperProfileOthers.visibility = View.VISIBLE
            zappingView.zapperProfileOthersName.visibility = View.VISIBLE
            UiUtil.setBoldTextToTextView(
                zappingUser,
                "",
                zappingView.zapperProfileOthersName
            )
            Glide.with(baseContext).load(zappingUserImage).transform(CircleCrop())
                .into(zappingView.zapperProfileOthers)
        }
        if(isAnonymnous){
//            val currentText =zap_action_verb.text.toString()
//            var updatedText = currentText.removeRange(currentText.length-3,currentText.length)
//            updatedText = updatedText.replace("You","")
//            UiUtil.setBoldTextToTextView(
//                "You",
//                updatedText,
//                zap_action_verb
//            )
            zappingView.zappingSecretly.visibility = View.VISIBLE
        }else {
            zappingView.zappingSecretly.visibility = View.GONE
        }
        }
    }

    fun onStickerSelected(stickerSource: ImageSource) {
        val stickerAsset = ImageStickerAsset.createTemporaryStickerAsset(stickerSource)
        stateHandler.get(AssetConfig::class.java).addAsset(stickerAsset)
        attachSticker(stickerAsset)
    }


    fun attachSticker(config: ImageStickerAsset) {
        val layerSettings =
            stateHandler.getSettingsModel<LayerListSettings>(LayerListSettings::class.java)
        val spriteLayerSettings = stateHandler.createLayerSettingsModel(
            ImageStickerLayerSettings::class.java, *arrayOf<Any>(config)
        ) as SpriteLayerSettings
        val selectLayer =
            stateHandler.getStateModel(CanvasSettings::class.java).autoSelectSprites
        if (selectLayer) {
            layerSettings.addAndSelectLayer(spriteLayerSettings)
        } else {
            layerSettings.addLayer(spriteLayerSettings)
            stateHandler.getStateModel(UiStateMenu::class.java).goBackwards(false)
        }
    }

    fun launchPicker() {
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

    @MainThread
    @OnEvent(value = [UiStateMenu.Event.ENTER_TOOL], ignoreReverts = true)
    public fun enterToolCallback(menuState: UiStateMenu) {
        if (menuState.currentTool.javaClass == OverlayToolPanel::class.java) {
            // dont hide whos zapping view when showing overlays
            whosZappingView?.root?.visibility = View.VISIBLE
        } else {
            whosZappingView?.root?.visibility = View.GONE
        }
        Log.d(TAG, "someCustomMethodName2: ")
        if (showDialog) {
            showDialog = false
            fragment = AddTextDialog()
            supportFragmentManager.beginTransaction().add(
                R.id.container_view,
                fragment as AddTextDialog
            ).commit()
            findViewById<View>(R.id.container_view).setOnClickListener {
                launchAddText()
                removeAddTextView()
            }
        } else if (fragment != null) {
            removeAddTextView()
        }
        // Method is called on the MainThread. It's in sync for MainThread events and right in the next frame for WorkerThread events.
    }

    @OnEvent(value = [UiStateMenu.Event.ACCEPT_AND_LEAVE], ignoreReverts = true)
    public fun acceptAndLeaveCallback() {
        whosZappingView?.root?.visibility = View.VISIBLE
    }


    @OnEvent(value = [UiStateMenu.Event.LEAVE_AND_REVERT_TOOL], ignoreReverts = true)
    public fun leaveAndRevertCallback() {
        whosZappingView?.root?.visibility = View.VISIBLE
    }

    @OnEvent(value = [UiStateMenu.Event.LEAVE_TOOL], ignoreReverts = true)
    public fun leaveToolCallback(menuState: UiStateMenu) {
        whosZappingView?.root?.visibility = View.VISIBLE
    }

    @OnEvent(OverlaySettings.Event.BACKDROP)
    fun onOverlaySelected(overlaySettings: OverlaySettings, uiConfigOverlay: UiConfigOverlay) {
        val overlay = overlaySettings.overlayAsset // Asset
        if (AssetUtil.isAnonymousOverlay(ImglyConfigManager.overlays, overlay)) {
            val overlayVerb =
                AssetUtil.getZappingVerbFromOverlay(ImglyConfigManager.overlays, overlay)
            setWhosZappingView(true, "")
        } else {
            val overlayVerb =
                AssetUtil.getZappingVerbFromOverlay(ImglyConfigManager.overlays, overlay)
            setWhosZappingView(false, overlayVerb)
        }
    }

    fun removeAddTextView() {
        try {
            findViewById<View>(R.id.container_view).isClickable = false
            supportFragmentManager.beginTransaction().remove(fragment as AddTextDialog).commit()
        } catch (e: Exception) {
            Log.e(TAG, "removeAddTextView: ", e)
        }
        fragment = null
    }

    @OnEvent(ProgressState.Event.EXPORT_START)
    fun onExportStarted(settings: LayerListSettings) {
        editorPreview.onResume()
        Log.d(TAG, "onExportStarted: ")
        // log all the added sticker ids
        settings.layerSettingsList.forEach {
            (it as? ImageStickerLayerSettings)?.stickerConfig?.id?.also {
                Log.d("Catalog", it)
            }
        }
    }

    fun launchAddText() {
        stateHandler[UiStateMenu::class].openMainTool(TextToolPanel.TOOL_ID)
    }

    fun openCoverTool() {
        if (ImglyConfigManager.openCoverTool) {
            stateHandler[UiStateMenu::class].openMainTool(OverlayToolPanel.TOOL_ID)
        }

    }


    companion object {
        const val TAG = "CustomPhotoEditor"
    }
}