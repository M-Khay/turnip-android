package com.example.turnip_media_creator.view.activity

import android.util.Log
import androidx.annotation.MainThread
import ly.img.android.pesdk.annotations.OnEvent
import ly.img.android.pesdk.ui.activity.PhotoEditorActivity
import ly.img.android.pesdk.ui.model.state.UiStateMenu

class CustomPhotoEditorActivity : PhotoEditorActivity() {

    @OnEvent(value = [UiStateMenu.Event.ACCEPT_AND_LEAVE], ignoreReverts = true)
    internal fun someCustomMethodName1(){
        Log.d(TAG, "someCustomMethodName1: ")
        // Without thread annotation the method is called in sync. Depending on the event it's called on the UI/MainThread or a WorkerThread.
    }

    @OnEvent(value = [UiStateMenu.Event.ENTER_GROUND,UiStateMenu.Event.SAVE_CLICKED,UiStateMenu.Event.REFRESH_PANEL], ignoreReverts = true)
    internal fun someCustomMethodName3(){
        Log.d(TAG, "someCustomMethodName1: ")
        // Without thread annotation the method is called in sync. Depending on the event it's called on the UI/MainThread or a WorkerThread.
    }

    @MainThread
    @OnEvent(value = [UiStateMenu.Event.ENTER_TOOL], ignoreReverts = true)
    internal fun someCustomMethodName2(){
        Log.d(TAG, "someCustomMethodName2: ")
        // Method is called on the MainThread. It's in sync for MainThread events and right in the next frame for WorkerThread events.
    }

    companion object {
        const val TAG = "CustomPhotoEditor"
    }
}