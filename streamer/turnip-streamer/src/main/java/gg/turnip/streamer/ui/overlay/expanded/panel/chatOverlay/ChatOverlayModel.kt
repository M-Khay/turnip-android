package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import okhttp3.internal.platform.ConscryptPlatform

data class ChatOverlayModel(
    val imgUrl: String,
    val userName: String,
    val chatText: String,
    val platform: String
)