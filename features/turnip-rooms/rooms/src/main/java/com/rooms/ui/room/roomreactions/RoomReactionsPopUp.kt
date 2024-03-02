package com.rooms.ui.room.roomreactions

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class RoomReactionsPopUp(val admin : Boolean) : Balloon.Factory() {

    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.popup_reaction_options)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(true)
        setIsVisibleArrow(false)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        setBackgroundDrawableResource(if (admin) R.drawable.ic_reactions_background_admin else R.drawable.ic_reactions_background)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenClicked(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}