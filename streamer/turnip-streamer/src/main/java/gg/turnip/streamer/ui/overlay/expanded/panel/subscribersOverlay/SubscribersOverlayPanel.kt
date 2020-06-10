package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class SubscribersOverlayPanel(
    private val view: View,
    private val subscribers: ArrayList<SubscribersOverlayModel>
) :
    OverlayPanel {
    init {
        view.findViewById<TextView>(R.id.tvTitle).apply {
            this.text = context.getString(R.string.subscribers)
        }
        view.findViewById<RecyclerView>(R.id.recyclerView).run {
            if (this!!.adapter == null) {
                this.layoutManager = GridLayoutManager(
                    context, 2
                )
                this.itemAnimator = null
                /*   this.addItemDecoration(
                       MarginItemDecoration(
                           resources.getDimension(R.dimen.twelve_dp).toInt()
                       )
                   )*/
                this.adapter =
                    SubscribersOverlayAdapter(
                        subscribers,
                        context
                    )
                this.isNestedScrollingEnabled = true

                if (subscribers.isNotEmpty()) {
                    /**
                     * show chats down updating
                     * */
                } else {

                    /**
                     * Empty State
                     * */
                    view.findViewById<RelativeLayout>(R.id.emptyState).run {
                        this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                            this.setImageResource(R.drawable.ic_subscribers_emptystate)
                        }
                        this.findViewById<TextView>(R.id.tvEmptyState).apply {
                            this.text = context.getString(R.string.no_chat_emptystate)
                        }
                        this.visibility = View.VISIBLE
                    }
                }

            }

        }
    }

    override fun getView(): View {
        /**
         * Setting Subscribers in overlay
         * */

        Log.e("SubscribersOverlayPanel", "----")


        return view
    }
}