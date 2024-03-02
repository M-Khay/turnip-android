package gg.turnip.streamer.utils.ui

import android.content.Context
import androidx.annotation.Keep
import androidx.lifecycle.LifecycleOwner
import com.skydoves.balloon.*
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.BalloonUtils

@Keep
class InfoBarTooltipHelper : Balloon.Factory() {

    override fun create(context: Context, lifecycle: LifecycleOwner?): Balloon {
        return createBalloon(context) {
            setLayout(R.layout.tooltip_infobar)
            setArrowSize(10)
            setArrowColor(R.color.transparent)
            setIsVisibleArrow(false)
           // setArrowPosition(0f)
            setBackgroundColor(R.color.toolTipBackground)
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
}
