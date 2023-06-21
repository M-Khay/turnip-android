package com.example.turnip_media_creator.view.customTool.addFromGallery

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.view.View
import androidx.annotation.Keep
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.view.activity.CustomPhotoEditorActivity
import ly.img.android.pesdk.backend.model.state.OverlaySettings
import ly.img.android.pesdk.ui.model.data.PanelData
import ly.img.android.pesdk.ui.model.data.TitleData
import ly.img.android.pesdk.ui.model.state.UiState
import ly.img.android.pesdk.ui.model.state.UiStateMenu
import ly.img.android.pesdk.ui.panels.AbstractToolPanel
import ly.img.android.pesdk.ui.panels.TextToolPanel
import ly.img.android.pesdk.utils.SetHardwareAnimatedViews

@Keep
class AddFromGalleryPanel(stateHandler: ly.img.android.pesdk.backend.model.state.manager.StateHandler) : AbstractToolPanel(stateHandler) {

    companion object {

        const val TOOL_ID = "addFromGallery"

        // This is needed to load the init block
        fun initAndGetToolId(): String {
            return TOOL_ID
        }

        init {
            // Add Panel to the definition list
            UiState.addPanel(PanelData(TOOL_ID, AddFromGalleryPanel::class.java))
            UiState.addTitle(TitleData(TOOL_ID, R.string.add_from_gallery_title))
        }
    }

    override fun onAttached(context: Context, panelView: View) {
        super.onAttached(context, panelView)
        stateHandler[UiStateMenu::class].openMainMenu()
        (activity as CustomPhotoEditorActivity).launchPicker()
    }

    override fun getLayoutResource(): Int = R.layout.activity_test

    override fun getHistorySettings() = arrayOf(OverlaySettings::class.java)

    override fun createShowAnimator(panelView: View) = AnimatorSet().also {
        it.playTogether(
            ObjectAnimator.ofFloat(panelView, "alpha", 0f, 1f),
            ObjectAnimator.ofFloat(panelView, "translationY", panelView.height.toFloat(), 0f)
        )
        it.addListener(SetHardwareAnimatedViews(panelView))
        it.duration = ANIMATION_DURATION.toLong()
    }

    override fun createExitAnimator(panelView: View) = AnimatorSet().also {
        it.playTogether(
            ObjectAnimator.ofFloat(panelView, "alpha", 1f, 0f),
            ObjectAnimator.ofFloat(panelView, "translationY", 0f, panelView.height.toFloat())
        )
        it.addListener(SetHardwareAnimatedViews(panelView))
        it.duration = ANIMATION_DURATION.toLong()
    }

    override fun onDetached() {}
}
