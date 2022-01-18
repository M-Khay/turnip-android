package com.rooms.ui.room.chat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.Spannable
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ClickableSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE
import com.example.rooms_ui.R
import com.google.android.material.textview.MaterialTextView
import com.rooms.database.ChatMessages
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.ui.bottomSheetDialog.ChatItemLongClickBottomSheet
import com.rooms.ui.bottomSheetDialog.ChatRoomMemberOptionsDialogFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.room.details.ROOM_DETAILS_ARGS
import com.rooms.ui.room.details.RoomDetailsArgs
import com.rooms.ui.room.hostnote.RemoveHostNoteBottomSheet
import com.rooms.ui.room.hostnote.RoomHostNoteBottomSheet
import com.rooms.ui.room.report.ReportUserDialogFragment
import com.rooms.util.RoomCommonUtils
import com.rooms.util.RoomPrefsUtil
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.realtime.EventType
import gg.turnip.realtime.firebaseDatabase.data.ReadOffsetChat
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_chat_details_list_item_view.view.*
import kotlinx.android.synthetic.main.fragment_room_audio_lobby.*
import kotlinx.android.synthetic.main.fragment_room_chat.*
import kotlinx.android.synthetic.main.fragment_room_chat.locked_state_view
import kotlinx.android.synthetic.main.room_chat_pinned.*


class RoomChatFragment : Fragment(), ChatItemLongClickBottomSheet.ChatItemBottomSheetListener {

    private var shouldUpdateBadgeCount: Boolean = false
    private var chatsListAdapter: ChatsListAdapter? = null
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val roomChatVieModel: ChatDetailsFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private var roomInfo: RoomInfo? = null
    private var args: RoomDetailsArgs? = null
    private val chatList = mutableListOf<ChatMessages>()
    private var chatOffset = 0

    private var shouldSmoothScroll: Boolean = true
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        chatsListAdapter =
            ChatsListAdapter()
        payments.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        chatsListAdapter?.setOnItemLongClickListener { view, position, data ->
            val showDelete = RoomCommonUtils.hasDeleteRoomChatPermission(roomInfo?.permissions)
            ChatItemLongClickBottomSheet.newInstance(this, data?.pushKey, data.message, showDelete)
                .show(childFragmentManager, tag)
        }

        chatsListAdapter?.setOnItemClickListener { view, position, data ->
            getUrl(
                (view as MaterialTextView)?.text,
                view
            )
        }
        chatsListAdapter?.setOnProfileClickListener { view, position, data ->
            if (isSelf(data).not()) {
                ChatRoomMemberOptionsDialogFragment(
                    data,
                    roomInfo?.permissions
                ).show(
                    childFragmentManager,
                    tag
                )
            }
        }
        payments.adapter = chatsListAdapter
        setupListenerPostListScroll()
        wireObserver()
        wireListener()
    }

    private fun isSelf(data: RoomChatMessage): Boolean {
        return data.senderId == Prefs.getString(Constants.USER_ID)

    }


    fun getUrl(text: CharSequence, widget: View?): Boolean {
        if (text is Spanned) {
            val buffer = text as Spannable
            gg.turnip.streamer.utils.Log.d("onTouchEvent", "On touch cliked 3")

            val link = buffer.getSpans(
                0, text.length,
                ClickableSpan::class.java
            )

            if (link.isNotEmpty()) {
                gg.turnip.streamer.utils.Log.d("onTouchEvent", "Linked found and launched")
                widget?.let {
                    link[0].onClick(widget)
                }
            }
            return true
        }
        return false
    }

    private fun setupView() {
        if (roomInfo?.roomEntryAllowed == false) {
            locked_state_view.visibility = View.VISIBLE
        } else {
            if (roomInfo?.isBanned == true) {
                locked_state_view.visibility = View.VISIBLE
            } else {
                locked_state_view.visibility = View.GONE
            }
        }
        roomInfo?.let {
            if (RoomCommonUtils.hasEditRoomPermissions(it.permissions)) {
                pin_place.visibility = View.VISIBLE
                close_button.visibility = View.VISIBLE
                edit_button.visibility = View.VISIBLE
            } else {
                pin_place.visibility = View.GONE
                close_button.visibility = View.GONE
                edit_button.visibility = View.GONE
            }

            if (it.hostNote.isNullOrEmpty().not()) {
                pin_chat.visibility = View.VISIBLE
                pinned_note_text.text = it.hostNote
                pinned_note_text.postDelayed({
                    if (isAdded) {
                        Log.d(
                            TAG,
                            "setupView: no of lines " + pinned_note_text.lineCount + " text ${pinned_note_text.text}"
                        )
                        expand_note.visibility =
                            if (pinned_note_text.lineCount > 2) View.VISIBLE else View.GONE
                    }
                }, 200)
                pin_place.isActivated = true
            } else {
                pin_chat.visibility = View.GONE
                pin_place.isActivated = false
            }
        }
    }

    private val userName = "${RoomPrefsUtil.getUserFirstName()} ${RoomPrefsUtil.getUserLastName()}"

    private val profilePic: String = RoomPrefsUtil.getProfileUrl()

    private fun wireListener() {
        submit_btn.setOnClickListener {
            if (!TextUtils.isEmpty(payments_text.text)) {

/*                val messageData = Bundle()
                messageData.putString(RoomService.MESSAGE_KEY, payments_text.text.toString())
                requireActivity().startService(Intent(context, RoomService::class.java).apply {
                    action = RoomService.ChatAction.SEND_MESSAGE.name
                }.putExtras(messageData))*/
                roomChatVieModel.sendMessage(
                    args!!.roomID, roomInfo?.club?._id ?: "",
                    RoomChatMessage(
                        payments_text.text.toString(),
                        userName,
                        System.currentTimeMillis(),
                        System.currentTimeMillis(),
                        profilePic,
                        deleted = false,
                        senderId = Prefs.getString(Constants.USER_ID)
                    )
                )
                payments_text.text.clear()
            }
        }
        payments_text.addTextChangedListener {
            if (it.isNullOrEmpty()) {
                showEnterChatView()
            } else {
                showSendChatView()
            }
        }


        pin_place.setOnClickListener {
            if (pin_place.isActivated) {
                onRemovePinnedNoteClicked()
            } else {
                RoomHostNoteBottomSheet.newInstance(null)
                    .show(childFragmentManager, "room_host_note_bottomSheet")
            }
        }

        close_button.setOnClickListener {
            onRemovePinnedNoteClicked()
        }

        edit_button.setOnClickListener {
            RoomHostNoteBottomSheet.newInstance(pinned_note_text.text.toString())
                .show(childFragmentManager, "room_host_note_bottomSheet")
        }

        expand_note.setOnClickListener {
            if (expand_note.rotation.toInt() == 180) {
                collapsePinnedNote()
            } else {
                expand_note.rotation = 180f
                pinned_note_text.maxLines = Int.MAX_VALUE
                pinned_note_text.maxHeight = RoomCommonUtils.dpToPixel(216, requireContext())
            }
        }

        payments_text.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    collapsePinnedNote()
                }
                MotionEvent.ACTION_UP -> v.performClick()
                else -> {
                }
            }
            return@setOnTouchListener false
        }

    }

    private fun collapsePinnedNote() {
        expand_note.rotation = 0f
        pinned_note_text.maxLines = 2
        pinned_note_scroll.scrollTo(0, 0)

    }

    private fun onRemovePinnedNoteClicked() {
        RemoveHostNoteBottomSheet.newInstance()
            .show(childFragmentManager, "remove_host_note_bottomSheet")
    }

    private fun showSendChatView() {
        submit_btn?.setImageResource(R.drawable.ic_send_chat_enable)
        if (RoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: emptyList()))
            pin_place.visibility = View.GONE
    }

    private fun showEnterChatView() {
        submit_btn?.setImageResource(R.drawable.ic_send_chat_disable)
        if (RoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: emptyList()))
            pin_place.visibility = View.VISIBLE
    }


    private fun updateChatList(list: List<RoomChatMessage>?) {
        val count = chatList.size
        empty_chat_state.visibility = View.GONE
        payments.visibility = View.VISIBLE
        chatList.clear()
        chatList.addAll(getChatMessagesForPresentation(list!!))
        chatsListAdapter?.setItems(list)
        chatsListAdapter?.notifyDataSetChanged()
        val rvLayoutManager = payments.layoutManager as LinearLayoutManager
        if (rvLayoutManager.findLastCompletelyVisibleItemPosition() == -1 || rvLayoutManager.findLastCompletelyVisibleItemPosition() >= chatList.size - 3) {
            payments.scrollToPosition(list.size - 1)
        }
    }

    private fun getChatMessagesForPresentation(list: List<RoomChatMessage>): Collection<ChatMessages> {
        val chats: MutableList<ChatMessages> = mutableListOf()
        var counter = 0
        list.forEach {
            chats.add(
                ChatMessages(
                    counter++,
                    args!!.roomID,
                    it.message,
                    it.clientTimestamp,
                    it.profilePic,
                    it.sender,
                    it.pushKey,
                    it.deleted
                )
            )
        }
        return chats
    }

    private fun wireObserver() {
        args = arguments?.getParcelable(ROOM_DETAILS_ARGS)
        TurnipRoomDatabaseClient.instance.chatMessageDao().getAllMessages(args?.roomID ?: "")
            .observe(viewLifecycleOwner, {})

        roomChatVieModel.roomChatFirebaseData.observe(viewLifecycleOwner,
            { list ->
                if (list.isNullOrEmpty().not()) {
                    if (isVisible) {
                        updateChatList(list)
                    } else if (isVisible.not() && shouldUpdateBadgeCount) {
                        (parentFragment as RoomDetailsContainerFragment).showChatBadge()
                    }
                } else {
                    empty_chat_state.visibility = View.VISIBLE
                    payments.visibility = View.GONE
                }
                shouldUpdateBadgeCount = true
            })



        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        subscribeToFirebaseForChat()
                        setupView()
                        subscribeToPusher()
                    }
                }
            })

        roomContainerViewModel.hostNote.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<Any> -> {
                    roomContainerViewModel.fetchRoomDetails(roomInfo!!._id, requireActivity())
                }
                else -> {
                    // do nothing
                }
            }
        })


    }

    private fun subscribeToPusher() {
        // only subscribe to pusher events for rooms that are of type chat.
        // For rooms types, these events are handled by the RoomService.
        if (roomInfo?.roomType == RoomType.CHAT.value)
            sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, {
                onPusherRoomEvent(it.getContentIfNotHandled())
            })
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.let {
            roomInfo?.let { info ->
                when (it.eventType) {
                    EventType.KICK_ROOM.eventName -> {
                        Toast.makeText(requireContext(), it.payload?.toast, Toast.LENGTH_LONG)
                            .show()
                        hideKeyboard()
                        requireActivity().onBackPressed()
                    }
                }
            }
        }

    }

    private fun setReadOffset(pushKey: String, size: Int) {
        Log.d(TAG, "setReadOffset: size")
        if (size > chatOffset) {
            chatOffset = size - 1
            roomChatVieModel.setRoomOffset(
                Prefs.getString(Constants.USER_ID),
                args!!.roomID,
                roomInfo!!.club!!._id,
                ReadOffsetChat(pushKey, size - 1)
            )
        }
    }

    private fun subscribeToFirebaseForChat() {
        roomChatVieModel.subscribeToFirebaseDB(args!!.roomID, roomInfo?.club?._id)
    }

    private fun unSubscribeToFirebaseForChat() {
        roomChatVieModel.unSubscribeToFirebaseDB(args!!.roomID, roomInfo?.club?._id)
    }

    companion object {
        const val TAG = "RoomChatFragment"

        @JvmStatic
        fun newInstance(roomDetailsArgs: RoomDetailsArgs?) =
            RoomChatFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ROOM_DETAILS_ARGS, roomDetailsArgs)
                }
            }
    }

    fun addTextNoteFromHost(text: String) {
        roomInfo?._id?.let {
            roomContainerViewModel.updateNoteFromHost(requireContext(), text, it)
        }
    }

    override fun onResume() {
        super.onResume()
        setupView()
        val chats = roomChatVieModel.roomChatFirebaseData.value
        if (chats.isNullOrEmpty().not()) {
            updateChatList(chats)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unSubscribeToFirebaseForChat()
    }

    // Scroll listener.
    private fun setupListenerPostListScroll() {
        val scrollDirectionDown = 1 // Scroll down is +1, up is -1.

        payments.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {

                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)

//                    shouldSmoothScroll = !recyclerView.canScrollVertically(scrollDirectionDown)
                    if (newState == SCROLL_STATE_IDLE) {
                        val pos =
                            (payments.layoutManager as? LinearLayoutManager)?.findLastVisibleItemPosition()
                        pos?.let {
                            setReadOffset(roomChatVieModel.getPushKeyForItem(pos), it)
                        }
                    }

                }
            })
    }

    override fun onDeleteClicked(pushKey: String?) {
        if (RoomCommonUtils.hasDeleteRoomChatPermission(roomInfo?.permissions)) {
            roomChatVieModel.deleteMessage(
                args?.roomID,
                roomInfo?.club?._id,
                pushKey ?: ""
            )
        }

    }

    override fun onCopyClicked(message: String?) {
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("label", message)
        clipBoard.setPrimaryClip(clipData)
        Toast.makeText(context, "Message Copied to Clipboard", Toast.LENGTH_SHORT).show()

    }


    fun kickUser(userId: String) {
        roomInfo?.let {
            roomContainerViewModel.removeMember(it._id, userId, requireContext())
        }
    }

    fun reportUser(userId: String) {
        ReportUserDialogFragment.newInstance(userId).show(childFragmentManager, tag)
    }

    fun banUser(userId: String) {
        roomInfo?.let {
            roomContainerViewModel.banMember(it._id, userId, requireContext())
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(view?.windowToken, 0)
    }

}