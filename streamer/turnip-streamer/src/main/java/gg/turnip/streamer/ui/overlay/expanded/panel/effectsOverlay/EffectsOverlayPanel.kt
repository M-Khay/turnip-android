package gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay

import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.ui.MarginItemDecoration

class EffectsOverlayPanel(
    private val view: View,
    private val effects: ArrayList<EffectsOverlayModel>
) :
    OverlayPanel {
    init {
        view.findViewById<TextView>(R.id.tvTitle).apply {
            this.text = context.getString(R.string.effects)
        }
        view.findViewById<RecyclerView>(R.id.recyclerView).run {
            if (this!!.adapter == null) {
                this.layoutManager = GridLayoutManager(
                    context, 3
                )
                this.itemAnimator = null
                this.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.twelve_dp).toInt(), true
                    )
                )
                this.adapter =
                    EffectsOverlayAdapter(
                        effects,
                        context
                    )
                this.isNestedScrollingEnabled = true

                if (effects.isNotEmpty()) {
                    /**
                     * effects
                     * */
                } //else /** empty state*/

            }

        }
    }

    override fun getView(): View {
        /**
         * Setting Effects images and Gifs in overlay
         * */
        Log.e("EffectsOverlayPanel", "----")

        return view
    }
}