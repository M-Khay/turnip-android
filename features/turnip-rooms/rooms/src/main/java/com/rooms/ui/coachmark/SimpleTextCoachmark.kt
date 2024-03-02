package com.rooms.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.ArrowOrientation
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class SimpleTextCoachmark : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.coachmark_simple_text)
        setArrowSize(10)
        setArrowColor(context.resources.getColor(R.color.colorWhite))
        setIsVisibleArrow(true)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(false)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        setBackgroundColorResource( R.color.colorWhite)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenShowAgain(true)
        setDismissWhenClicked(false)
        setLifecycleOwner(lifecycle)
        setArrowOrientation(ArrowOrientation.TOP)
        setArrowPosition(0.85f)
        setOverlayColor(context.resources.getColor(R.color.ef_black_alpha_aa))
    }
}