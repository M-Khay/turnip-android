package com.example.turnip_media_creator.view.activity

import android.content.res.AssetManager
import android.util.Log
import android.view.View
import androidx.annotation.MainThread
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.fragment.AddTextDialog
import ly.img.android.pesdk.annotations.OnEvent
import ly.img.android.pesdk.backend.model.state.AssetConfig
import ly.img.android.pesdk.backend.model.state.LayerListSettings
import ly.img.android.pesdk.backend.model.state.OverlaySettings
import ly.img.android.pesdk.backend.model.state.ProgressState
import ly.img.android.pesdk.backend.model.state.layer.ImageStickerLayerSettings
import ly.img.android.pesdk.ui.activity.PhotoEditorActivity
import ly.img.android.pesdk.ui.model.state.UiConfigOverlay
import ly.img.android.pesdk.ui.model.state.UiConfigText
import ly.img.android.pesdk.ui.model.state.UiStateMenu
import ly.img.android.pesdk.ui.panels.OverlayToolPanel
import ly.img.android.pesdk.ui.panels.TextToolPanel

class CustomPhotoEditorActivity : PhotoEditorActivity() {


    @OnEvent(value = [UiStateMenu.Event.ACCEPT_AND_LEAVE], ignoreReverts = true)
    internal fun someCustomMethodName1() {
        Log.d(TAG, "someCustomMethodName1: ")
        // Without thread annotation the method is called in sync. Depending on the event it's called on the UI/MainThread or a WorkerThread.
    }

    var showDialog = true
    var fragment: AddTextDialog? = null

    @MainThread
    @OnEvent(value = [UiStateMenu.Event.ENTER_TOOL], ignoreReverts = true)
    internal fun someCustomMethodName2() {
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

    @OnEvent(value = [OverlaySettings.Event.STATE_REVERTED])
    fun testEvent(settings: OverlaySettings) {
        Log.d(TAG, "testEvent: ")

    }

    fun removeAddTextView() {
        try {
            findViewById<View>(R.id.container_view).isClickable = false
            supportFragmentManager.beginTransaction().remove(fragment as AddTextDialog).commit()
        } catch (e :Exception) {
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