package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel

class ChatOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val chatViewModel: ChatOverlayViewModel
) :
    OverlayPanel {

    private var recyclerView: RecyclerView? = null
    private var emptyState: View? = null
    private var chatCount = 0

    init {
        fillContent(view)
    }

    private fun populateChat(list: List<ChatOverlayModel>) {
        chatCount = list.size
                if (chatCount == 1) fillContent(view)
        if (list.isNotEmpty()) recyclerView?.adapter.let {
            (it as ChatOverlayAdapter).updateList(list)

        }


    }

    private fun wireObserver() {
        chatViewModel.chatEvents.observe(lifecycleOwner, Observer {
            populateChat(it)
        })
    }

    private fun fillContent(view: View): View {
        if (chatCount == 0) {
            view.run {
                emptyState =
                    LayoutInflater.from(context)
                        .inflate(R.layout.overlay_emptystate, null)
                emptyState?.apply {
                    this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                        this.setImageResource(R.drawable.ic_chat_emptystate)
                    }
                    this.findViewById<TextView>(R.id.tvEmptyState).apply {
                        this.text = context.getString(R.string.no_chat_emptystate)
                    }
                    visibility = View.VISIBLE
                }
            }

            return emptyState!!
        } else {
            view.run {
                recyclerView = RecyclerView(context)

                recyclerView?.run {
                    if (adapter == null) {
                        layoutManager = LinearLayoutManager(
                            context
                        ).apply {
                            stackFromEnd = false
                            reverseLayout = true
                        }

                        this.itemAnimator = null
                        /*  this.addItemDecoration(
                                          MarginItemDecoration(
                                              resources.getDimension(R.dimen.twelve_dp).toInt()
                                          )
                                      )*/
                        adapter =
                            ChatOverlayAdapter(
                                context
                            )
                        isNestedScrollingEnabled = true
                    }

                }
            }
            return recyclerView!!
        }
    }

    override fun getView(): View {
        wireObserver()
        chatViewModel.setupInitialValue()
        return fillContent(view)
    }
}
