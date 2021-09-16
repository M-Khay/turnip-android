package com.rooms.ui.room.roomreactions

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class RoomReactionsPopUp : Balloon.Factory() {

    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.popup_reaction_options)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(true)
        setArrowVisible(false)
        isRtlSupport(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        setBackgroundDrawableResource(R.drawable.ic_reactions_background)
        setBalloonAnimation(BalloonAnimation.CIRCULAR)
        setDismissWhenTouchOutside(true)
        setDismissWhenClicked(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}