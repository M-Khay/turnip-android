package gg.turnip.streamer.ui.coachmark

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.BalloonUtils

class AudioIssueCoachmark : Balloon.Factory() {
    override fun create(context: Context, lifecycle: LifecycleOwner?) = createBalloon(context) {
        setLayout(R.layout.audio_issue_coachmark)
        setArrowSize(10)
        setArrowColor(R.color.transparent)
        setIsVisibleArrow(false)
        // setArrowPosition(0f)
        setBackgroundDrawableResource(R.drawable.background_audio_issue_coachmark)
        setRtlSupports(BalloonUtils.isRtlLayout())
        setCornerRadius(10f)
        setElevation(6)
        // setBackgroundColorResource .color.colorWhite)
        setBalloonAnimation(BalloonAnimation.ELASTIC)
        setDismissWhenTouchOutside(true)
        setDismissWhenShowAgain(true)
        setLifecycleOwner(lifecycle)
    }
}