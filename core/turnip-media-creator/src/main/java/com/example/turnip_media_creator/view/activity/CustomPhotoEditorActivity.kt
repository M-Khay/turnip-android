package com.example.turnip_media_creator.view.activity

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.annotation.MainThread
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.esafirm.imagepicker.features.*
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.ImglyConfigManager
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
//        whosZappingView.layoutParams
        val params =  RelativeLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.CENTER_HORIZONTAL, RelativeLayout.TRUE);
        params.addRule(RelativeLayout.ALIGN_PARENT_TOP, RelativeLayout.TRUE);
        params.topMargin = 56
        rootView.addView(whosZappingView,params)

        val zappingUser = intent.getStringExtra(ZAPPING_USER)
        UiUtil.setBoldTextToTextView(
            AuthPrefsUtil.getPrimaryClubName(),
            if (zappingUser.isNullOrEmpty()) getString(R.string.user_zapping) else getString(
                R.string.user_zapping_back,
                zappingUser
            ),
            zapper_name
        )
        Glide.with(baseContext).load(AuthPrefsUtil.getPrimaryClubIcon()).transform(CircleCrop()).into(zapper_profile)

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
        val selectLayer = stateHandler.getStateModel(CanvasSettings::class.java).autoSelectSprites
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
    internal fun enterToolCallback() {
        whosZappingView?.visibility = View.GONE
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
    internal fun leaveToolCallback() {
        whosZappingView?.visibility = View.VISIBLE
    }




    @OnEvent(value = [OverlaySettings.Event.STATE_REVERTED])
    fun stateRevertedCallback(settings: OverlaySettings) {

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