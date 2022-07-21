package com.rooms.ui.zap.adapter

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.example.rooms_ui.R
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.utils.BalloonUtils

class ZapOptionsFloatingMenu : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.delete_zap_layout)
        setArrowSize(10)
        setArrowVisible(false)
        // setArrowPosition(0f)
        isRtlSupport(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)

        // setBackgroundColorResource .color.colorWhite)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}
