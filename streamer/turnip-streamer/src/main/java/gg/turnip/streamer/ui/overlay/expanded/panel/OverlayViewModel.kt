package gg.turnip.streamer.ui.overlay.expanded.panel

import android.content.Context

interface OverlayViewModel {
    fun setupInitialValue()
    fun parseJSON(data: String)
    fun parseJSON(data: String, context: Context)
}