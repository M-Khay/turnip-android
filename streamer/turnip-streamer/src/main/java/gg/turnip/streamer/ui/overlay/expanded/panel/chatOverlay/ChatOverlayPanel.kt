package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import android.content.Context
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.*
import androidx.appcompat.widget.SwitchCompat
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayPanel
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ui.FadingEdgeLayout
import kotlinx.android.synthetic.main.overlay_reply_in_chat_view.view.*


class ChatOverlayPanel(
    private val view: FrameLayout,
    private val lifecycleOwner: LifecycleOwner,
    private val chatViewModel: ChatOverlayViewModel
) :
    OverlayPanel {

    companion object {
        var lastEnteredText = String()
    }

    private var parentLayout: FrameLayout? = null
    private var fadeEdgeLayout: FadingEdgeLayout? = null
    private var recyclerView: RecyclerView? = null
    private var emptyState: View? = null
    private var replyInChat: View? = null
    private var chatEditText: EditText? = null
    private var submitBtn: ImageView? = null
    private var chatAlertSwitchCompat: SwitchCompat? = null
    private var overlayChatControllerView: View? = null
    private var chatCount = 0

    init {
        //fillContent(view)
    }

    private fun populateChat(list: List<ChatOverlayModel>) {
        chatCount = list.size
        if (this.recyclerView != null) {
            when {
                chatCount > 0 -> {
                    fadeEdgeLayout?.visibility = View.VISIBLE
                    /*  if (chatCount == 6) recyclerView?.apply {
                          isVerticalFadingEdgeEnabled = true
                          setFadingEdgeLength(Config.changeDPtoPixels(150F, this.context))
                      }*/

                    emptyState?.findViewById<RelativeLayout>(R.id.emptyState)?.visibility =
                        View.GONE
                    overlayChatControllerView!!.findViewById<RelativeLayout>(R.id.emptyState).visibility =
                        View.GONE

                }
                else -> {

                    emptyState?.findViewById<RelativeLayout>(R.id.emptyState)?.visibility =
                        View.VISIBLE
//                    fadeEdgeLayout!!.visibility = View.GONE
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

            var params = parentLayout?.layoutParams
            if (params == null) ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            ).also { params = it }
            parentLayout?.layoutParams = params

            replyInChat = LayoutInflater.from(context)
                .inflate(R.layout.overlay_reply_in_chat_view, null)


            replyInChat?.run {
                chatEditText = this.findViewById(
                    R.id.chat_text
                )
                submitBtn = this.findViewById(R.id.submit_btn)
                recyclerView = this.findViewById(R.id.chat)
                recyclerView?.run {

                    if (adapter == null) {
                        layoutManager = LinearLayoutManager(
                            context
                        ).apply {
                            stackFromEnd = true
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
                    sendReplyAndCloseKeyboard()

                }
                chat_text.setOnEditorActionListener { _, actionId, _ ->
                    if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_UNSPECIFIED) {
                        sendReplyAndCloseKeyboard()
                    }
                    true
                }
                if (lastEnteredText.isEmpty().not()) {
                    chat_text.setText(lastEnteredText)
                    toggleSendButton(true)
                }

                chat_text.addTextChangedListener {
                    if (it.isNullOrEmpty()) {
                        toggleSendButton(false)
                    } else {
                        toggleSendButton(true)
                    }
                    lastEnteredText = it.toString()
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
                findViewById<TextView>(R.id.tvToggleChatPopup).visibility = View.VISIBLE
                chatAlertSwitchCompat = findViewById<SwitchCompat>(R.id.switchToggleChatPopup)
                chatAlertSwitchCompat?.visibility = View.VISIBLE
                chatAlertSwitchCompat?.isChecked = chatViewModel.showChatPopup
            }
            // emptyState!!.findViewById<RelativeLayout>(R.id.emptyState).visibility=View.VISIBLE
//            fadeEdgeLayout!!.visibility = View.GONE
//            fadeEdgeLayout!!.addView(recyclerView)
//            parentLayout!!.addView(fadeEdgeLayout)

            fadeEdgeLayout?.addView(replyInChat)
            parentLayout?.addView(fadeEdgeLayout)
            parentLayout!!.addView(overlayChatControllerView)
//            parentLayout?.addView(emptyState)

        }
        return parentLayout!!
    }

    private fun toggleSendButton(enable: Boolean) {
        if (enable) {
            submitBtn?.setImageResource(R.drawable.ic_send_chat_enable)
        } else {
            submitBtn?.setImageResource(R.drawable.ic_send_chat_disable)
        }
    }

    override fun getView(): View {
        if (parentLayout == null) {
            chatViewModel.setupInitialValue()
            fillContent(view)
            wireObserver()
            wireListener()
        }
        return parentLayout!!
    }

    private fun wireListener() {
        chatAlertSwitchCompat?.setOnCheckedChangeListener { _, _ ->
            chatViewModel.toggleShowChatPopup(view.context)
        }
    }

    private fun EditText.hideKeyboard(
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            context,
            Constants.Analytics.REPLY_TO_CHAT
        )
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(this.windowToken, 0)
    }

    private fun sendReplyAndCloseKeyboard() {
        chatEditText?.text.toString().run {
            if (isNotEmpty()) {
                chatEditText?.hideKeyboard()
                if (chatViewModel.isUserFirstReply) {
                    showReplyInChatNotes()
                }
                chatViewModel.sendChatReply(this)
                chatEditText?.text?.clear()
                lastEnteredText = ""
            }

        }
    }

    private fun showReplyInChatNotes() {
        replyInChat?.run {
            findViewById<TextView>(R.id.tvNote)?.visibility = View.VISIBLE
            findViewById<ImageView>(R.id.ivNote)?.visibility = View.VISIBLE

            Handler().postDelayed({
                findViewById<TextView>(R.id.tvNote)?.visibility = View.GONE
                findViewById<ImageView>(R.id.ivNote)?.visibility = View.GONE
            }, 20000)
        }
    }
}
