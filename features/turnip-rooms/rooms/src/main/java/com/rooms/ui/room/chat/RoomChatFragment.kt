package com.rooms.ui.room.chat

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.InputFilter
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
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomChatBinding
import com.google.android.material.textview.MaterialTextView
import com.rooms.appState.RoomObjectPool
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
import com.rooms.ui.views.listeners.TurnipDoubleClickListener
import com.rooms.ui.views.listeners.TurnipEmojiClickListener
import com.rooms.util.Analytics
import com.rooms.util.AnalyticsProperties.TA_PROPERTY_REACTION_DOUBLE_TAP
import com.rooms.util.AnalyticsProperties.TA_PROPERTY_REACTION_EMOJI_CLICK
import com.rooms.util.AnalyticsProperties.TA_PROPERTY_REACTION_REACT_BUTTON
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.KEY_AUDIO_ROOM_CHAT_TEXT_MAX_COUNT
import com.rooms.util.KEY_CHAT_ROOM_CHAT_TEXT_MAX_COUNT
import com.rooms.util.KEY_SAME_CHAT_TIMEOUT
import com.rooms.util.RoomChatEventTrackerHelper
import com.rooms.util.RoomChatUtil
import com.rooms.util.RoomPermissionUtil
import com.rooms.util.RoomRemoteConfigHelper
import com.rooms.util.StorageUtils
import com.rooms.worker.FileDownloadWorker
import com.rooms.worker.FileDownloadWorker.Companion.ARG_FILE_TYPE
import com.rooms.worker.FileDownloadWorker.Companion.ARG_PROGRESS
import com.rooms.worker.FileDownloadWorker.Companion.ARG_WORK_TYPE
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.chat.ui.data.Download
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.chat.ui.viewholder.MessageType
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.realtime.EventType
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.realtime.firebaseDatabase.data.FileChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.MessageStatus
import gg.turnip.realtime.firebaseDatabase.data.VideoChatMessageData
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper
import java.io.File

const val SMOOTH_SCROLL_THRESHOLD = 30

class RoomChatFragment : Fragment(), ChatItemLongClickBottomSheet.ChatItemBottomSheetListener,
    ImageMessagePreviewFragment.ImageMessagePreviewCallback,
    VideoMessagePreviewFragment.VideoMessagePreviewCallback {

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
    private var chatsListAdapter: ChatsListAdapter? = null
    private var chatsLayoutManager: LinearLayoutManager? = null
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val roomChatVieModel: ChatDetailsFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private var roomInfo: RoomInfo? = null
    private var args: RoomDetailsArgs? = null

    private var chatOffset = 0

    private var imagePickerLauncher: ImagePickerLauncher? = null
    var activityResultLauncher: ActivityResultLauncher<Intent>? = null
    var path = ArrayList<Uri>()

    private var selectedMedia: Image? = null

    private var CHAT_TEXT_MAX_COUNT: Int = 0
    var sameChatTimeOut: Int = 0
    private var countDownTimer: CountDownTimer? = null

    private var roomChatEventTrackerHelper: RoomChatEventTrackerHelper? = null

    private var userName = AuthPrefsUtil.getPrimaryClubName()
    private var profilePic: String = AuthPrefsUtil.getPrimaryClubIcon()

    val mBinding : FragmentRoomChatBinding by viewBinding(
        FragmentRoomChatBinding::bind)

    override fun onAttach(context: Context) {
        super.onAttach(context)
        roomChatEventTrackerHelper = RoomChatEventTrackerHelper(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        args = arguments?.getParcelable(ROOM_DETAILS_ARGS)

        activityResultLauncher = registerForActivityResult(
            StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val data = result.data
                val file = StorageUtils.copyFileIntoFilesDir(requireContext(), data?.data!!)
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
                        role = roomInfo?.role ?: "",
                        replyToMessageId = if (mBinding.replyToMessage.isVisible) roomChatVieModel.getReplyToMessage()?.pushKey else null
                    ),
                    roomChatVieModel.getReplyToMessage()?.takeIf { mBinding.replyToMessage.isVisible },
                    FileChatMessageData(
                        file?.name,
                        file?.length().toString(),
                        file?.mimeType ?: "unknown"
                    ),
                    file?.toUri(),
                    file?.path
                )
                roomChatEventTrackerHelper?.trackSendFileEvent(
                    roomInfo,
                    FileUtil.humanReadableMimeType(file?.mimeType ?: ""),
                    mBinding.replyToMessage.isVisible
                )
                hideReplyToMessagePreview()
                Handler(Looper.getMainLooper()).postDelayed({
                    scrollToLastMessage()
                }, 500)
            }
        }

        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedMedia = firstImage
            val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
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
                            role = roomInfo?.role ?: "",
                            replyToMessageId = if (mBinding.replyToMessage.visibility == View.VISIBLE) {
                                roomChatVieModel.getReplyToMessage()?.pushKey
                            } else null
                        ),
                        this,
                        roomInfo?.permissions,
                        roomInfo?.roomType
                    ), tag
                ).commitAllowingStateLoss()
                return@registerImagePicker
            } else {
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
                            role = roomInfo?.role ?: "",
                            replyToMessageId = if (mBinding.replyToMessage.visibility == View.VISIBLE) {
                                roomChatVieModel.getReplyToMessage()?.pushKey
                            } else null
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


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        subscribeToOnlineMembersUpdate()
        // Inflate the layout for this fragment
        return mBinding.root
    }

    private fun subscribeToOnlineMembersUpdate() {
        args?.let {
            roomContainerViewModel.subscribeToRoomMetaData(requireContext(), it.clubId, it.roomID)
        }
    }

    private fun unSubscribeToOnlineMembersUpdate() {
        args?.let {
            roomContainerViewModel.unSubscribeToRoomMetaData(it.clubId, it.roomID)
        }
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
                            Property("user_id", AuthPrefsUtil.getUserId())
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

        chatsLayoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        chatsLayoutManager?.stackFromEnd = true
        mBinding.chatsRV.layoutManager = chatsLayoutManager
        mBinding.chatsRV.recycledViewPool.setMaxRecycledViews(
            MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER.value,
            0
        );
        mBinding.chatsRV.recycledViewPool.setMaxRecycledViews(
            MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER_WITH_REPLY.value,
            0
        );
        mBinding.chatsRV.recycledViewPool.setMaxRecycledViews(
            MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER.value,
            0
        );
        mBinding.chatsRV.recycledViewPool.setMaxRecycledViews(
            MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER_WITH_REPLY.value,
            0
        );
        mBinding.chatsRV.adapter = chatsListAdapter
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
                val mimeTypes = RoomChatUtil.getSupportedVideoMimeTypes()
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
                roomChatEventTrackerHelper?.trackViewFileEvent(roomInfo, file.mimeType ?: "")
                startActivity(i)

            } else {
                onDownloadClicked(data)
            }
        }

        chatsListAdapter?.setViewOriginalMessageClickListener { view, position, pushKey ->
            pushKey?.let {
                val index = chatsListAdapter!!.findIndexOfMessage(it)
                if (index > -1) {
                    scrollToChatItem(index)
                    listScrolledUpdateView()
                }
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

        chatsListAdapter?.setOnEmojiReactionClickListener(object : TurnipEmojiClickListener(500) {
            override fun performEmojiClick(
                view: View?,
                position: Int,
                message: RoomChatMessage?,
                reactionKey: String?
            ) {
                if (message?.userReaction.isNullOrEmpty()) {
                    roomChatEventTrackerHelper?.trackSendReactionEvent(roomInfo, TA_PROPERTY_REACTION_EMOJI_CLICK,message?.pushKey)
                }
                onReactionLikeToggledClicked(message)
            }

        })
    }

    private fun scrollToChatItem(indexToScrollTo: Int) {
        val lastVisibleItem = chatsLayoutManager?.findLastVisibleItemPosition()
        val firstVisibleItem = chatsLayoutManager?.findFirstCompletelyVisibleItemPosition()
        firstVisibleItem?.takeIf { it <= indexToScrollTo && lastVisibleItem != null && indexToScrollTo <= lastVisibleItem }
            ?.run {
                //if item already visible
                chatsListAdapter?.executePendingViewUpdated()
            }
        if (lastVisibleItem != null && Math.abs(indexToScrollTo - lastVisibleItem) < SMOOTH_SCROLL_THRESHOLD) {
            mBinding.chatsRV.smoothScrollToPosition(indexToScrollTo)
        } else {
            mBinding.chatsRV.scrollToPosition(indexToScrollTo)
        }
    }

    private fun onChatItemSingleClicked(view: View, data: RoomChatMessage) {

        when (data.type) {
            ChatMessageType.CHAT.value -> {
                getUrl(
                    (view as MaterialTextView).text ?: "",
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

                        val mimeTypes = RoomChatUtil.getSupportedVideoMimeTypes()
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
                        roomChatEventTrackerHelper?.trackViewFileEvent(
                            roomInfo,
                            file.mimeType ?: ""
                        )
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
                            val mimeTypes = RoomChatUtil.getSupportedVideoMimeTypes()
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
                            roomChatEventTrackerHelper?.trackViewFileEvent(
                                roomInfo,
                                file.mimeType ?: ""
                            )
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

                        val mimeTypes = RoomChatUtil.getSupportedVideoMimeTypes()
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
                        roomChatEventTrackerHelper?.trackViewFileEvent(
                            roomInfo,
                            file.mimeType ?: ""
                        )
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
                            val mimeTypes = RoomChatUtil.getSupportedVideoMimeTypes()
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
                            roomChatEventTrackerHelper?.trackViewFileEvent(
                                roomInfo,
                                file.mimeType ?: ""
                            )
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

    fun getUrl(text: CharSequence?, widget: View?): Boolean {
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
        } else if (roomInfo?.roomEntryAllowed == false || roomInfo?.isBanned == true) {
            showLockedStateView()
        }
        roomInfo?.let {
            if (AudioRoomCommonUtils.hasEditRoomPermissions(it.permissions)) {
                mBinding.pinPlace.visibility = View.VISIBLE
                mBinding.pinChat.closeButton.visibility = View.VISIBLE
                mBinding.pinChat.editButton.visibility = View.VISIBLE
                mBinding.createPoll.visibility = View.VISIBLE
            } else {
                mBinding.pinPlace.visibility = View.GONE
                mBinding.pinChat.closeButton.visibility = View.GONE
                mBinding.pinChat.editButton.visibility = View.GONE
                mBinding.createPoll.visibility = View.GONE
            }

            if (it.hostNote.isNullOrEmpty().not()) {
                mBinding.pinChat.root.visibility = View.VISIBLE
                mBinding.pinChat.pinnedNoteText.text = it.hostNote
                mBinding.pinChat.pinnedNoteText.postDelayed({
                    if (isAdded) {
                        Log.d(
                            TAG,
                            "setupView: no of lines " + mBinding.pinChat.pinnedNoteText.lineCount + " text ${mBinding.pinChat.pinnedNoteText.text}"
                        )
                        mBinding.pinChat.expandNote.visibility =
                            if (mBinding.pinChat.pinnedNoteText.lineCount > 2) View.VISIBLE else View.GONE
                    }
                }, 200)
                mBinding.pinPlace.isActivated = true
            } else {
                mBinding.pinChat.root.visibility = View.GONE
                mBinding.pinPlace.isActivated = false
            }

            if (it.slowModeChatInterval > 0) {
                mBinding.slowModeAlert.visibility = View.VISIBLE
            } else {
                mBinding.slowModeAlert.visibility = View.GONE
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
            mBinding.paymentsText.maxLength(CHAT_TEXT_MAX_COUNT)
        // initialize ChatInput View.
        setChatInputViewState(ChatInputState.INITIALIZED, null)
        sameChatTimeOut = RoomRemoteConfigHelper.getDouble(KEY_SAME_CHAT_TIMEOUT)?.toInt()
            ?: 30
        roomChatVieModel.setSameChatTimeOut(sameChatTimeOut)

        if (roomInfo?.privilegedChat == true) {
            enablePriviligeChatMode()
        }
    }

    private fun showLockedStateView() {
        mBinding.lockedStateView.visibility = View.VISIBLE
        mBinding.replyInChat.visibility = View.GONE
    }

    private fun showRoomEndedView() {
        mBinding.lockedStateView.visibility = View.GONE
        if (AudioRoomCommonUtils.isAuthorisedToEndRoom(roomInfo?.permissions)) {
            mBinding.seeStatsFooter.visibility = View.VISIBLE
        } else {
            mBinding.roomEndedView.visibility = View.VISIBLE
        }
        mBinding.replyInChatContainer.visibility = View.GONE
    }

    private fun EditText.maxLength(max: Int) {
        this.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(max))
    }


    private fun scrollToLastMessage() {
        scrollToChatItem(chatsListAdapter!!.itemCount - 1)
        Handler(Looper.getMainLooper()).postDelayed({
            if(mBinding.replyToMessage.visibility != View.VISIBLE)
                resetPollsViewPosition()
            else
                changePollsViewPosition()
        }, 1000)
    }

    private fun wireListener() {
        mBinding.replyInChatDisabled.setOnClickListener {
            // do nothing. This is just to prevent the edit text below it from taking click
        }

        mBinding.lockedStateView.setOnClickListener {
            // do nothing. This is just to prevent the edit text below it from taking click
        }
        mBinding.scrollToBottomContainer.setOnClickListener {
            scrollToLastMessage()
            val properties = listOf(
                Property("club_id", roomInfo?.club?._id ?: ""),
                Property("room_id", roomInfo?._id ?: ""),
                Property("user_id", AuthPrefsUtil.getUserId())
            )
            AnalyticsApiImpl.trackOnFirebase(
                requireContext(),
                Analytics.TA_SEND_CLICK_SCROLL_TO_BOTTOM,
                properties
            )
        }
        mBinding.uploadImage.setOnClickListener {
            val permissionsNeeded = PermissionsUtil.getStoragePermissionsNeededList()

            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    permissionsNeeded
                )
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PermissionHelper.requestPermissions(
                        requireParentFragment().requireParentFragment(),
                        permissionsNeeded,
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
        mBinding.uploadFile.setOnClickListener {
            val intent: Intent =
                if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                    Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
                } else {
                    Intent(Intent.ACTION_PICK, MediaStore.Video.Media.INTERNAL_CONTENT_URI)
                }
            val supportedMimeTypes = RoomChatUtil.getSupportedFileMimeTypes()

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

        mBinding.submitBtn.setOnClickListener {

            if (!TextUtils.isEmpty(mBinding.paymentsText.text)) {
                val roomChatMessage = RoomChatMessage(
                    mBinding.paymentsText.text.toString(),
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
                        && RoomChatUtil.containsLink(mBinding.paymentsText.text.toString())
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

                if(mBinding.replyToMessage.visibility == View.VISIBLE) {
                    roomChatMessage.replyToMessageId = roomChatVieModel.getReplyToMessage()?.pushKey
                    Handler(Looper.getMainLooper()).postDelayed({
                        scrollToLastMessage()
                    }, 500)
                }
                // otherwise send message.
                roomChatEventTrackerHelper?.trackSendChatEvent(
                    roomInfo,
                    roomChatMessage.message,
                    !roomChatMessage.replyToMessageId.isNullOrEmpty()
                )

                roomChatVieModel.sendMessage(
                    args!!.roomID, roomInfo?.club?._id ?: "",
                    roomChatMessage,
                    replyToMessage = roomChatMessage.replyToMessageId?.let { roomChatVieModel.getReplyToMessage() }
                )
                setChatInputViewState(ChatInputState.MESSAGE_SENT, null)
            }
        }
        mBinding.paymentsText.addTextChangedListener {
            when (it?.length) {
                0, null -> {
                    mBinding.characterCount.text = "0/$CHAT_TEXT_MAX_COUNT"
                    setChatInputViewState(ChatInputState.TYPING_INITIALIZED, null)
                }
                CHAT_TEXT_MAX_COUNT -> { // ERROR_CHAR_LIMIT
                    mBinding.characterCount.text =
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
                    mBinding.characterCount.text =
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


        mBinding.pinPlace.setOnClickListener {
            if (mBinding.pinPlace.isActivated) {
                onRemovePinnedNoteClicked()
            } else {
                RoomHostNoteBottomSheet.newInstance(null)
                    .show(childFragmentManager, "room_host_note_bottomSheet")
            }
        }

        mBinding.createPoll.setOnClickListener {
            launchCreatePoll()
        }

        mBinding.pinChat.closeButton.setOnClickListener {
            onRemovePinnedNoteClicked()
        }

        mBinding.pinChat.editButton.setOnClickListener {
            RoomHostNoteBottomSheet.newInstance(mBinding.pinChat.pinnedNoteText.text.toString())
                .show(childFragmentManager, "room_host_note_bottomSheet")
        }

        mBinding.pinChat.expandNote.setOnClickListener {
            if (mBinding.pinChat.expandNote.rotation.toInt() == 180) {
                collapsePinnedNote()
            } else {
                mBinding.pinChat.expandNote.rotation = 180f
                mBinding.pinChat.pinnedNoteText.maxLines = Int.MAX_VALUE
                mBinding.pinChat.pinnedNoteText.maxHeight = AudioRoomCommonUtils.dpToPixel(216, requireContext())
            }
        }

        mBinding.paymentsText.setOnTouchListener { v, event ->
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
        mBinding.seeStatsBtn.setOnClickListener {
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

    private fun collapsePinnedNote() {
        mBinding.pinChat.expandNote.rotation = 0f
        mBinding.pinChat.pinnedNoteText.maxLines = 2
        mBinding.pinChat.pinnedNoteScroll.scrollTo(0, 0)

    }

    private fun onRemovePinnedNoteClicked() {
        RemoveHostNoteBottomSheet.newInstance()
            .show(childFragmentManager, "remove_host_note_bottomSheet")
    }


    private fun onItemAdded() {
        if (mBinding.chatsRV == null) {
            return
        }
        chatsListAdapter?.let {
            val rvLayoutManager = mBinding.chatsRV.layoutManager as LinearLayoutManager
            val size = it.itemCount
            val lastVisibleItem = rvLayoutManager.findLastVisibleItemPosition()
            Log.d(TAG, "onItemAdded: lastVisibleItem $lastVisibleItem size $size")
            when {
                lastVisibleItem == -1 -> {
                   scrollToChatItem(size - 1)
                    showNewChatCount()
                }
                lastVisibleItem >= size - 2 -> {
                    scrollToChatItem(size - 1)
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

                    mBinding.emptyChatState.visibility = View.GONE
                    mBinding.chatsRV.visibility = View.VISIBLE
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
                roomChatEventTrackerHelper?.trackViewReactionEvent(
                    roomInfo,
                    allUserReactions.count().toString(),
                    it.first
                )

            }
            roomChatVieModel.allUsersReactions.postValue(null)
        }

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

                else -> {}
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
                    mBinding.slowModeAlert.visibility = View.VISIBLE
                    roomChatVieModel.setSlowModeValue(10000)
                }
                else -> {
                    mBinding.slowModeAlert.visibility = View.GONE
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
            mBinding.chatsRV.visibility = View.VISIBLE
            mBinding.emptyChatState.visibility = View.GONE
        } else {
            mBinding.chatsRV.visibility = View.GONE
            mBinding.emptyChatState.visibility = View.VISIBLE
        }
        updateClubInfo()
    }

    private fun updateClubInfo() {
        userName = AuthPrefsUtil.getPrimaryClubName()
        profilePic = AuthPrefsUtil.getPrimaryClubIcon()
    }


    override fun onStop() {
        super.onStop()
        countDownTimer?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        RoomObjectPool.clearRoomInfo()
        unSubscribeToFirebaseForChat()
        unSubscribeToOnlineMembersUpdate()
    }

    // Scroll listener.
    private fun setupListenerPostListScroll() {
        mBinding.chatsRV.addOnScrollListener(
            object : RecyclerView.OnScrollListener() {

                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)

                    if (newState == SCROLL_STATE_IDLE) {
                        val pos =
                            chatsLayoutManager?.findFirstVisibleItemPosition()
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
                    listScrolledUpdateView()
                    //Handle Pending View update
                    chatsListAdapter?.run {
                        executePendingViewUpdated()
                    }
                }
            })
    }

    private fun listScrolledUpdateView() {
        if (chatsLayoutManager?.findLastVisibleItemPosition() == -1 || chatsLayoutManager!!.findLastVisibleItemPosition() <= chatsListAdapter!!.itemCount - 2) {
            changePollsViewPosition()
            mBinding.scrollToBottomContainer.visibility = View.VISIBLE
        } else {
            if(mBinding.replyToMessage.visibility != View.VISIBLE) {
                resetPollsViewPosition()
            } else
                changePollsViewPosition()
            mBinding.scrollToBottomContainer.visibility = View.GONE
            resetAndHideNewChatCount()
        }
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
                (parentFragment as RoomDetailsContainerFragment).changePollsViewPosition(
                    if (mBinding.replyToMessage.visibility == View.VISIBLE && mBinding.scrollToBottomContainer.visibility == View.VISIBLE) 2 else 1
                )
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

    val userId = AuthPrefsUtil.getPrimaryClubId()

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
                data?.pushKey ?: ""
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
                                roomChatEventTrackerHelper?.trackSaveFileEvent(
                                    roomInfo,
                                    fileFormat ?: ""
                                )
                                if (value == 100)
                                    Toast.makeText(
                                        requireContext(),
                                        "File saved in Download's folder.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                            "image" -> {
                                roomChatEventTrackerHelper?.trackSaveImageEvent(roomInfo)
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
            roomChatEventTrackerHelper?.trackSendReactionEvent(roomInfo,TA_PROPERTY_REACTION_REACT_BUTTON,message?.pushKey)
        }
        onReactionLikeToggledClicked(message)
    }

    override fun onReplyToChatIntent(message: RoomChatMessage?) {
        message?.let {
            roomChatVieModel.setReplyToMessage(it)
            mBinding.replyToMessage.drawPreview(it,::closeReplyToMessagePreview)
            mBinding.replyToMessage.visibility = View.VISIBLE
            mBinding.replyInChat.setBackgroundColor(resources.getColor(R.color.turnipBlackBackground))

            roomChatEventTrackerHelper?.trackReplyToChatEvent(
                roomInfo,
                roomChatVieModel.getReplyToMessage()?.type
            )
            changePollsViewPosition()
        }
    }

    private fun closeReplyToMessagePreview() {
        hideReplyToMessagePreview()
        roomChatEventTrackerHelper?.trackDismissReplyToChatEvent(
            roomInfo,
            roomChatVieModel.getReplyToMessage()?.type
        )
    }

    private fun hideReplyToMessagePreview() {
        mBinding.replyToMessage.visibility = View.GONE
        roomChatVieModel.setReplyToMessage(null)
        mBinding.replyInChat.setBackgroundColor(resources.getColor(R.color.transparent))

        if(mBinding.scrollToBottomContainer.visibility != View.VISIBLE)
            resetPollsViewPosition()
        else
            changePollsViewPosition()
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
            roomChatEventTrackerHelper?.trackSendReactionEvent(roomInfo, TA_PROPERTY_REACTION_DOUBLE_TAP,message?.pushKey)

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
            mBinding.characterCount.visibility = View.GONE
        else
            mBinding.characterCount.visibility = View.VISIBLE

        if (mBinding.characterCount.text.isEmpty())
            mBinding.characterCount.text = "0/$CHAT_TEXT_MAX_COUNT"

        if (mBinding.paymentsText.text.isEmpty()) {
            mBinding.submitBtn.visibility = View.GONE
            showEnterChatView()
        } else {
            mBinding.submitBtn.visibility = View.VISIBLE
            showSendChatView()
        }
        showChatInputError(false, null)
        mBinding.timerCount.visibility = View.GONE

        //enable submit_btn to handle edge case.
        mBinding.submitBtn.isEnabled = true
        mBinding.submitBtn.isClickable = true
        roomChatVieModel.setIsSlowModeTimeOver(true)


    }

    private fun showChatInputError(show: Boolean, errorMessage: String?) {
//        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "").not())
        if (show) {
            mBinding.tvChatError.text = errorMessage
            mBinding.chatInputErrorContainer.visibility = View.VISIBLE
            mBinding.chatTextContainer.background =
                resources.getDrawable(R.drawable.send_message_background_rounded_border_yellow)
        } else {
            mBinding.chatInputErrorContainer.visibility = View.GONE
            mBinding.chatTextContainer.background =
                resources.getDrawable(R.drawable.send_message_background_rounded_border_grey_black)
        }
    }


    private fun resetSendChatView() {
        mBinding.chatInputErrorContainer.visibility = View.GONE
        mBinding.characterCount.text = "0/$CHAT_TEXT_MAX_COUNT"
        mBinding.paymentsText.text.clear()
        showEnterChatView()
        hideReplyToMessagePreview()
    }

    private fun showSendChatView() {
        mBinding.submitBtn.visibility = View.VISIBLE
        mBinding.submitBtn?.setImageResource(R.drawable.ic_send_chat_enable)

        mBinding.uploadFile.visibility = View.GONE
        mBinding.uploadImage.visibility = View.GONE
        if (AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: emptyList())) {
            mBinding.pinPlace.visibility = View.GONE
            mBinding.createPoll.visibility = View.GONE
        }
    }

    private fun showEnterChatView() {
        mBinding.submitBtn.setImageResource(R.drawable.ic_send_chat_disable)
        mBinding.submitBtn.visibility = View.GONE

        mBinding.uploadFile.visibility = View.VISIBLE
        mBinding.uploadImage.visibility = View.VISIBLE
        if (AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: emptyList())) {
            mBinding.pinPlace.visibility = View.VISIBLE
            mBinding.createPoll.visibility = View.VISIBLE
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
                        mBinding.characterCount.visibility = View.GONE
                    } else {
                        if (mBinding.timerCount.isVisible.not())
                            mBinding.characterCount.visibility = View.VISIBLE
                    }


                }

                ChatInputState.KEYBOARD_CLOSED -> {
                    if (AudioRoomCommonUtils.hasBypassMaxCharPermission(roomInfo?.permissions)) {
                        mBinding.characterCount.visibility = View.GONE
                    } else {
                        if (mBinding.paymentsText.text.isNullOrEmpty() || (mBinding.timerCount.isVisible)) {
                            mBinding.characterCount.visibility = View.GONE
                        } else {
                            mBinding.characterCount.visibility = View.VISIBLE
                        }
                    }
                    // only hide submit button if no text is present on screen
                    if (mBinding.paymentsText.text.isEmpty())
                        mBinding.submitBtn.visibility = View.GONE
                }

                ChatInputState.TYPING_INITIALIZED -> {
                    if (roomChatVieModel.isSlowModeTimeOver()) {
                        mBinding.characterCount.visibility = View.VISIBLE
                        mBinding.timerCount.visibility = View.GONE
                        showEnterChatView()
                        showChatInputError(false, null)
                    }
                }

                ChatInputState.TYPING_IN_PROGRESS -> {
                    if (roomChatVieModel.isSlowModeTimeOver()) {

                        mBinding.characterCount.visibility = View.VISIBLE
                        mBinding.timerCount.visibility = View.GONE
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
                        mBinding.characterCount.visibility = View.GONE
                        mBinding.timerCount.visibility = View.VISIBLE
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
                                    mBinding.timerCount.text = "$Mmin:0$Ssec"
                                } else mBinding.timerCount.text = ("$Mmin:$Ssec")
                            }

                            override fun onFinish() {
                                mBinding.timerCount.visibility = View.GONE
                                mBinding.characterCount.visibility = View.VISIBLE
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
                    mBinding.submitBtn.isEnabled = false
                    mBinding.submitBtn.isClickable = false
                    mBinding.characterCount.visibility = View.INVISIBLE
                    mBinding.timerCount.visibility = View.VISIBLE
                    countDownTimer?.cancel()
                    roomChatVieModel.setIsSlowModeTimeOver(false)
                    countDownTimer = object :
                        CountDownTimer(roomChatVieModel.timeLeftForSlowMode(), 1000) {
                        override fun onTick(duration: Long) {
                            val Mmin = duration / 1000 / 60
                            val Ssec = duration / 1000 % 60
                            if (Ssec < 10) {
                                mBinding.timerCount.text = "$Mmin:0$Ssec"
                            } else mBinding.timerCount.text = ("$Mmin:$Ssec")
                        }

                        override fun onFinish() {
                            setChatInputViewState(ChatInputState.WAITING_SLOW_MODE_END, null)
                        }
                    }.start()
                }

                ChatInputState.WAITING_SLOW_MODE_END -> {
                    mBinding.submitBtn.isEnabled = true
                    mBinding.submitBtn.isClickable = true
                    roomChatVieModel.setIsSlowModeTimeOver(true)
                    mBinding.timerCount.visibility = View.GONE
                    mBinding.characterCount.visibility = View.VISIBLE
                    if (mBinding.paymentsText.text.isEmpty()) {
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
        mBinding.replyInChatDisabled.visibility = View.GONE
        mBinding.replyInChat.visibility = View.VISIBLE
        mBinding.chatInputErrorContainer.visibility = View.VISIBLE

    }

    private fun enablePriviligeChatMode() {
        if (AudioRoomCommonUtils.hasPrivilegeChatPermission(roomInfo?.permissions).not()) {
            mBinding.replyInChatDisabled.visibility = View.VISIBLE
            // show back again chat input error view,
            // it was hidden so that reply in chat disabled view does not take too much height
            mBinding.chatInputErrorContainer.visibility = View.GONE
            mBinding.replyInChat.visibility = View.GONE
        }

    }

    private fun showNewChatCount() {
        newMessageCounter++
        if (newMessageCounter > 9) {
            mBinding.tvNewMessageCount.text = "9+"
        } else {
            mBinding.tvNewMessageCount.text = "$newMessageCounter"
        }
        mBinding.tvNewMessageCount.visibility = View.VISIBLE
        mBinding.scrollToBottomContainer.visibility = View.VISIBLE
    }

    fun resetAndHideNewChatCount() {
        newMessageCounter = 0
        mBinding.tvNewMessageCount.visibility = View.GONE
    }

    interface RoomChatListener {
        fun onChatAdded(message: RoomChatMessage)
        fun onChatDeleted(message: RoomChatMessage)
        fun onChatUpdated(message: RoomChatMessage)
        fun onOlderMessagesFetched(list: List<RoomChatMessage>)
    }

    override fun sendImageMessage(selectedMediaUri: String?, roomChatMessage: RoomChatMessage?) {
        if(mBinding.replyToMessage.visibility == View.VISIBLE) {
            roomChatMessage?.replyToMessageId = roomChatVieModel.getReplyToMessage()?.pushKey
            Handler(Looper.getMainLooper()).postDelayed({
                scrollToLastMessage()
            }, 500)
        }
        roomChatEventTrackerHelper?.trackSendImageEvent(roomInfo, !roomChatMessage?.replyToMessageId.isNullOrEmpty())
        roomChatVieModel.sendImageMessage(
            args!!.roomID, roomInfo?.club?._id ?: "",
            RoomChatMessage(
                message = roomChatMessage?.message ?: "",
                sender = userName,
                System.currentTimeMillis(),
                System.currentTimeMillis(),
                profilePic,
                deleted = false,
                senderId = userId,
                status = MessageStatus.SENDING.value,
                role = roomInfo?.role ?: "",
                replyToMessageId = roomChatMessage?.replyToMessageId
            ),
            roomChatMessage?.replyToMessageId?.let { roomChatVieModel.getReplyToMessage() },
            ImageChatMessageData(),
            selectedMedia?.uri
        )
        hideReplyToMessagePreview()
    }

    override fun sendVideoMessage(selectedMediaUri: String?, roomChatMessage: RoomChatMessage?) {
        val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
        if(mBinding.replyToMessage.visibility == View.VISIBLE) {
            roomChatMessage?.replyToMessageId = roomChatVieModel.getReplyToMessage()?.pushKey
            Handler(Looper.getMainLooper()).postDelayed({
                scrollToLastMessage()
            }, 500)
        }
        val mimeTypes = RoomChatUtil.getSupportedVideoMimeTypes()
        if (mimeTypes.contains(file?.mimeType)) {
            roomChatVieModel.sendVideoFileMessage(
                args!!.roomID, roomInfo?.club?._id ?: "",
                RoomChatMessage(
                    message = roomChatMessage?.message ?: "",
                    sender = userName,
                    System.currentTimeMillis(),
                    System.currentTimeMillis(),
                    profilePic,
                    deleted = false,
                    senderId = userId,
                    status = MessageStatus.SENDING.value,
                    role = roomInfo?.role ?: "",
                    replyToMessageId = roomChatMessage?.replyToMessageId
                ),
                roomChatMessage?.replyToMessageId?.let{ roomChatVieModel.getReplyToMessage() },
                VideoChatMessageData(
                    file?.name,
                    file?.length().toString(),
                    file?.mimeType ?: "unknown"
                ),
                file?.toUri(),
                file?.path
            )
            roomChatEventTrackerHelper?.trackSendFileEvent(
                roomInfo,
                file?.mimeType ?: "",
                !roomChatMessage?.replyToMessageId.isNullOrEmpty()
            )
            hideReplyToMessagePreview()
        }
    }
}