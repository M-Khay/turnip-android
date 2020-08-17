package gg.turnip.streamer.utils.ui

import android.widget.Toast

import android.content.Context
import android.graphics.Color
import androidx.lifecycle.LifecycleOwner
import com.skydoves.balloon.*
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.BalloonUtils
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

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
            isRtlSupport(BalloonUtils.isRtlLayout())
            setArrowPosition(0.5f)
            setArrowConstraints(ArrowConstraints.ALIGN_ANCHOR)
            setArrowOrientation(ArrowOrientation.LEFT)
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

