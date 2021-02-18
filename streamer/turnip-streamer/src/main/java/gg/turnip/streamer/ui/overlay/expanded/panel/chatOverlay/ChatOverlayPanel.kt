package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.ui.FadingEdgeLayout
import kotlinx.android.synthetic.main.overlay_reply_in_chat_view.view.*


class ChatOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val chatViewModel: ChatOverlayViewModel
) :
    OverlayPanel {

    private var parentLayout: FrameLayout? = null
    private var fadeEdgeLayout: FadingEdgeLayout? = null
    private var recyclerView: RecyclerView? = null
    private var emptyState: View? = null
    private var replyInChat: View? = null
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

                    emptyState!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
                        View.GONE
                }
                else -> {

//                    fadeEdgeLayout!!.visibility = View.GONE
                    emptyState!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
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

            replyInChat = LayoutInflater.from(context)
                .inflate(R.layout.overlay_reply_in_chat_view, null)

            submit_btn.setOnClickListener {
                    chat_text.text.toString().run {
                        if (isNotEmpty())
                            chatViewModel.sendChatReply(this)
                    }
            }
            replyInChat?.run {
                recyclerView = this.findViewById(R.id.chat)
                recyclerView?.apply {
//                val recyclerViewParam = RecyclerView.LayoutParams(
//                    RecyclerView.LayoutParams.MATCH_PARENT,
//                    RecyclerView.LayoutParams.MATCH_PARENT
//                )
//                recyclerViewParam.setMargins(0, 80, 0, 0)
//                layoutParams = recyclerViewParam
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

                submit_btn.setOnClickListener {
                    if (!TextUtils.isEmpty(chat_text.toString()))
                        Log.d("Text entered ", "" + chat_text.toString())
                }
            }

            emptyState = LayoutInflater.from(context)
                .inflate(R.layout.overlay_emptystate, null)
            emptyState?.apply {
                this.findViewById<ImageView>(R.id.ivEmptyState).apply {
                    this.setImageResource(R.drawable.ic_chat_emptystate)
                }
                this.findViewById<TextView>(R.id.tvEmptyState).apply {
                    this.text = context.getString(R.string.no_chat_emptystate)
                }
                visibility = View.VISIBLE
                findViewById<RelativeLayout>(R.id.emptyState).visibility = View.VISIBLE
                findViewById<TextView>(R.id.tvTitle).text = resources.getString(R.string.all_chats)
            }


//            fadeEdgeLayout!!.visibility = View.GONE
            fadeEdgeLayout!!.addView(replyInChat)
            parentLayout!!.addView(fadeEdgeLayout)
            parentLayout!!.addView(emptyState)


        }
        return parentLayout!!
    }

    override fun getView(): View {
        wireObserver()
        chatViewModel.setupInitialValue()
        return fillContent(view)
    }
}
