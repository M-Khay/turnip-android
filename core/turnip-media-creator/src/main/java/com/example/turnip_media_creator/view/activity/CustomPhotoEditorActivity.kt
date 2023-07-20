package com.example.turnip_media_creator.view.activity

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.annotation.MainThread
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.AssetUtil
import com.example.turnip_media_creator.view.fragment.AddTextDialog
import com.turnipstyle.UiUtil
import gg.turnip.auth.util.AuthPrefsUtil
import kotlinx.android.synthetic.main.activity_media_creator.*
import kotlinx.android.synthetic.main.imgly_activity_photo_editor.*
import kotlinx.android.synthetic.main.whos_zapping_view.*
import ly.img.android.pesdk.annotations.OnEvent
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.state.*
import ly.img.android.pesdk.backend.model.state.layer.ImageStickerLayerSettings
import ly.img.android.pesdk.backend.model.state.layer.SpriteLayerSettings
import ly.img.android.pesdk.ui.activity.PhotoEditorActivity
import ly.img.android.pesdk.ui.model.state.UiConfigOverlay
import ly.img.android.pesdk.ui.model.state.UiStateMenu
import ly.img.android.pesdk.ui.panels.OverlayToolPanel
import ly.img.android.pesdk.ui.panels.TextToolPanel

class CustomPhotoEditorActivity : PhotoEditorActivity() {

    private var imagePickerLauncher: ImagePickerLauncher? = null
    var selectedImageUri: Uri? = null
    var showDialog = true
    var fragment: AddTextDialog? = null
    var whosZappingView: View? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                selectedImageUri = it[0].uri as Uri
                onStickerSelected(ImageSource.create(selectedImageUri))
            }
        }
        setupAdditionalViewItems()
    }

    private fun setupAdditionalViewItems() {
        whosZappingView = LayoutInflater.from(this).inflate(R.layout.whos_zapping_view, null)
        val params = RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
        params.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
        params.topMargin = 32
        rootView.addView(whosZappingView, params)
        val isZappingAnonymously = intent.getBooleanExtra(IS_ZAPPING_ANONYMOUSLY, false)
        setWhosZappingView(isZappingAnonymously, "")

    }

    private fun setWhosZappingView(isAnonymnous: Boolean, overlayVerb: String?) {
//        if (isAnonymnous) {
//            val zappingUser = intent.getStringExtra(ZAPPING_USER_NAME)
//            val zappingUserImage = intent.getStringExtra(ZAPPING_USER_IMAGE)
//            UiUtil.setBoldTextToTextView(
//                "You",
//                getString(
//                    R.string.are_text,
//                    overlayVerb
//                ),
//                zap_action_verb
//            )
//            Glide.with(baseContext).load(AuthPrefsUtil.getPrimaryClubIcon()).transform(CircleCrop())
//                .into(zapper_profile_mine)
//            if (zappingUser.isNullOrEmpty()) {
//                zapper_profile_others.visibility = View.GONE
//                zapper_profile_others_name.visibility = View.GONE
//            }else{
//                Glide.with(baseContext).load(zappingUserImage).transform(CircleCrop())
//                    .into(zapper_profile_others)
//                UiUtil.setBoldTextToTextView(
//                    zappingUser,
//                    "",
//                    zapper_profile_others_name
//                )
//            }
//        } else {
        val zappingUser = intent.getStringExtra(ZAPPING_USER_NAME)
        val zappingUserImage = intent.getStringExtra(ZAPPING_USER_IMAGE)

        Glide.with(baseContext).load(AuthPrefsUtil.getPrimaryClubIcon())
            .transform(CircleCrop())
            .into(zapper_profile_mine)
        if (zappingUser.isNullOrEmpty()) {
            if (overlayVerb.isNullOrEmpty() || overlayVerb.contains("zapping", true)) {
                UiUtil.setBoldTextToTextView(
                    "You",
                    resources?.getString(R.string.user_zapping_with_emoji)?:"are zapping 💥",
                    zap_action_verb
                )
            } else {
                UiUtil.setBoldTextToTextView(
                    "You",
                    getString(
                        R.string.are_text,
                        overlayVerb
                    ),
                    zap_action_verb
                )
            }
            zapper_profile_others.visibility = View.GONE
            zapper_profile_others_name.visibility = View.GONE

        } else {
            UiUtil.setBoldTextToTextView(
                "You",
                resources?.getString(R.string.user_zapping_without_emoji)?:"are zapping",
                zap_action_verb
            )
            zapper_profile_others.visibility = View.VISIBLE
            zapper_profile_others_name.visibility = View.VISIBLE
            UiUtil.setBoldTextToTextView(
                zappingUser,
                "",
                zapper_profile_others_name
            )
            Glide.with(baseContext).load(zappingUserImage).transform(CircleCrop())
                .into(zapper_profile_others)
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
            zappingSecretly.visibility = View.VISIBLE
        }else {
            zappingSecretly.visibility = View.GONE
        }
//        }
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
    internal fun enterToolCallback(menuState: UiStateMenu) {
        if (menuState.currentTool.javaClass == OverlayToolPanel::class.java) {
            // dont hide whos zapping view when showing overlays
            whosZappingView?.visibility = View.VISIBLE
        } else {
            whosZappingView?.visibility = View.GONE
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
    internal fun acceptAndLeaveCallback() {
        whosZappingView?.visibility = View.VISIBLE
    }

    @OnEvent(value = [UiStateMenu.Event.CANCEL_CLICKED], ignoreReverts = true)
    internal fun cancelClicked() {
    }

    @OnEvent(value = [UiStateMenu.Event.CANCEL_AND_LEAVE], ignoreReverts = true)
    internal fun cancelAndLeaveClicked() {
    }


    @OnEvent(value = [UiStateMenu.Event.CLOSE_CLICKED], ignoreReverts = true)
    internal fun closedClickedCallback() {
    }

    @OnEvent(value = [UiStateMenu.Event.LEAVE_AND_REVERT_TOOL], ignoreReverts = true)
    internal fun leaveAndRevertCallback() {
        whosZappingView?.visibility = View.VISIBLE
    }

    @OnEvent(value = [UiStateMenu.Event.LEAVE_TOOL], ignoreReverts = true)
    internal fun leaveToolCallback(menuState: UiStateMenu) {
        whosZappingView?.visibility = View.VISIBLE
    }


    @OnEvent(value = [OverlaySettings.Event.STATE_REVERTED])
    fun stateRevertedCallback(settings: OverlaySettings) {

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