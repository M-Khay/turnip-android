package com.rooms.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class RoomOnboardingCoachMark  : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.room_onboarding_coach_mark_1)
        setArrowSize(10)
        setArrowColor(R.color.transparent)
        setIsVisibleArrow(false)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(false)
        setBackgroundDrawableResource(R.drawable.onbaording_coachmark_background)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        // setBackgroundColorResource .color.colorWhite)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenShowAgain(true)
        setDismissWhenClicked(false)
        setLifecycleOwner(lifecycle)
    }
}