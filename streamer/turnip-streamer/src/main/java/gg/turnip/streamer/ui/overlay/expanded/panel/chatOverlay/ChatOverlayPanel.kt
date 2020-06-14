package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class ChatOverlayPanel(
    private val view: FrameLayout,
    private val chats: ArrayList<ChatOverlayModel>
) :
    OverlayPanel {

    private var recyclerView: RecyclerView? = null

    init {
        fillContent(view)

        /*    view.findViewById<TextView>(R.id.tvTitle).apply {
                this.text = context.getString(R.string.all)
            }   */


    }

    private fun fillContent(view: View): View {
        view.run {
            recyclerView = RecyclerView(context)
            recyclerView?.run {
                if (adapter == null) {
                    layoutManager = LinearLayoutManager(
                        context
                    )
                    this.itemAnimator = null
                    /*  this.addItemDecoration(
                                      MarginItemDecoration(
                                          resources.getDimension(R.dimen.twelve_dp).toInt()
                                      )
                                  )*/
                    adapter =
                        ChatOverlayAdapter(
                            chats,
                            context
                        )
                    isNestedScrollingEnabled = true

                    if (chats.isNotEmpty()) {
                        /**
                         * show chats down updating
                         * */
                    } else {
                        /**
                         * Empty State
                         * */
                        val emptyState =
                            LayoutInflater.from(context)
                                .inflate(R.layout.overlay_emptystate, null)
                        emptyState.run {
                            this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                                this.setImageResource(R.drawable.ic_chat_emptystate)
                            }
                            this.findViewById<TextView>(R.id.tvEmptyState).apply {
                                this.text = context.getString(R.string.no_chat_emptystate)
                            }
                            this.visibility = View.VISIBLE
                        }
                        return emptyState
                    }
                }

            }
        }
        return recyclerView!!
    }

    override fun getView(): View {
        return fillContent(view)
    }
}
