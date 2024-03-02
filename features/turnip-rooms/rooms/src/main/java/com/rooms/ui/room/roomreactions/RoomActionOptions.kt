package com.rooms.ui.room.roomreactions

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class RoomActionOptions : Balloon.Factory() {

    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.balloon_room_action_options)
        setIsVisibleOverlay(false)
        setDismissWhenOverlayClicked(true)
        setIsVisibleArrow(false)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(0)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenClicked(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}