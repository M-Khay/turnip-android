package com.rooms.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class DonationCoachmarkRoomParticipant : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.donation_feature_coachmark_for_participant)
        setArrowSize(10)
        setArrowColor(R.color.transparent)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(true)
        setIsVisibleArrow(false)
        setBackgroundDrawableResource(R.drawable.new_feature_coachmark_background)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenClicked(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}