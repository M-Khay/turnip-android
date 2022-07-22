package com.rooms.ui.room.chat

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import android.text.InputFilter
import android.text.Spannable
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ClickableSpan
import android.util.Log
import android.util.Patterns
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.annotation.Keep
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.documentfile.provider.DocumentFile
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.google.android.material.textview.MaterialTextView
import com.rooms.database.ChatFilesSaved
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.ui.bottomSheetDialog.BlockUserBottomSheet
import com.rooms.ui.bottomSheetDialog.ChatItemLongClickBottomSheet
import com.rooms.ui.bottomSheetDialog.ChatRoomMemberOptionsDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomStatsBottomsheet
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.room.chat.media.ImageMessagePreviewFragment
import com.rooms.ui.room.chat.media.VideoMessagePreviewFragment
import com.rooms.ui.room.chat.reactions.ViewAllReactionAdapter
import com.rooms.ui.room.chat.reactions.ViewAllReactionsBottomSheet
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.room.details.ROOM_DETAILS_ARGS
import com.rooms.ui.room.details.RoomDetailsArgs
import com.rooms.ui.room.hostnote.RemoveHostNoteBottomSheet
import com.rooms.ui.room.hostnote.RoomHostNoteBottomSheet
import com.rooms.ui.room.report.ReportUserDialogFragment
import com.rooms.ui.room.video.VideoPlayerFragment
import com.rooms.ui.views.TurnipDoubleClickListener
import com.rooms.ui.views.TurnipEmojiClickListener
import com.rooms.util.*
import com.rooms.util.Analytics.TA_SEND_FILE_AUDIOROOM
import com.rooms.util.Analytics.TA_VIEW_CHAT_REACTION_AUDIO_ROOM
import com.rooms.util.Analytics.TA_VIEW_CHAT_REACTION_CHAT_ROOM
import com.rooms.util.AnalyticsProperties.TA_PROPERTY_REACTION_DOUBLE_TAP
import com.rooms.util.AnalyticsProperties.TA_PROPERTY_REACTION_EMOJI_CLICK
import com.rooms.util.AnalyticsProperties.TA_PROPERTY_REACTION_REACT_BUTTON
import com.rooms.worker.FileDownloadWorker
import com.rooms.worker.FileDownloadWorker.Companion.ARG_FILE_TYPE
import com.rooms.worker.FileDownloadWorker.Companion.ARG_PROGRESS
import com.rooms.worker.FileDownloadWorker.Companion.ARG_WORK_TYPE
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.chat.ui.data.Download
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.chat.ui.viewholder.MessageType
import gg.turnip.realtime.EventType
import gg.turnip.realtime.firebaseDatabase.data.*
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_room_chat.*
import kotlinx.android.synthetic.main.room_chat_pinned.*
import java.io.File

class RoomChatFragment : Fragment(), ChatItemLongClickBottomSheet.ChatItemBottomSheetListener,
    ImageMessagePreviewFragment.ImageMessagePreviewCallback , VideoMessagePreviewFragment.VideoMessagePreviewCallback{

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

    enum class ChatInputState {
        INITIALIZED,
        KEYBOARD_OPEN,
        KEYBOARD_CLOSED,
        TYPING_INITIALIZED,
        TYPING_IN_PROGRESS,
        ERROR_CHAR_LIMIT,
        ERROR_MSG_TIMEOUT,
        ERROR_CONTAINS_LINK,
        MESSAGE_SENT,
        WAITING_SLOW_MODE,
        WAITING_SLOW_MODE_END
    }

    @Keep
    data class InputStateMetaData(
        val textLength: Int?,
        val message: String?,
        val errorMessage: String?
    )

    private var newMessageCounter: Int = 0
    private var shouldUpdateBadgeCount: Boolean = false
    private var chatsListAdapter: ChatsListAdapter? = null
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val roomChatVieModel: ChatDetailsFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private var roomInfo: RoomInfo? = null
    private var args: RoomDetailsArgs? = null
//    private lateinit var storageHelper: SimpleStorageHelper

    private var chatOffset = 0

    private var imagePickerLauncher: ImagePickerLauncher? = null
    var activityResultLauncher: ActivityResultLauncher<Intent>? = null
    var path = ArrayList<Uri>()

    private var selectedMedia: Image? = null

    val tapDetector = GestureDetector(context, GestureDetector.SimpleOnGestureListener())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        args = arguments?.getParcelable(ROOM_DETAILS_ARGS)

        activityResultLauncher = registerForActivityResult(
            StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val file = ScopeStoreUtils.copyFileIntoFilesDir(requireContext(), data?.data!!)
//                val mimeTypes = listOf(
//                    "video/mp4",
//                    "video/quicktime",
//                    "video/x-msvideo",
//                    "video/x-ms-wmv"
//                )
//                if (mimeTypes.contains(file?.mimeType)) {
//                    roomChatVieModel.sendVideoFileMessage(
//                        args!!.roomID, roomInfo?.club?._id ?: "",
//                        RoomChatMessage(
//                            message = "",
//                            sender = userName,
//                            System.currentTimeMillis(),
//                            System.currentTimeMillis(),
//                            profilePic,
//                            deleted = false,
//                            senderId = Prefs.getString(Constants.USER_ID),
//                            status = MessageStatus.SENDING.value,
//                            role = roomInfo?.role ?: ""
//                        ),
//                        VideoChatMessageData(
//                            file?.name,
//                            file?.length().toString(),
//                            file?.mimeType ?: "unknown"
//                        ),
//                        file?.toUri(),
//                        file?.path
//                    )
//                    return@registerForActivityResult
//                }
                roomChatVieModel.sendFileMessage(
                    args!!.roomID, roomInfo?.club?._id ?: "",
                    RoomChatMessage(
                        message = "",
                        sender = userName,
                        System.currentTimeMillis(),
                        System.currentTimeMillis(),
                        profilePic,
                        deleted = false,
                        senderId = userId,
                        status = MessageStatus.SENDING.value,
                        role = roomInfo?.role ?: ""
                    ),
                    FileChatMessageData(
                        file?.name,
                        file?.length().toString(),
                        file?.mimeType ?: "unknown"
                    ),
                    file?.toUri(),
                    file?.path
                )

                if (roomInfo?.roomType == RoomType.CHAT.value) {
                    trackSendFileEvent(
                        FileUtil.humanReadableMimeType(file?.mimeType ?: "")
                    )
                } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                    trackSendFileEvent(
                        FileUtil.humanReadableMimeType(file?.mimeType ?: "")
                    )
                }

            }
        }

        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedMedia = firstImage
            val file = ScopeStoreUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
            val mimeTypes = listOf(
                "video/mp4",
                "video/quicktime",
                "video/x-msvideo",
                "video/x-ms-wmv"
            )
            if(mimeTypes.contains(file?.mimeType)){
                childFragmentManager.beginTransaction().add(
                    VideoMessagePreviewFragment.newInstance(
                        selectedMedia?.uri.toString() ?: "",
                        RoomChatMessage(
                            message = "",
                            sender = userName,
                            System.currentTimeMillis(),
                            System.currentTimeMillis(),
                            profilePic,
                            deleted = false,
                            senderId = userId,
                            status = MessageStatus.SENDING.value,
                            role = roomInfo?.role ?: ""
                        ),
                        this,
                        roomInfo?.permissions,
                        roomInfo?.roomType
                    ), tag
                ).commitAllowingStateLoss()
                return@registerImagePicker
            }else {

                childFragmentManager.beginTransaction().add(
                    ImageMessagePreviewFragment.newInstance(
                        selectedMedia?.uri.toString() ?: "",
                        RoomChatMessage(
                            message = "",
                            sender = userName,
                            System.currentTimeMillis(),
                            System.currentTimeMillis(),
                            profilePic,
                            deleted = false,
                            senderId = userId,
                            status = MessageStatus.SENDING.value,
                            role = roomInfo?.role ?: ""
                        ),
                        this,
                        roomInfo?.permissions,
                        roomInfo?.roomType
                    ), tag
                ).commitAllowingStateLoss()
                return@registerImagePicker
            }

        }
        setUpAdapter()
    }


    private var CHAT_TEXT_MAX_COUNT: Int = 0
    var sameChatTimeOut: Int = 0
    private var countDownTimer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if (roomInfo?.roomType == RoomType.CHAT.value) {

                        val properties = listOf(
                            Property("club_id", roomInfo?.club?._id ?: ""),
                            Property("room_id", roomInfo?._id ?: ""),
                            Property("user_id", RoomPrefsUtil.getUserId())
                        )
                        AnalyticsApiImpl.trackOnFirebase(
                            requireContext(),
                            Analytics.TA_LEAVE_CHATROOM,
                            properties
                        )
                    }
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)

        val layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        layoutManager.stackFromEnd = true
        chatsRV.layoutManager = layoutManager
        chatsRV.recycledViewPool.setMaxRecycledViews(
            MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER.value,
            0
        );
        chatsRV.recycledViewPool.setMaxRecycledViews(
            MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER.value,
            0
        );
        chatsRV.adapter = chatsListAdapter
        setupListenerPostListScroll()
        wireObserver()
        wireListener()
    }

    private fun setUpAdapter() {
        chatsListAdapter = ChatsListAdapter()
        chatsListAdapter?.setOnItemLongClickListener { view, position, data ->
            val showDelete =
                AudioRoomCommonUtils.hasDeleteRoomChatPermission(roomInfo?.permissions) || isMyMessage(
                    data
                )
            ChatItemLongClickBottomSheet.newInstance(this, data?.pushKey, data, showDelete)
                .show(childFragmentManager, tag)
        }

        chatsListAdapter?.setOnItemClickListener(object :
            TurnipDoubleClickListener<RoomChatMessage>() {
            override fun onSingleClickListener(
                view: View,
                position: Int,
                data: RoomChatMessage
            ) {
                onChatItemSingleClicked(view, data)

            }

            override fun onDoubleClickListener(view: View, position: Int, data: RoomChatMessage) {
                onReactionLikeClicked(data)

            }
        })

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
        chatsListAdapter?.setOnDownloadClickListener { view, position, data ->
            if (data.download != null) {
                val i = Intent(Intent.ACTION_VIEW)
                val file = File(data.download?.fileSavedUri)
                val uri = FileProvider.getUriForFile(
                    requireContext(),
                    "gg.turnip.android.fileprovider",
                    file
                )
                val mimeTypes = listOf(
                    "video/mp4",
                    "video/quicktime",
                    "video/x-msvideo",
                    "video/x-ms-wmv"
                )
                if (mimeTypes.contains(file.mimeType)) {
                    childFragmentManager.beginTransaction().add(
                        VideoPlayerFragment.newInstance(
                            data
                        ), tag
                    ).commitAllowingStateLoss()
                    return@setOnDownloadClickListener
                }
                i.setDataAndType(uri, file.mimeType)
                i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                trackViewFileEvent(file.mimeType ?: "")
                startActivity(i)

            } else {
                onDownloadClicked(data)
            }
        }

        chatsListAdapter?.setOnRetryClickListener { view, position, data ->
            when (data.type) {
                ChatMessageType.IMAGE.value -> {
                    val sourceFile = DocumentFile.fromSingleUri(
                        requireContext(),
                        Uri.parse(data.objectProperties?.localUri)
                    )
                    val fileExists = sourceFile!!.exists()
                    if (fileExists) {
                        roomChatVieModel.retrySendingImageMessage(
                            args!!.roomID, roomInfo?.club?._id ?: "",
                            data,
                            ImageChatMessageData(),
                            Uri.parse(data.objectProperties?.localUri)
                        )
                    }
                }
                ChatMessageType.FILE.value -> {
                    val file = File(data.objectProperties?.localUri)
                    roomChatVieModel.retrySendingFileMessage(
                        args!!.roomID, roomInfo?.club?._id ?: "",
                        data,
                        FileChatMessageData(
                            file?.name,
                            file?.length().toString(),
                            file?.mimeType ?: "unknown",
                            "",
                            ""
                        ),
                        file?.toUri(),
                        file?.path
                    )
                }
                ChatMessageType.VIDEO.value -> {
                    val file = File(data.objectProperties?.localUri)
                    roomChatVieModel.retrySendingVideoFileMessage(
                        args!!.roomID, roomInfo?.club?._id ?: "",
                        data,
                        VideoChatMessageData(
                            file?.name,
                            file?.length().toString(),
                            file?.mimeType ?: "unknown",
                            "",
                            0
                        ),
                        file?.toUri(),
                        file?.path
                    )
                }
            }
        }
        chatsListAdapter?.setOnEmojiReactionLongClickListener { view, position, message, reactionKey ->
            roomChatVieModel.getAllUserReactionsForMessage(message)
        }

//        chatsListAdapter?.setOnEmojiReactionClickListener { view, position, message, reactionKey ->
//        }

        chatsListAdapter?.setOnEmojiReactionClickListener(object : TurnipEmojiClickListener(500) {
            override fun performEmojiClick(
                view: View?,
                position: Int,
                message: RoomChatMessage?,
                reactionKey: String?
            ) {
                if (message?.userReaction.isNullOrEmpty()) {
                    if (roomInfo?.roomType == RoomType.CHAT.value) {
                        trackSendReactionEvent(
                            Analytics.TA_ADD_CHAT_REACTION_CHAT_ROOM,
                            TA_PROPERTY_REACTION_EMOJI_CLICK, message?.pushKey
                        )
                    } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                        trackSendReactionEvent(
                            Analytics.TA_ADD_CHAT_REACTION_AUDIO_ROOM,
                            TA_PROPERTY_REACTION_EMOJI_CLICK,
                            message?.pushKey
                        )
                    }
                }
                onReactionLikeToggledClicked(message)
            }

        })
    }

    private fun onChatItemSingleClicked(view: View, data: RoomChatMessage) {

        when (data.type) {
            ChatMessageType.CHAT.value -> {
                getUrl(
                    (view as MaterialTextView)?.text,
                    view
                )
            }
            ChatMessageType.FILE.value -> {
                try {
                    if (data.senderId == userId) {
                        val i = Intent(Intent.ACTION_VIEW)
                        val file = File(data.objectProperties?.localUri)
                        val uri = FileProvider.getUriForFile(
                            requireContext(),
                            "gg.turnip.android.fileprovider",
                            file
                        )

                        val mimeTypes = listOf(
                            "video/mp4",
                            "video/quicktime",
                            "video/x-msvideo",
                            "video/x-ms-wmv"
                        )
                        if (mimeTypes.contains(file.mimeType)) {
                            childFragmentManager.beginTransaction().add(
                                VideoPlayerFragment.newInstance(
                                    data
                                ), tag
                            ).commitAllowingStateLoss()
                            return
                        }
                        i.setDataAndType(uri, file.mimeType)
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        trackViewFileEvent(file.mimeType ?: "")
                        startActivity(i)
                    } else {
                        if (data.download != null) {
                            val i = Intent(Intent.ACTION_VIEW)
                            val file = File(data.download?.fileSavedUri)
                            val uri = FileProvider.getUriForFile(
                                requireContext(),
                                "gg.turnip.android.fileprovider",
                                file
                            )
                            val mimeTypes = listOf(
                                "video/mp4",
                                "video/quicktime",
                                "video/x-msvideo",
                                "video/x-ms-wmv"
                            )
                            if (mimeTypes.contains(file.mimeType)) {
                                childFragmentManager.beginTransaction().add(
                                    VideoPlayerFragment.newInstance(
                                        data
                                    ), tag
                                ).commitAllowingStateLoss()
                                return
                            }
                            i.setDataAndType(uri, file.mimeType)
                            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            trackViewFileEvent(file.mimeType ?: "")
                            startActivity(i)

                        } else
                            onDownloadClicked(data)
                    }

                } catch (exception: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "Cannot find application to open file",
                        Toast.LENGTH_LONG
                    )
                        .show()
                }
            }
            ChatMessageType.IMAGE.value -> {
                onImageClicked(data)
            }
            ChatMessageType.VIDEO.value -> {
                try {
                    if (data.senderId == userId) {
                        val i = Intent(Intent.ACTION_VIEW)
                        val file = File(data.objectProperties?.localUri)
                        val uri = FileProvider.getUriForFile(
                            requireContext(),
                            "gg.turnip.android.fileprovider",
                            file
                        )

                        val mimeTypes = listOf(
                            "video/mp4",
                            "video/quicktime",
                            "video/x-msvideo",
                            "video/x-ms-wmv"
                        )
                        if (mimeTypes.contains(file.mimeType)) {
                            childFragmentManager.beginTransaction().add(
                                VideoPlayerFragment.newInstance(
                                    data
                                ), tag
                            ).commitAllowingStateLoss()
                            return
                        }
                        i.setDataAndType(uri, file.mimeType)
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        trackViewFileEvent(file.mimeType ?: "")
                        startActivity(i)
                    } else {
                        if (data.download != null) {
                            val i = Intent(Intent.ACTION_VIEW)
                            val file = File(data.download?.fileSavedUri)
                            val uri = FileProvider.getUriForFile(
                                requireContext(),
                                "gg.turnip.android.fileprovider",
                                file
                            )
                            val mimeTypes = listOf(
                                "video/mp4",
                                "video/quicktime",
                                "video/x-msvideo",
                                "video/x-ms-wmv"
                            )
                            if (mimeTypes.contains(file.mimeType)) {
                                childFragmentManager.beginTransaction().add(
                                    VideoPlayerFragment.newInstance(
                                        data
                                    ), tag
                                ).commitAllowingStateLoss()
                                return
                            }
                            i.setDataAndType(uri, file.mimeType)
                            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            trackViewFileEvent(file.mimeType ?: "")
                            startActivity(i)

                        } else
                            onDownloadClicked(data)
                    }

                } catch (exception: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "Cannot find application to open file",
                        Toast.LENGTH_LONG
                    )
                        .show()
                }
            }
            else -> {
                getUrl(
                    (view as MaterialTextView)?.text,
                    view
                )
            }
        }

    }

    private fun onBackPressed() {
        if (!findNavController().popBackStack()) {
            // Call finish() on your Activity
            requireActivity().finish()
        }

    }

    private fun isMyMessage(message: RoomChatMessage?): Boolean {
        return message?.senderId == userId
    }

    private fun isSelf(data: RoomChatMessage): Boolean {
        return data.senderId == userId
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

    fun containsLink(input: String): Boolean {
        var result = false
        var reg =
            Regex("([a-zA-Z0-9]+://)?([a-zA-Z0-9_]+:[a-zA-Z0-9_]+@)?([a-zA-Z0-9.-]+\\.[A-Za-z]{2,4})(:[0-9]+)?(/.*)?")
        if (reg.containsMatchIn(input)) {
            result = true
        }
        val parts = input.split("\\s+".toRegex()).toTypedArray()
        for (item in parts) {
            if (Patterns.WEB_URL.matcher(input).matches()) {
                result = true
                break
            }
        }
        return result
    }

    private fun logEnterChatRoomEvent() {

        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("user_id", userId)
            )
            if (roomInfo?.roomType == RoomType.CHAT.value) {
                AnalyticsApiImpl.trackOnFirebase(
                    requireContext(),
                    Analytics.TA_ENTER_CHATROOM,
                    properties
                )
            } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                AnalyticsApiImpl.trackOnFirebase(
                    requireContext(),
                    Analytics.TA_OPEN_CHAT_AUDIOROOM,
                    properties
                )
            }
        }
    }

    private fun setupView() {
        logEnterChatRoomEvent()
        if (roomInfo?.isRoomEnded() == true) {
            showRoomEndedView()
        } else if (roomInfo?.roomEntryAllowed == false) {
            locked_state_view.visibility = View.VISIBLE
        } else {
            if (roomInfo?.isBanned == true) {
                locked_state_view.visibility = View.VISIBLE
            } else {
                locked_state_view.visibility = View.GONE
            }
        }
        roomInfo?.let {
            if (AudioRoomCommonUtils.hasEditRoomPermissions(it.permissions)) {
                pin_place.visibility = View.VISIBLE
                close_button.visibility = View.VISIBLE
                edit_button.visibility = View.VISIBLE
                create_poll.visibility = View.VISIBLE
            } else {
                pin_place.visibility = View.GONE
                close_button.visibility = View.GONE
                edit_button.visibility = View.GONE
                create_poll.visibility = View.GONE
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

            if (it.slowModeChatInterval > 0) {
                slow_mode_alert.visibility = View.VISIBLE
            } else {
                slow_mode_alert.visibility = View.GONE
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
                    RoomRemoteConfigHelper.getDouble(KEY_AUDIO_ROOM_CHAT_TEXT_MAX_COUNT)
                        ?.toInt()
                        ?: 500
            }
            else -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_AUDIO_ROOM_CHAT_TEXT_MAX_COUNT)
                        ?.toInt()
                        ?: 500
            }
        }

        // only set max character limit for non admins/owners.
        if (AudioRoomCommonUtils.hasBypassMaxCharPermission(roomInfo?.permissions).not())
            payments_text.maxLength(CHAT_TEXT_MAX_COUNT)
        // initialize ChatInput View.
        setChatInputViewState(ChatInputState.INITIALIZED, null)
        sameChatTimeOut = RoomRemoteConfigHelper.getDouble(KEY_SAME_CHAT_TIMEOUT)?.toInt()
            ?: 30
        roomChatVieModel.setSameChatTimeOut(sameChatTimeOut)

        if (roomInfo?.privilegedChat == true) {
            enablePriviligeChatMode()
        }
    }

    private fun showRoomEndedView() {
        locked_state_view.visibility = View.GONE
        if (AudioRoomCommonUtils.isOwner(roomInfo?.role)) {
            see_stats_footer.visibility = View.VISIBLE
        } else {
            room_ended_view.visibility = View.VISIBLE
        }
        reply_in_chat.visibility = View.GONE
    }

    private fun EditText.maxLength(max: Int) {
        this.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(max))
    }

    private val userName =
        "${RoomPrefsUtil.getUserFirstName()} ${RoomPrefsUtil.getUserLastName()}"

    private val profilePic: String = RoomPrefsUtil.getProfileUrl()

    private fun wireListener() {
        scroll_to_bottom_container.setOnClickListener {
            chatsRV.smoothScrollToPosition(chatsListAdapter!!.itemCount - 1)
            Handler(Looper.getMainLooper()).postDelayed({
                resetPollsViewPosition()
            }, 1000)


        }
        upload_image.setOnClickListener {

            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    listOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                )
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PermissionHelper.requestPermissions(
                        requireParentFragment().requireParentFragment(),
                        listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                        PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
                    ) {
                        PermissionConfirmationDialog.getInstance(
                            "Require Read External Storage permission to let you select thumbnail image from your phone",
                            it
                        ).show(
                            requireParentFragment().requireParentFragment().childFragmentManager,
                            "Permission Dialog"
                        )
                    }
                }
            } else {
                imagePickerLauncher?.launch(
                    ImagePickerConfig {
                        theme = R.style.ImageSelectorTheme
                        mode = ImagePickerMode.SINGLE
                        returnMode =
                            ReturnMode.NONE // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
                        isFolderMode = true // set folder mode (false by default)
                        folderTitle = "Folder" // folder selection title
                        imageTitle = "Tap to select" // image selection title
                        doneButtonText = "DONE"
                        isShowCamera = false
                        isIncludeVideo = true
                        // done button text
                    }
                )
            }

        }
        upload_file.setOnClickListener {
            val intent: Intent =
                if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                    Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
                } else {
                    Intent(Intent.ACTION_PICK, MediaStore.Video.Media.INTERNAL_CONTENT_URI)
                }
            val supportedMimeTypes = mapOf(
                "application/msword" to ".doc",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to ".docx",
                "application/pdf" to ".pdf",
                "text/rtf" to ".rtf",
                "application/rtf" to ".rtf",
                "application/x-rtf" to ".rtf",
                "text/richtext" to ".rtf",
                "text/plain" to ".txt",
                "application/vnd.ms-powerpoint" to "ppt",
                "application/vnd.openxmlformats-officedocument.presentationml.presentation" to "pptx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" to "xlsx",
                "application/vnd.ms-excel" to "xls",
                "video/x-ms-wmv" to "Windows Media",
                "audio/m4a" to "MPEG-4",
                "audio/mpeg" to "mp3",
                "audio/x-wav" to "wav",
                "audio/mp4" to "m4a",
                "audio/aac" to "aac",
                "audio/mp3" to "mp3",
            )

            intent.action = Intent.ACTION_OPEN_DOCUMENT
            intent.putExtra(Intent.EXTRA_LOCAL_ONLY, true)
            intent.type = "application/*|text/*"
            intent.putExtra(Intent.EXTRA_MIME_TYPES, supportedMimeTypes.keys.toTypedArray())
            intent.putExtra("return-data", true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, false)
            }
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            activityResultLauncher?.launch(intent)

        }
        activity?.window?.decorView?.viewTreeObserver?.addOnGlobalLayoutListener {
            val r = Rect()
            // only perform any action when fragment is visible.
            if (isVisible) {
                activity?.let {
                    it.window.decorView.getWindowVisibleDisplayFrame(r)
                    val height = it.window.decorView.height
                    if (height - r.bottom > height * 0.1399) {
                        setChatInputViewState(ChatInputState.KEYBOARD_OPEN, null)
                    } else {
                        setChatInputViewState(ChatInputState.KEYBOARD_CLOSED, null)
                    }
                }
            }
        }

        submit_btn.setOnClickListener {

            if (!TextUtils.isEmpty(payments_text.text)) {
                val roomChatMessage = RoomChatMessage(
                    payments_text.text.toString(),
                    userName,
                    System.currentTimeMillis(),
                    System.currentTimeMillis(),
                    profilePic,
                    deleted = false,
                    senderId = userId,
                    status = MessageStatus.SUCCESS.value,
                    role = roomInfo?.role ?: ""
                )

                if ((AudioRoomCommonUtils.hasBypassSameChatTimeoutPermission(roomInfo?.permissions)).not()) {
                    if (roomChatVieModel.isSameAsLastMessage(roomChatMessage)) {
                        setChatInputViewState(
                            ChatInputState.ERROR_MSG_TIMEOUT,
                            InputStateMetaData(
                                null,
                                null,
                                resources.getString(
                                    R.string.chat_max_time_limit,
                                    sameChatTimeOut
                                )
                            )
                        )
                        return@setOnClickListener
                    }
                }

                if (roomContainerViewModel.postingLinksAllowed.value == false) {
                    if (AudioRoomCommonUtils.hasBypassChatModerationPermission(roomInfo?.permissions)
                            .not()
                        && containsLink(payments_text.text.toString())
                    ) {
                        setChatInputViewState(
                            ChatInputState.ERROR_CONTAINS_LINK,
                            InputStateMetaData(
                                null,
                                null,
                                resources.getString(
                                    R.string.chat_link_sending_disable
                                )
                            )
                        )
                        return@setOnClickListener
                    }
                }
                // otherwise send message.
                if (roomInfo?.roomType == RoomType.CHAT.value) {
                    trackSendChatEvent(
                        Analytics.TA_SEND_TEXT_CHAT_CHATROOM,
                        roomChatMessage.message
                    )
                } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                    trackSendChatEvent(
                        Analytics.TA_SEND_TEXT_CHAT_AUDIOROOM,
                        roomChatMessage.message
                    )
                }

                roomChatVieModel.sendMessage(
                    args!!.roomID, roomInfo?.club?._id ?: "",
                    roomChatMessage
                )
                setChatInputViewState(ChatInputState.MESSAGE_SENT, null)
            }
        }
        payments_text.addTextChangedListener {
            when (it?.length) {
                0, null -> {
                    character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
                    setChatInputViewState(ChatInputState.TYPING_INITIALIZED, null)
                }
                CHAT_TEXT_MAX_COUNT -> { // ERROR_CHAR_LIMIT
                    character_count.text =
                        "${it?.length}/${CHAT_TEXT_MAX_COUNT}"
                    setChatInputViewState(
                        ChatInputState.ERROR_CHAR_LIMIT,
                        InputStateMetaData(
                            it.length,
                            null,
                            resources.getString(R.string.chat_max_limit_text)
                        )
                    )

                }
                else -> { // TYPING_IN_PROGRESS
                    character_count.text =
                        "${it?.length}/${CHAT_TEXT_MAX_COUNT}"
                    setChatInputViewState(
                        ChatInputState.TYPING_IN_PROGRESS,
                        InputStateMetaData(
                            it.length,
                            null,
                            resources.getString(R.string.chat_max_time_limit)
                        )
                    )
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

        create_poll.setOnClickListener {
            launchCreatePoll()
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
                pinned_note_text.maxHeight = AudioRoomCommonUtils.dpToPixel(216, requireContext())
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
        see_stats_btn.setOnClickListener {
            showRoomStatsBottomsheet()
        }
    }

    private fun showRoomStatsBottomsheet() {
        roomInfo?.let {
            RoomStatsBottomsheet.newInstance(it).show(childFragmentManager, RoomStatsBottomsheet::class.java.simpleName)
        }
    }

    private fun launchCreatePoll() {
        findNavController().navigate(
            RoomDetailsContainerFragmentDirections
                .actionRoomDetailsContainerFragmentToCreatePollsFragment(
                    roomInfo!!._id,
                    roomInfo!!.club!!._id
                )
        )
    }

    private fun requestFileReadWritePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermissionHelper.requestPermissions(
                requireParentFragment().requireParentFragment(),
                listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
            ) {
                PermissionConfirmationDialog.getInstance(
                    "Require Read External Storage permission to let you select thumbnail image from your phone",
                    it
                ).show(
                    requireParentFragment().requireParentFragment().childFragmentManager,
                    "Permission Dialog"
                )
            }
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


    private fun onItemAdded() {
        if (chatsRV == null) {
            return
        }
        chatsListAdapter?.let {
            val rvLayoutManager = chatsRV?.layoutManager as LinearLayoutManager
            val size = it.itemCount
            val lastVisibleItem = rvLayoutManager.findLastVisibleItemPosition()
            Log.d(TAG, "onItemAdded: lastVisibleItem $lastVisibleItem size $size")
            when {
                lastVisibleItem == -1 -> {
                    chatsRV.scrollToPosition(size - 1)
                    showNewChatCount()
                }
                lastVisibleItem >= size - 2 -> {
                    chatsRV.scrollToPosition(size - 1)
                }
                lastVisibleItem <= size - 2 -> {
                    showNewChatCount()
                }
            }
        }

    }

    private fun subscribeToFirebaseForChat() {
        roomChatVieModel.subscribeToFirebaseDB(
            args!!.roomID,
            args!!.clubId,
            object : RoomChatListener {

                override fun onChatAdded(message: RoomChatMessage) {
                    chatSavedFiles?.firstOrNull { message.pushKey == it.pushKey }?.let {
                        message.download = Download(it.downloadState, it.localUri)
                    }
                    if (isVisible.not()) {
                        (parentFragment as RoomDetailsContainerFragment?)?.showChatBadge()
                    } else {
                        (parentFragment as RoomDetailsContainerFragment?)?.resetAndHideChatBadge()
                    }
                    chatsListAdapter?.onChatAdded(message)
                    onItemAdded()

                    empty_chat_state?.visibility = View.GONE
                    chatsRV?.visibility = View.VISIBLE
                }

                override fun onChatDeleted(message: RoomChatMessage) {
                    chatsListAdapter?.onChatRemoved(message)
                }

                override fun onChatUpdated(message: RoomChatMessage) {
                    chatSavedFiles?.firstOrNull { message.pushKey == it.pushKey }?.let {
                        message.download = Download(it.downloadState, it.localUri)
                    }
                    chatsListAdapter?.onChatUpdated(message)

                }

                override fun onOlderMessagesFetched(list: List<RoomChatMessage>) {
                    chatsListAdapter?.onOlderMessagesFetched(list)
                }

            })
    }

    var chatSavedFiles: List<ChatFilesSaved>? = null

    private fun wireObserver() {
        TurnipRoomDatabaseClient.instance.chatFilesSavedDao()
            .getAllFilesObserver(args?.roomID ?: "")
            .observe(viewLifecycleOwner) {
                chatSavedFiles = it
                it.forEach { chatFileSaved ->
                    chatsListAdapter?.onChatFileStatusUpdated(chatFileSaved)
                }
            }

        roomChatVieModel.allUsersReactions.observe(viewLifecycleOwner) {
            it?.let {
                val allUserReactions = ArrayList(it.second)
                ViewAllReactionsBottomSheet.newInstance(allUserReactions, object :
                    ViewAllReactionAdapter.ItemClickListener {
                    override fun removeReactionClicked(
                        pushKey: String?,
                        userReactionValue: gg.turnip.chat.ui.data.UserReactionValue
                    ) {
                        onReactionUnLikeClicked(pushKey)
                    }
                }, it.first).show(childFragmentManager, tag)
                if (roomInfo?.roomType == RoomType.CHAT.value) {
                    trackViewReactionEvent(
                        TA_VIEW_CHAT_REACTION_CHAT_ROOM,
                        allUserReactions.count().toString(),
                        it.first
                    )

                } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                    trackViewReactionEvent(
                        TA_VIEW_CHAT_REACTION_AUDIO_ROOM,
                        allUserReactions.count().toString(),
                        it.first
                    )

                }
            }
            roomChatVieModel.allUsersReactions.postValue(null)
        }

//        roomChatVieModel.roomChatFirebaseData.observe(
//            viewLifecycleOwner
//        ) { list ->
//            synchronized(chatsList) {
//                if (list.isNullOrEmpty().not()) {
//                    if (chatsList.size == 0) {
//                        val result = viewLifecycleOwner.lifecycleScope.async {
//                            val result = TurnipRoomDatabaseClient.instance.chatFilesSavedDao()
//                                .getAllFile(args?.roomID ?: "")
//                            result.forEach { chatFileSaved ->
//                                val item = list.find { chatFileSaved.pushKey == it.pushKey }
//                                item?.download =
//                                    Download(chatFileSaved.downloadState, chatFileSaved.localUri)
//                            }
//
//                            requireActivity().runOnUiThread {
//                                chatsList.addAll(list)
//                                updateChatList(chatsList)
//                            }
//                        }
//                    } else {
//                        shouldUpdateBadgeCount = list.size - chatsList.size > 0
//                        chatsList.clear()
//                        chatsList.addAll(list)
//                        updateChatList(chatsList)
//                        if (isVisible.not() && shouldUpdateBadgeCount) {
//                            (parentFragment as RoomDetailsContainerFragment).showChatBadge()
//                        }
//                    }
//                } else {
//                    empty_chat_state.visibility = View.VISIBLE
//                    chatsRV.visibility = View.GONE
//                }
//            }
//            shouldUpdateBadgeCount = true
//        }


        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<RoomDetailsResponse> -> {
                    roomInfo = state.data.data
                    setupView()
                    subscribeToPusher()
                    roomChatVieModel.addIconMap(roomInfo!!.roleIconMap)
                    subscribeToFirebaseForChat()
                }
            }
        }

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

        roomContainerViewModel.chatSlowModeValue.observe(viewLifecycleOwner, Observer {
            when (it) {
                true -> {
                    slow_mode_alert.visibility = View.VISIBLE
                    roomChatVieModel.setSlowModeValue(10000)
                }
                else -> {
                    slow_mode_alert.visibility = View.GONE
                    roomChatVieModel.setSlowModeValue(0)
                }
            }
        })


        roomContainerViewModel.privilegedChatModeValue.observe(viewLifecycleOwner, Observer {
            when (it) {
                true -> {
                    enablePriviligeChatMode()
                }
                false -> {
                    disablePriviligeChatMode()
                }
            }
        })

    }


    private fun subscribeToPusher() {

        // only subscribe to pusher events for rooms that are of type chat.
        // For rooms types, these events are handled by the RoomService.
        if (roomInfo?.roomType == RoomType.CHAT.value)
            sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner) {
                onPusherRoomEvent(it.getContentIfNotHandled())
            }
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

    private fun unSubscribeToFirebaseForChat() {
        roomChatVieModel.unSubscribeToFirebaseDB(args!!.roomID, roomInfo?.club?._id)
    }


    fun addTextNoteFromHost(text: String) {
        roomInfo?._id?.let {
            roomContainerViewModel.updateNoteFromHost(requireContext(), text, it)
        }
    }

    override fun onStart() {
        super.onStart()
        if (chatsListAdapter?.itemCount ?: 0 > 0) {
            chatsRV.visibility = View.VISIBLE
            empty_chat_state?.visibility = View.GONE
        } else {
            chatsRV.visibility = View.GONE
            empty_chat_state?.visibility = View.VISIBLE
        }
    }


    override fun onStop() {
        super.onStop()
        countDownTimer?.cancel()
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
                            (chatsRV.layoutManager as? LinearLayoutManager)?.findFirstVisibleItemPosition()
                        pos?.let {
                            //TODO directional fetch true/false
                            if (it == 0) {
                                roomChatVieModel.fetchOlderMessages(chatsListAdapter!!.getItem(pos).pushKey)
                            }
                        }
                    }

                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val rvLayoutManager = chatsRV.layoutManager as LinearLayoutManager
                    if (rvLayoutManager.findLastVisibleItemPosition() == -1 || rvLayoutManager.findLastVisibleItemPosition() <= chatsListAdapter!!.itemCount - 2) {
                        changePollsViewPosition()
                        scroll_to_bottom_container.visibility = View.VISIBLE
                    } else {
                        resetPollsViewPosition()
                        scroll_to_bottom_container.visibility = View.GONE
                        resetAndHideNewChatCount()
                    }
                }
            })
    }

    private fun resetPollsViewPosition() {
        parentFragment?.let {
            if (parentFragment is RoomDetailsContainerFragment)
                (parentFragment as RoomDetailsContainerFragment).resetPollsViewPosition()
        }
    }

    private fun changePollsViewPosition() {
        parentFragment?.let {
            if (parentFragment is RoomDetailsContainerFragment)
                (parentFragment as RoomDetailsContainerFragment).changePollsViewPosition()
        }
    }

    override fun onDeleteClicked(pushKey: String?, message: RoomChatMessage?) {
        if (AudioRoomCommonUtils.hasDeleteRoomChatPermission(roomInfo?.permissions) || isMyMessage(
                message
            )
        ) {
            roomChatVieModel.deleteMessage(
                args?.roomID,
                roomInfo?.club?._id,
                pushKey ?: "",
                message?.objectKey
            )
        }

    }

    val userId = Prefs.getString(Constants.USER_ID)

    override fun onPause() {
        super.onPause()
        roomInfo?.let {
            roomChatVieModel.setRoomOffset(userId, it._id, it.club?._id)
        }
    }

    override fun onCopyClicked(message: String?) {
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("label", message)
        clipBoard.setPrimaryClip(clipData)
        Toast.makeText(context, "Message Copied to Clipboard", Toast.LENGTH_SHORT).show()

    }

    private fun onImageClicked(data: RoomChatMessage?) {

        childFragmentManager.beginTransaction().add(
            ViewImageFullScreenFragment.newInstance(
                data?.objectKey ?: "",
                roomInfo?._id ?: "",
                roomInfo?.club?._id ?: "",
                data?.pushKey?:""
            ), tag
        ).commitAllowingStateLoss()
//        findNavController().navigate(RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToFullScreenImagePreviewFragment(data?.objectKey?:"",roomInfo?._id?:"",roomInfo?.club?._id?:""))
    }

    override fun onDownloadClicked(data: RoomChatMessage?) {
        if (RoomPermissionUtil.checkFileReadWritePermission(requireContext())) {
            RoomPermissionUtil.requestFileReadWritePermission(
                this,
                "Require read external permission to download file"
            )
        } else {

            val workManager = WorkManager.getInstance(requireContext())
            val workManagerData: Data.Builder = Data.Builder()
            workManagerData.putString("room_id", data?.roomId)
            workManagerData.putString("club_id", data?.clubId)
            workManagerData.putString("object_key", data?.objectKey)
            workManagerData.putString("push_key", data?.pushKey)
            workManagerData.putString("chat_message_type", data?.type)
            val workRequest = OneTimeWorkRequest.Builder(FileDownloadWorker::class.java)
                .setInputData(workManagerData.build())
                .build()
            workManager.getWorkInfoByIdLiveData(workRequest.id)
                .observe(this.viewLifecycleOwner) { workInfo: WorkInfo? ->
                    if (workInfo != null) {
                        val progress = workInfo.progress
                        val type = progress.getString(ARG_WORK_TYPE)
                        val fileFormat = progress.getString(ARG_FILE_TYPE)
                        val value = progress.getInt(ARG_PROGRESS, 0)
                        Log.d("WorkerProgress", " Type $type and progress $value ")
                        when (type) {
                            "file" -> {
                                if (roomInfo?.roomType == RoomType.CHAT.value) {
                                    trackSaveFileEvent(
                                        Analytics.TA_DOWNLOAD_FILE_CHATROOM,
                                        fileFormat ?: ""
                                    )
                                } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                                    trackSaveFileEvent(
                                        Analytics.TA_DOWNLOAD_FILE_AUDIOROOM,
                                        fileFormat ?: ""
                                    )
                                }
                                if (value == 100)
                                    Toast.makeText(
                                        requireContext(),
                                        "File saved in Download's folder.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                            "image" -> {
                                if (roomInfo?.roomType == RoomType.CHAT.value) {
                                    trackSaveImageEvent(Analytics.TA_SAVE_IMAGE_CHATROOM)
                                } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                                    trackSaveImageEvent(Analytics.TA_SAVE_IMAGE_AUDIOROOM)
                                }
                                if (value == 100)
                                    Toast.makeText(
                                        requireContext(),
                                        "Image saved to gallery",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                        }
                    }
                }
            workManager.enqueue(workRequest)
        }
    }


    override fun onReactionLikeBottomsheetClicked(message: RoomChatMessage?) {
        if (message?.userReaction.isNullOrEmpty()) {
            if (roomInfo?.roomType == RoomType.CHAT.value) {
                trackSendReactionEvent(
                    Analytics.TA_ADD_CHAT_REACTION_CHAT_ROOM,
                    TA_PROPERTY_REACTION_REACT_BUTTON, message?.pushKey
                )
            } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                trackSendReactionEvent(
                    Analytics.TA_ADD_CHAT_REACTION_AUDIO_ROOM,
                    TA_PROPERTY_REACTION_REACT_BUTTON,
                    message?.pushKey
                )
            }
        }
        onReactionLikeToggledClicked(message)
    }

    fun onReactionLikeToggledClicked(message: RoomChatMessage?) {
        if (message?.userReaction.isNullOrEmpty()) {

            roomChatVieModel.sendChatReactionLike(
                roomInfo?._id,
                roomInfo?.club?._id,
                message?.pushKey
            )
        } else {
            roomChatVieModel.unsendChatReactionLike(
                roomInfo?._id,
                roomInfo?.club?._id,
                message?.pushKey
            )
        }
    }

    fun onReactionLikeClicked(message: RoomChatMessage?) {

        if (message?.userReaction.isNullOrEmpty()) {
            if (roomInfo?.roomType == RoomType.CHAT.value) {
                trackSendReactionEvent(
                    Analytics.TA_ADD_CHAT_REACTION_CHAT_ROOM,
                    TA_PROPERTY_REACTION_DOUBLE_TAP,
                    message?.pushKey
                )
            } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
                trackSendReactionEvent(
                    Analytics.TA_ADD_CHAT_REACTION_AUDIO_ROOM,
                    TA_PROPERTY_REACTION_DOUBLE_TAP,
                    message?.pushKey
                )
            }
            roomChatVieModel.sendChatReactionLike(
                roomInfo?._id,
                roomInfo?.club?._id,
                message?.pushKey
            )
        }

    }

    fun onReactionUnLikeClicked(pushKey: String?) {
        roomChatVieModel.unsendChatReactionLike(roomInfo?._id, roomInfo?.club?._id, pushKey)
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


    private fun initializeChatInputView() {
        if (AudioRoomCommonUtils.hasBypassMaxCharPermission(roomInfo?.permissions))
            character_count.visibility = View.GONE
        else
            character_count.visibility = View.VISIBLE

        if (character_count.text.isEmpty())
            character_count.text = "0/$CHAT_TEXT_MAX_COUNT"

        if (payments_text.text.isEmpty()) {
            submit_btn.visibility = View.GONE
            showEnterChatView()
        } else {
            submit_btn.visibility = View.VISIBLE
            showSendChatView()
        }
        showChatInputError(false, null)
        timer_count.visibility = View.GONE

        //enable submit_btn to handle edge case.
        submit_btn.isEnabled = true
        submit_btn.isClickable = true
        roomChatVieModel.setIsSlowModeTimeOver(true)


    }

    private fun showChatInputError(show: Boolean, errorMessage: String?) {
//        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "").not())
        if (show) {
            tv_chat_error.text = errorMessage
            chat_Input_error_container.visibility = View.VISIBLE
            chat_text_container.background =
                resources.getDrawable(R.drawable.send_message_background_rounded_border_yellow)
        } else {
            chat_Input_error_container.visibility = View.GONE
            chat_text_container.background =
                resources.getDrawable(R.drawable.send_message_background_rounded_border_grey_black)
        }
    }


    private fun resetSendChatView() {
        chat_Input_error_container.visibility = View.GONE
        character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
        payments_text.text.clear()
        showEnterChatView()
    }

    private fun showSendChatView() {
        submit_btn.visibility = View.VISIBLE
        submit_btn?.setImageResource(R.drawable.ic_send_chat_enable)
        if (AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: emptyList())) {
            pin_place.visibility = View.GONE
            create_poll.visibility = View.GONE
        }
    }

    private fun showEnterChatView() {
        submit_btn?.setImageResource(R.drawable.ic_send_chat_disable)
        if (AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: emptyList())) {
            pin_place.visibility = View.VISIBLE
            create_poll.visibility = View.VISIBLE
        }
    }


    private fun setChatInputViewState(
        chatInputViewState: ChatInputState,
        inputStateMetaData: InputStateMetaData?
    ) {
        val currentChatInputState = roomChatVieModel.getChatInputViewState()
        if (currentChatInputState != chatInputViewState) {
            roomChatVieModel.setChatInputViewState(chatInputViewState)
            when (chatInputViewState) {
                ChatInputState.INITIALIZED -> {
                    initializeChatInputView()
                }
                ChatInputState.KEYBOARD_OPEN -> {
                    if (AudioRoomCommonUtils.hasBypassMaxCharPermission(roomInfo?.permissions)) {
                        character_count.visibility = View.GONE
                    } else {
                        if (timer_count.isVisible.not())
                            character_count.visibility = View.VISIBLE
                    }

                    submit_btn.visibility = View.VISIBLE

                }

                ChatInputState.KEYBOARD_CLOSED -> {
                    if (AudioRoomCommonUtils.hasBypassMaxCharPermission(roomInfo?.permissions)) {
                        character_count.visibility = View.GONE
                    } else {
                        if (payments_text.text.isNullOrEmpty() || (timer_count.isVisible)) {
                            character_count.visibility = View.GONE
                        } else {
                            character_count.visibility = View.VISIBLE
                        }
                    }
                    // only hide submit button if no text is present on screen
                    if (payments_text.text.isEmpty())
                        submit_btn.visibility = View.GONE
                }

                ChatInputState.TYPING_INITIALIZED -> {
                    if (roomChatVieModel.isSlowModeTimeOver()) {
//                        character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
                        character_count.visibility = View.VISIBLE
                        timer_count.visibility = View.GONE
                        showEnterChatView()
                        showChatInputError(false, null)
                    }
                }

                ChatInputState.TYPING_IN_PROGRESS -> {
                    if (roomChatVieModel.isSlowModeTimeOver()) {
//                        character_count.text =
//                            "${inputStateMetaData?.textLength}/${CHAT_TEXT_MAX_COUNT}"
                        character_count.visibility = View.VISIBLE
                        timer_count.visibility = View.GONE
                        showSendChatView()  // TYPING_IN_PROGRESS
                        showChatInputError(false, null)
                    }
                }
                ChatInputState.ERROR_CHAR_LIMIT -> {
                    if (roomChatVieModel.isSlowModeTimeOver() && AudioRoomCommonUtils.hasBypassMaxCharPermission(
                            roomInfo?.permissions
                        ).not()
                    ) {
//                        character_count.text =
//                            "${inputStateMetaData?.textLength}/$CHAT_TEXT_MAX_COUNT"
                        showSendChatView()
                        showChatInputError(true, inputStateMetaData?.errorMessage ?: "")
                    }
                }

                ChatInputState.ERROR_CONTAINS_LINK -> {
                    showEnterChatView()
                    showChatInputError(true, inputStateMetaData?.errorMessage ?: "")
                }

                ChatInputState.ERROR_MSG_TIMEOUT -> {
                    if (AudioRoomCommonUtils.hasBypassSameChatTimeoutPermission(roomInfo?.permissions)
                            .not()
                    ) {
                        showEnterChatView()
                        showChatInputError(true, inputStateMetaData?.errorMessage ?: "")
                        character_count.visibility = View.GONE
                        timer_count.visibility = View.VISIBLE
                        countDownTimer?.cancel()
                        countDownTimer = object :
                            CountDownTimer(
                                roomChatVieModel.timeLeftForSameLastMessage(),
                                1000
                            ) {
                            override fun onTick(duration: Long) {
                                val Mmin = duration / 1000 / 60
                                val Ssec = duration / 1000 % 60
                                if (Ssec < 10) {
                                    timer_count.text = "$Mmin:0$Ssec"
                                } else timer_count.text = ("$Mmin:$Ssec")
                            }

                            override fun onFinish() {
                                timer_count.visibility = View.GONE
                                character_count.visibility = View.VISIBLE
                                showChatInputError(false, null)
                                showSendChatView()
                            }
                        }.start()
                    }
                }

                ChatInputState.MESSAGE_SENT -> {
                    resetSendChatView()
                    if (roomContainerViewModel.chatSlowModeValue.value == true && AudioRoomCommonUtils.hasBypassSlowModePermission(
                            roomInfo?.permissions
                        ).not()
                    ) {
                        setChatInputViewState(ChatInputState.WAITING_SLOW_MODE, null)
                    }
                }

                ChatInputState.WAITING_SLOW_MODE -> {
                    showEnterChatView()
                    submit_btn.isEnabled = false
                    submit_btn.isClickable = false
                    character_count.visibility = View.INVISIBLE
                    timer_count.visibility = View.VISIBLE
                    countDownTimer?.cancel()
                    roomChatVieModel.setIsSlowModeTimeOver(false)
                    countDownTimer = object :
                        CountDownTimer(roomChatVieModel.timeLeftForSlowMode(), 1000) {
                        override fun onTick(duration: Long) {
                            val Mmin = duration / 1000 / 60
                            val Ssec = duration / 1000 % 60
                            if (Ssec < 10) {
                                timer_count.text = "$Mmin:0$Ssec"
                            } else timer_count.text = ("$Mmin:$Ssec")
                        }

                        override fun onFinish() {
                            setChatInputViewState(ChatInputState.WAITING_SLOW_MODE_END, null)
                        }
                    }.start()
                }

                ChatInputState.WAITING_SLOW_MODE_END -> {
                    submit_btn.isEnabled = true
                    submit_btn.isClickable = true
                    roomChatVieModel.setIsSlowModeTimeOver(true)
                    timer_count.visibility = View.GONE
                    character_count.visibility = View.VISIBLE
                    if (payments_text.text.isEmpty()) {
                        showEnterChatView()
                    } else {
                        showSendChatView()
                    }
                }
            }
        }
    }

    fun blockUser(userName: String?) {
        BlockUserBottomSheet.newInstance(
            userName ?: "user",
            object : BlockUserBottomSheet.BlockUSerBottomSheetListener {
                override fun showBlockUserNotification(userName: String?) {
                    (parentFragment as RoomDetailsContainerFragment).showInternalNotificationView(
                        "$userName is blocked and won’t be able to see your profile or send you a direct message.",
                        R.color.turnipLightYellow
                    )

                }
            }).show(childFragmentManager, tag)
    }


    private fun disablePriviligeChatMode() {
        reply_in_chat_disabled.visibility = View.GONE
    }

    private fun enablePriviligeChatMode() {
        if (AudioRoomCommonUtils.hasPrivilegeChatPermission(roomInfo?.permissions).not()) {
            reply_in_chat_disabled.visibility = View.VISIBLE
            // show back again chat input error view,
            // it was hidden so that reply in chat disabled view does not take too much height
            chat_Input_error_container.visibility = View.GONE
        }

    }

    fun trackSendChatEvent(eventName: String, textSent: String) {
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("char_count", textSent.length.toString()),
                Property("user_role", roomInfo?.role ?: "")

            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }

    }


    fun trackSendReactionEvent(eventName: String, reactionUx: String, pushKey: String?) {
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("chat_id", pushKey ?: ""),
                Property("reaction_ux", reactionUx),

                )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }

    }


    fun trackViewReactionEvent(eventName: String, reactionCount: String, pushKey: String?) {
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("reaction_count", reactionCount),
                Property("chat_id", pushKey ?: ""),

                )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }

    }

    fun trackSendImageEvent() {
        var eventName = Analytics.TA_SEND_IMAGE_CHAT_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_SEND_IMAGE_CHAT_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("image_count", 1.toString()),
                Property("user_role", roomInfo?.role ?: "")
            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }
    }

    fun trackSaveImageEvent(eventName: String) {
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id)
            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }

    }

    fun trackSaveFileEvent(eventName: String, fileFormat: String) {
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("file_format", fileFormat)
            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }
    }

    fun trackSendFileEvent(fileFormat: String) {
        var eventName: String = Analytics.TA_SEND_FILE_CHATROOM
        if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = TA_SEND_FILE_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("file_format", fileFormat),
                Property("user_role", roomInfo?.role ?: "")

            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }
    }

    fun trackViewFileEvent(mimeType: String) {
        var eventName: String = ""
        if (roomInfo?.roomType == RoomType.CHAT.value) {
            eventName = Analytics.TA_VIEW_FILE_CHATROOM
        } else if (roomInfo?.roomType == RoomType.AUDIO.value) {
            eventName = Analytics.TA_VIEW_FILE_AUDIOROOM
        }
        roomInfo?.let {
            val properties = listOf<Property>(
                Property("club_id", it.club?._id ?: ""),
                Property("room_id", it._id),
                Property("file_format", FileUtil.humanReadableMimeType(mimeType ?: ""))
            )
            AnalyticsApiImpl.trackOnFirebase(requireContext(), eventName, properties)
        }
    }


    private fun showNewChatCount() {
        newMessageCounter++
        if (newMessageCounter > 9) {
            tv_new_message_count.text = "9+"
        } else {
            tv_new_message_count.text = "$newMessageCounter"
        }
        tv_new_message_count.visibility = View.VISIBLE
        scroll_to_bottom_container.visibility = View.VISIBLE
    }

    fun resetAndHideNewChatCount() {
        newMessageCounter = 0
        tv_new_message_count.visibility = View.GONE
    }

    interface RoomChatListener {
        fun onChatAdded(message: RoomChatMessage)
        fun onChatDeleted(message: RoomChatMessage)
        fun onChatUpdated(message: RoomChatMessage)
        fun onOlderMessagesFetched(list: List<RoomChatMessage>)
    }

    override fun sendImageMessage(selectedMediaUri: String?, roomChatMessage: RoomChatMessage?) {
        trackSendImageEvent()
        roomChatVieModel.sendImageMessage(
            args!!.roomID, roomInfo?.club?._id ?: "",
            RoomChatMessage(
                message = roomChatMessage?.message?:"",
                sender = userName,
                System.currentTimeMillis(),
                System.currentTimeMillis(),
                profilePic,
                deleted = false,
                senderId = userId,
                status = MessageStatus.SENDING.value,
                role = roomInfo?.role ?: ""
            ),
            ImageChatMessageData(),
            selectedMedia?.uri
        )
    }

    override fun sendVideoMessage(selectedMediaUri: String?, roomChatMessage: RoomChatMessage?) {
        val file = ScopeStoreUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
            val mimeTypes = listOf(
                "video/mp4",
                "video/quicktime",
                "video/x-msvideo",
                "video/x-ms-wmv"
            )
            if (mimeTypes.contains(file?.mimeType)) {
                roomChatVieModel.sendVideoFileMessage(
                    args!!.roomID, roomInfo?.club?._id ?: "",
                    RoomChatMessage(
                        message = roomChatMessage?.message ?:"",
                        sender = userName,
                        System.currentTimeMillis(),
                        System.currentTimeMillis(),
                        profilePic,
                        deleted = false,
                        senderId = userId,
                        status = MessageStatus.SENDING.value,
                        role = roomInfo?.role ?: ""
                    ),
                    VideoChatMessageData(
                        file?.name,
                        file?.length().toString(),
                        file?.mimeType ?: "unknown"
                    ),
                    file?.toUri(),
                    file?.path
                )
                trackSendFileEvent(file?.mimeType ?: "")
            }
    }

}