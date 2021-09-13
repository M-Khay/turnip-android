package gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.LifecycleOwner
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class RoomsOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val roomViewModel: RoomsOverlayViewModel
) :
    OverlayPanel {

    private var parentLayout: FrameLayout? = null
    private var roomContentView: View? = null


    init {
        fillContent(view)
    }

    private fun fillContent(view: View): View {
        view.run {
            parentLayout = FrameLayout(context)

            var params = parentLayout!!.layoutParams
            if (params == null) ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).also { params = it }
            parentLayout!!.layoutParams = params

            roomContentView = LayoutInflater.from(context).inflate(R.layout.overlay_room_content,null)

            parentLayout?.addView(roomContentView)
        }
        return parentLayout!!
    }

    override fun getView(): View {
        roomViewModel.setupInitialValue()
        val view =  fillContent(view)
        wireObserver()
        wireListener()
        return view
    }

    private fun wireListener() {

    }

    private fun wireObserver() {

    }
}