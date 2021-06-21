package gg.turnip.streamer.ui.overlay.expanded.panel

import android.content.Context

interface OverlayViewModel {
    fun setupInitialValue()
    suspend fun parseJSON(data: String)
    suspend fun parseJSON(data: String, context: Context)
}