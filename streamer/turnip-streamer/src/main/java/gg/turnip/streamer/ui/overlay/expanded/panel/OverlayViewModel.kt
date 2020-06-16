package gg.turnip.streamer.ui.overlay.expanded.panel

interface OverlayViewModel {
    fun setupInitialValue()
    fun parseJSON(data: String)
}