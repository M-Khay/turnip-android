package gg.turnip.streamer.ui.overlay.expanded.panel.roomsOverlay

import android.view.View
import android.widget.FrameLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayAdapter
import gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay.EffectsOverlayModel
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.ui.MarginItemDecoration

class RoomsOverlayPanel(
    private val view: FrameLayout,
    private val effects: ArrayList<EffectsOverlayModel>
) :
    OverlayPanel {

    private var recyclerView: RecyclerView? = null

    init {
        fillContent(view)
        /*     view.findViewById<TextView>(R.id.tvTitle).apply {
                 this.text = context.getString(R.string.effects)
             }*/
    }

    private fun fillContent(view: View): View {
        view!!.run {
            recyclerView = RecyclerView(context)
            recyclerView?.run {
                if (adapter == null) {
                    layoutManager = GridLayoutManager(
                        context, 3
                    )
                    itemAnimator = null
                    addItemDecoration(
                        MarginItemDecoration(
                            resources.getDimension(R.dimen.twelve_dp).toInt(), true
                        )
                    )
                    adapter =
                        EffectsOverlayAdapter(
                            effects,
                            context
                        )
                    isNestedScrollingEnabled = true

                    if (effects.isNotEmpty()) {
                        /**
                         * effects
                         */
                    } //else * empty state
                }
            }
        }

        return recyclerView!!
    }

    override fun getView(): View {
        /**
         * Setting Effects images and Gifs in overlay
         * */
        Log.e("EffectsOverlayPanel", "----")

        return fillContent(view)
    }
}