package gg.turnip.streamer.ui.streamSetup.streamView.model

import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBar
import gg.turnip.streamer.ui.streamSetup.streamView.OverlayBannerType

data class StreamSelections(val micEnabled : Boolean?, val camEnabled : Boolean?,val overlayBannerType: OverlayBannerType?, val infoBar: InfoBar?, val customBanner: CustomBanner?)
