package gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay

import com.example.turnip_audio.TurnipAudioApi
import com.example.turnip_audio.data.RoomData
import gg.turnip.platform.TurnipPlatformApiImpl

class RoomsOverlayViewModel {

    var roomInfo : RoomData? = null

    fun refreshRoomInfo() {
        roomInfo = TurnipPlatformApiImpl.getApp().getAPI(TurnipAudioApi::class.java)?.getCurrentRoomInfo()
    }
}