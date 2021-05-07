package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.ui.FadingEdgeLayout


class ChatOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val chatViewModel: ChatOverlayViewModel
) :
    OverlayPanel {

    private var parentLayout: FrameLayout? = null
    private var fadeEdgeLayout: FadingEdgeLayout? = null
    private var recyclerView: RecyclerView? = null
    private var chatAlertSwitchCompat: SwitchCompat? = null
    private var overlayChatControllerView: View? = null
    private var chatCount = 0

    init {
        fillContent(view)
    }

    private fun populateChat(list: List<ChatOverlayModel>) {
        chatCount = list.size
        if (this.recyclerView != null) {
            when {
                chatCount > 0 -> {
                    fadeEdgeLayout!!.visibility = View.VISIBLE
                    /*  if (chatCount == 6) recyclerView?.apply {
                          isVerticalFadingEdgeEnabled = true
                          setFadingEdgeLength(Config.changeDPtoPixels(150F, this.context))
                      }*/

                    overlayChatControllerView!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
                        View.GONE
                }
                else -> {

                    fadeEdgeLayout!!.visibility = View.GONE
                    overlayChatControllerView!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
                        View.VISIBLE

                }
            }
        }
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
        view.run {
            parentLayout = FrameLayout(context)
            fadeEdgeLayout = FadingEdgeLayout(context) // to create a fade effect for recyclerview
            fadeEdgeLayout?.apply {
                val param = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                layoutParams = param
                setFadeEdges(true, false, false, false)
                setFadeSizes(Config.changeDPtoPixels(180f, this.context), 0, 0, 0)
            }

            var params = parentLayout!!.layoutParams
            if (params == null) ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).also { params = it }
            parentLayout!!.layoutParams = params

            recyclerView = RecyclerView(context)
            recyclerView?.run {
                val recyclerViewParam = RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.MATCH_PARENT
                )
                recyclerViewParam.setMargins(0, 80, 0, 0)
                layoutParams = recyclerViewParam


                if (adapter == null) {
                    layoutManager = LinearLayoutManager(
                        context
                    ).apply {
                        stackFromEnd = false
                        reverseLayout = true
                    }
                    this.itemAnimator = null
                    adapter =
                        ChatOverlayAdapter(
                            context
                        )
                    isNestedScrollingEnabled = true
                }
            }

            overlayChatControllerView = LayoutInflater.from(context)
                .inflate(R.layout.overlay_chat_controllers_view, null)
            overlayChatControllerView?.apply {
                this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                    this.setImageResource(R.drawable.ic_chat_emptystate)
                }
                this.findViewById<TextView>(R.id.tvEmptyState).apply {
                    this.text = context.getString(R.string.no_chat_emptystate)
                }
                visibility = View.VISIBLE
                findViewById<RelativeLayout>(R.id.emptyState).visibility = View.VISIBLE
                findViewById<TextView>(R.id.tvTitle).text = resources.getString(R.string.all_chats)
                findViewById<TextView>(R.id.tvToggleChatPopup).visibility= View.VISIBLE
                chatAlertSwitchCompat = findViewById<SwitchCompat>(R.id.switchToggleChatPopup)
                chatAlertSwitchCompat?.visibility= View.VISIBLE
                chatAlertSwitchCompat?.isChecked = chatViewModel.showChatPopup
            }
            // emptyState!!.findViewById<RelativeLayout>(R.id.emptyState).visibility=View.VISIBLE
            fadeEdgeLayout!!.visibility = View.GONE
            fadeEdgeLayout!!.addView(recyclerView)
            parentLayout!!.addView(fadeEdgeLayout)
            parentLayout!!.addView(overlayChatControllerView)

        }
        return parentLayout!!
    }

    override fun getView(): View {
        chatViewModel.setupInitialValue()
        val view =  fillContent(view)
        wireObserver()
        wireListener()
        return view
    }

    private fun wireListener() {
        chatAlertSwitchCompat?.setOnCheckedChangeListener { _, _ ->
            chatViewModel.toggleShowChatPopup()
        }
    }
}
