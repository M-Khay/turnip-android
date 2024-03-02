package gg.turnip.streamer.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.BalloonUtils

class CustomOverlayCoachmark : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.new_gif_overlay_coarchmark)
        setIsVisibleOverlay(true)
        setDismissWhenOverlayClicked(true)
        setBackgroundColorResource(R.color.transparent)
        setIsVisibleArrow(false)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setElevation(6)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenClicked(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}