package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.ui.MarginItemDecoration

class SubscribersOverlayPanel(view: View, subscribers: ArrayList<SubscribersOverlayModel>) :
    OverlayPanel {

        init {
            /**
             * Setting Chats in overlay
             * */
            view.findViewById<RecyclerView>(R.id.recyclerView).run {
                if (this!!.adapter == null) {
                    this.layoutManager = GridLayoutManager(
                        context ,2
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
                    } //else /** empty state*/

                }

            }

        }

    override fun getView(): View {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}