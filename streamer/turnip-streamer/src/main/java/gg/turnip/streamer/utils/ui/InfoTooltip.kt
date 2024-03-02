package gg.turnip.streamer.utils.ui

import android.content.Context
import androidx.lifecycle.LifecycleOwner
import com.skydoves.balloon.ArrowOrientation
import com.skydoves.balloon.Balloon
import com.skydoves.balloon.BalloonAnimation
import com.skydoves.balloon.createBalloon
import com.skydoves.balloon.textForm
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.BalloonUtils

class InfoTooltip(private val messageToShow:String) : Balloon.Factory() {

    override fun create(context: Context, lifecycle: LifecycleOwner?): Balloon {

        val textForm = textForm(context) {
            setText(messageToShow)
            setTextSize(14f)
            setTextColorResource(R.color.color150)
            //  textTypefaceObject(R.font.space_semibold)
        }

        return createBalloon(context) {
            setArrowSize(10)
            setPadding(10)
            setCornerRadius(8f)
            setElevation(4)
            setTextForm(textForm)
            setIsVisibleArrow(BalloonUtils.isRtlLayout())
            setArrowPosition(0.5f)
            setArrowOrientation(ArrowOrientation.START)
            setBackgroundColorResource(R.color.colorWhite)
            setAutoDismissDuration(4000L)
            /* setOnBalloonClickListener {
                 Toast.makeText(context, "dismissed", Toast.LENGTH_SHORT).show()
             }*/
            setDismissWhenClicked(true)
            setDismissWhenShowAgain(true)
            setDismissWhenTouchOutside(false)
            setBalloonAnimation(BalloonAnimation.ELASTIC)
            setLifecycleOwner(lifecycle)
            build()
        }
    }
}

