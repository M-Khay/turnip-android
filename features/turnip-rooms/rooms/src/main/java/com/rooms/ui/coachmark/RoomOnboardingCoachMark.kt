package com.rooms.ui.coachmark

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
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
        setArrowVisible(false)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(false)
        setBackgroundDrawableResource(R.drawable.onbaording_coachmark_background)
        isRtlSupport(BalloonUtils.isRtlLayout())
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