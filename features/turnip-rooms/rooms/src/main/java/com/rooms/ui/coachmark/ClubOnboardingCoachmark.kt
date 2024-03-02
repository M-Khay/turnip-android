package com.rooms.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class ClubOnboardingCoachmark  : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.club_onboarding_coach_mark_1)
        setArrowSize(10)
        setArrowColor(R.color.transparent)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(false)
        setIsVisibleArrow(false)
        setBackgroundDrawableResource(R.drawable.onbaording_coachmark_background)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(false)
        setDismissWhenClicked(false)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}