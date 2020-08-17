package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.graphics.drawable.Drawable

data class StreamInstalledApp(
    var name: String? = null,
    var packageName: String? = null,
    var icon: Drawable? = null,
    var banner: Drawable? = null
)