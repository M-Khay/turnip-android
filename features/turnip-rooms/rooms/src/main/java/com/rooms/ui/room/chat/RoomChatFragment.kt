package com.rooms.ui.room.chat

//import com.app.imagepickerlibrary.ImagePickerActivityClass

import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.text.Spannable
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ClickableSpan
import android.util.Log
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.net.toFile
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE
import com.bumptech.glide.Glide
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.google.android.material.textview.MaterialTextView
import com.rooms.database.ChatMessages
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomChat.ChatImageUploadUrlResponse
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
import com.rooms.ui.settings.RoomSettingsFragment
import com.rooms.util.*
//import com.sangcomz.fishbun.adapter.image.impl.CoilAdapter
//import com.sangcomz.fishbun.adapter.image.impl.GlideAdapter
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.realtime.EventType
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ReadOffsetChat
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_chat_details_list_item_view.view.*
import kotlinx.android.synthetic.main.fragment_room_audio_lobby.*
import kotlinx.android.synthetic.main.fragment_room_chat.*
import kotlinx.android.synthetic.main.fragment_room_chat.locked_state_view
import kotlinx.android.synthetic.main.room_chat_pinned.*
import okhttp3.ResponseBody
import java.io.File

//import com.sangcomz.fishbun.FishBun





class RoomChatFragment : Fragment(), ChatItemLongClickBottomSheet.ChatItemBottomSheetListener {

    private var keyboardVisible: Boolean = false
    private var shouldUpdateBadgeCount: Boolean = false
    private var chatsListAdapter: ChatsListAdapter? = null
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val roomChatVieModel: ChatDetailsFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private var roomInfo: RoomInfo? = null
    private var args: RoomDetailsArgs? = null
    private val chatList = mutableListOf<ChatMessages>()
    private var chatOffset = 0


    private var imagePickerLauncher : ImagePickerLauncher? = null

    //    var imagePicker : ImagePickerActivityClass? = null
    private var CHAT_TEXT_MAX_COUNT: Int = 0
    var path = ArrayList<Uri>()
    private var shouldSmoothScroll: Boolean = true

    var chatImageUploadUrlResponse : ChatImageUploadUrlResponse? = null
    private var selectedImage : Image?= null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedImage = firstImage
            roomChatVieModel.getUploadUrl(ImageUtil.getRequestBodyForChatImageUpload(requireContext(),firstImage.uri,"chatUpload",roomInfo?._id?:"",roomInfo?.club?._id?:"")!!,requireContext())

//        Glide.with(binding.imgFragment)
//            .load(firstImage.uri)
//            .into(binding.imgFragment)
        }
    }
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
        chatsRV.layoutManager =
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
        chatsRV.adapter = chatsListAdapter
        setupListenerPostListScroll()
        wireObserver()
        wireListener()
//       imagePicker =  ImagePickerActivityClass(requireContext(), object : ImagePickerActivityClass.OnResult {
//           override fun returnString(item: Uri?) {
//                Log.d("Image result", "$item")
//           }
//
//       },requireActivity().getActivityResultRegistry(),fragment = this)

//        imagePicker?.cropOptions(true)
    }

    private fun isSelf(data: RoomChatMessage): Boolean {
        return data.senderId == Prefs.getString(Constants.USER_ID)

    }


    fun getUrl(text: CharSequence, widget: View?): Boolean {
        if (text is Spanned) {
            val buffer = text as Spannable
            gg.turnip.streamer.utils.Log.d("onTouchEvent", "On touch clicked 3")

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

        when (roomInfo?.roomType) {
            RoomType.CHAT.value -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_CHAT_ROOM_CHAT_TEXT_MAX_COUNT)?.toInt()
                        ?: 500
            }
            RoomType.AUDIO.value -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_AUDIO_ROOM_CHAT_TEXT_MAX_COUNT)?.toInt()
                        ?: 500
            }
            else -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_AUDIO_ROOM_CHAT_TEXT_MAX_COUNT)?.toInt()
                        ?: 500
            }
        }

        /// only set max character limit for non admins/owners.
        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "").not())
            payments_text.maxLength(CHAT_TEXT_MAX_COUNT)

        initializeChatReplyView()
    }

    fun EditText.maxLength(max: Int) {
        this.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(max))
    }

    private val userName = "${RoomPrefsUtil.getUserFirstName()} ${RoomPrefsUtil.getUserLastName()}"

    private val profilePic: String = RoomPrefsUtil.getProfileUrl()

    private fun wireListener() {

        upload_image.setOnClickListener {
            imagePickerLauncher?.launch(
                ImagePickerConfig {
                    theme = R.style.ImageSelectorTheme
                    mode = ImagePickerMode.SINGLE
                    returnMode = ReturnMode.NONE // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
                    isFolderMode = true // set folder mode (false by default)
                    folderTitle = "Folder" // folder selection title
                    imageTitle = "Tap to select" // image selection title
                    doneButtonText = "DONE" // done button text
                }
            )

//            imagePicker?.choosePhotoFromGallery()
//
//            FishBun.with(this@RoomChatFragment)
//                .setImageAdapter(CoilAdapter())
////                .setSelectedImages(path)
//                .setMaxCount(1)
//                .setPickerSpanCount(4)
//                .setActionBarColor(Color.parseColor("#ffffff"), Color.parseColor("#ffffff"), true)
//                .setActionBarTitleColor(Color.parseColor("#000000"))
////                .setArrayPaths(path)
//                .setAlbumSpanCount(1, 2)
//                .setButtonInAlbumActivity(true)
//                .hasCameraInPickerPage(true)
//                .exceptGif(true)
//                .setReachLimitAutomaticClose(false)
//                .setHomeAsUpIndicatorDrawable(
//                    ContextCompat.getDrawable(
//                        requireContext(),
//                        R.drawable.ic_back_arrow
//                    )
//                )
//                .setDoneButtonDrawable(
//                    ContextCompat.getDrawable(
//                        requireContext(),
//                        R.drawable.ic_tick_checked
//                    )
//                )
//
//                .setAllViewTitle("All of your photos")
//                .setActionBarTitle("FishBun Light")
//                .textOnImagesSelectionLimitReached("You can't select any more.")
//                .textOnNothingSelected("I need a photo!")
//                .startAlbum()



        }
        activity?.window?.decorView?.viewTreeObserver?.addOnGlobalLayoutListener {
            val r = Rect()
            // only perform any action when fragment is visible.
            if (isVisible) {
                activity?.let {
                    it.window.decorView.getWindowVisibleDisplayFrame(r)
                    val height = it.window.decorView.height
                    if (height - r.bottom > height * 0.1399) {
                        adjustChatReplyView(true)
                    } else {
                        adjustChatReplyView(false)
                    }
                }
            }
        }

        submit_btn.setOnClickListener {
            if (!TextUtils.isEmpty(payments_text.text)) {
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
                resetSendChatView()
            }
        }
        payments_text.addTextChangedListener {
            when (it?.length) {
                0, null -> {
                    character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
                    showEnterChatView()
                    showMaxCharacterLimitReached(false)

                }
                CHAT_TEXT_MAX_COUNT -> {
                    character_count.text = "${it.length}/$CHAT_TEXT_MAX_COUNT"
                    showSendChatView()
                    showMaxCharacterLimitReached(true)
                }
                else -> {
                    character_count.text = "${it?.length}/${CHAT_TEXT_MAX_COUNT}"
                    showSendChatView()
                    showMaxCharacterLimitReached(false)
                }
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
                MotionEvent.ACTION_UP -> {
                    v.performClick()
                }
                else -> {
                }
            }
            return@setOnTouchListener false
        }
    }

    private fun resetSendChatView() {
        char_max_limit_notification_container.visibility = View.GONE
        character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
        payments_text.text.clear()
        showEnterChatView()
    }

    private fun showMaxCharacterLimitReached(show: Boolean) {
        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "").not())
            if (show) {
                char_max_limit_notification_container.visibility = View.VISIBLE
                chat_text_container.background =
                    resources.getDrawable(R.drawable.send_message_background_rounded_border_yellow)
            } else {
                char_max_limit_notification_container.visibility = View.GONE
                chat_text_container.background =
                    resources.getDrawable(R.drawable.send_message_background_rounded_border_grey_black)
            }
    }

    private fun adjustChatReplyView(showItems: Boolean) {
        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "")) {
            character_count.visibility = View.GONE
        } else {
            character_count.visibility = if (showItems) View.VISIBLE else View.GONE
        }
        // only hide submit button if no text is present on screen
        if (payments_text.text.isEmpty())
            submit_btn.visibility = if (showItems) View.VISIBLE else View.GONE
        else if (showItems) {
            submit_btn.visibility = View.VISIBLE
        }
    }

    private fun initializeChatReplyView() {
        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: ""))
            character_count.visibility = View.GONE
        else
            character_count.visibility = View.GONE
        if (character_count.text.isEmpty())
            character_count.text = "0/$CHAT_TEXT_MAX_COUNT"

        if (payments_text.text.isEmpty())
            submit_btn.visibility = View.GONE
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
        chatsRV.visibility = View.VISIBLE
        chatList.clear()
        chatList.addAll(getChatMessagesForPresentation(list!!))
            list?.forEach{
                it.roomId = roomInfo?._id
                it.clubId = roomInfo?.club?._id
            }
        chatsListAdapter?.setItems(list!!)
        chatsListAdapter?.notifyDataSetChanged()
        val rvLayoutManager = chatsRV.layoutManager as LinearLayoutManager
        if (rvLayoutManager.findLastCompletelyVisibleItemPosition() == -1 || rvLayoutManager.findLastCompletelyVisibleItemPosition() >= chatList.size - 3) {
            chatsRV.scrollToPosition(list?.size - 1)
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

        roomChatVieModel.getUploadUrlResponse.observe(viewLifecycleOwner,{
        when(it){
            is Success<ChatImageUploadUrlResponse>->{
                Log.d("ImageUpload", it.data.toString())
                chatImageUploadUrlResponse = it.data
                roomChatVieModel.uploadImage(it.data.data?.uploadUrl?:"",File(selectedImage?.path!!))
            }
            is Failed->{
                Log.d(RoomSettingsFragment.TAG, "error api failed")
            }
        }
        })
        roomChatVieModel.uploadImageResponse.observe(viewLifecycleOwner,{
        when(it){
            is Success<ResponseBody>->{
                Log.d("ImageUpload", it.data.toString())

//                roomChatVieModel.sendImageMessage()
                roomChatVieModel.sendImageMessage(
                    args!!.roomID, roomInfo?.club?._id ?: "",
                    RoomChatMessage(
                        message = "",
                        sender= userName,
                        System.currentTimeMillis(),
                        System.currentTimeMillis(),
                        profilePic,
                        deleted = false,
                        senderId = Prefs.getString(Constants.USER_ID)
                    ),
                    ImageChatMessageData("Hell is here",chatImageUploadUrlResponse?.data?.uploadUrl?:"asdfa ",chatImageUploadUrlResponse?.data?.uploadUrl?:"asd")
                )
            }
            is Failed->{
                Log.d(RoomSettingsFragment.TAG, "error api failed")
            }
        }
        })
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
                    chatsRV.visibility = View.GONE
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
        chatsRV.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {

                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)

                    if (newState == SCROLL_STATE_IDLE) {
                        val pos =
                            (chatsRV.layoutManager as? LinearLayoutManager)?.findLastVisibleItemPosition()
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
//        imagePicker?.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
//            FishBun.FISHBUN_REQUEST_CODE -> if (resultCode === RESULT_OK) {
//                // path = imageData.getStringArrayListExtra(Define.INTENT_PATH);
//                // you can get an image path(ArrayList<String>) on <0.6.2
//                path = data?.getParcelableArrayListExtra(FishBun.INTENT_PATH) ?: arrayListOf()
//                // you can get an image path(ArrayList<Uri>) on 0.6.2 and later
            }
//        }
    }

}