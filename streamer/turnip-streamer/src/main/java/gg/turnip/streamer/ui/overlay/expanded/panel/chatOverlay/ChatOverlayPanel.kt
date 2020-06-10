package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class ChatOverlayPanel(view: View, chats: ArrayList<ChatOverlayModel>) :
    OverlayPanel {


    init {
        /**
         * Setting Chats in overlay
         * */

        view.findViewById<TextView>(R.id.tvTitle).apply {
            this.text = context.getString(R.string.all)
        }

        view.findViewById<RecyclerView>(R.id.recyclerView).run {
            if (this!!.adapter == null) {
                this.layoutManager = LinearLayoutManager(
                    context
                )
                this.itemAnimator = null
                /*  this.addItemDecoration(
                      MarginItemDecoration(
                          resources.getDimension(R.dimen.twelve_dp).toInt()
                      )
                  )*/
                this.adapter =
                    ChatOverlayAdapter(
                        chats,
                        context
                    )
                this.isNestedScrollingEnabled = true

                if (chats.isNotEmpty()) {
                    /**
                     * show chats down updating
                     * */
                } else {
                    /**
                     * Empty State
                     * */
                    view.findViewById<RelativeLayout>(R.id.emptyState).run {
                        this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                            this.setImageResource(R.drawable.ic_chat_emptystate)
                        }
                        this.findViewById<TextView>(R.id.tvEmptyState).apply {
                            this.text = context.getString(R.string.no_donations_emptystate)
                        }
                        this.visibility = View.VISIBLE
                    }
                }

            }

        }

    }

    override fun getView(): View {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }
}