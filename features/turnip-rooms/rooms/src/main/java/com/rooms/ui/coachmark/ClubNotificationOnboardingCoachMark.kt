package com.rooms.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class ClubNotificationOnboardingCoachMark  : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.onboarding_club_notifications)
        setArrowSize(10)
        setArrowColor(R.color.transparent)
        setIsVisibleArrow(false)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(true)
        setBackgroundDrawableResource(R.drawable.ic_background_club_notifications)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        setMarginRight(32)
        // setBackgroundColorResource .color.colorWhite)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenShowAgain(true)
        setDismissWhenClicked(true)
        setLifecycleOwner(lifecycle)
        setOverlayColor(context.resources.getColor(R.color.ef_black_alpha_aa))
    }
}