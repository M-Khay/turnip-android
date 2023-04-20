package com.rooms.ui.room.chat.media

import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputFilter
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.activity.OnBackPressedCallback
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.ui.room.chat.ChatDetailsFragmentViewModel
import com.rooms.ui.room.chat.RoomChatFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.KEY_AUDIO_ROOM_CAPTION_TEXT_MAX_COUNT
import com.rooms.util.KEY_CHAT_ROOM_CAPTION_TEXT_MAX_COUNT
import com.rooms.util.RoomRemoteConfigHelper
import gg.turnip.chat.ui.data.RoomChatMessage
import kotlinx.android.synthetic.main.fragment_video_message_preview.*
import kotlinx.android.synthetic.main.fragment_video_message_preview.view.*


class VideoMessagePreviewFragment : DialogFragment() {
    private var CHAT_TEXT_MAX_COUNT: Int = 500

    var mView: View? = null
    var selectedMediaUri: String? = null
    var roomType: String? = null
    var roomChatMessage: RoomChatMessage? = null
    var mediaMessagePreviewCallback: VideoMessagePreviewCallback? = null
    var permissions: List<String>? = null
    private val roomChatVieModel: ChatDetailsFragmentViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })

    private var videoPlayer: SimpleExoPlayer? = null


    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.BLACK));

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(DialogFragment.STYLE_NO_FRAME, R.style.DialogTheme);
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        mView = inflater.inflate(R.layout.fragment_video_message_preview, container, false)
        return mView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListener()
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)

    }

    fun onBackPressed() {

    }


    private fun wireListener() {

        activity?.window?.decorView?.viewTreeObserver?.addOnGlobalLayoutListener {
            val r = Rect()
            // only perform any action when fragment is visible.
            if (isVisible) {
                activity?.let {
                    it.window.decorView.getWindowVisibleDisplayFrame(r)
                    val height = it.window.decorView.height
                    if (height - r.bottom > height * 0.1399) {
                        showOverLay()
                    } else {
                        hideOverlay()
                    }
                }
            }
        }
        mView?.back_icon?.setOnClickListener {
            dismiss()
        }
        mView?.submit_btn?.setOnClickListener {
//            if (!TextUtils.isEmpty(payments_text.text)) {
            if (roomContainerViewModel.postingLinksAllowed.value == false) {
                if (AudioRoomCommonUtils.hasBypassChatModerationPermission(permissions)
                        .not()
                    && containsLink(payments_text.text.toString())
                ) {
                    setChatInputViewState(
                        RoomChatFragment.ChatInputState.ERROR_CONTAINS_LINK,
                        RoomChatFragment.InputStateMetaData(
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

            // enter caption into roomChatMessage object.
            roomChatMessage?.message = payments_text.text.toString()
//            when (previewMessageType) {
//                PreviewMessageType.VIDEO -> {
                    mediaMessagePreviewCallback?.sendVideoMessage(
                        selectedMediaUri,
                        roomChatMessage
                    )
                    dismiss()
//                }
//                PreviewMessageType.IMAGE -> {
//                    mediaMessagePreviewCallback?.sendImageMessage(
//                        selectedMediaUri,
//                        roomChatMessage
//                    )
//                    dismiss()
//                }
//                else -> {
//                }
//            }
//            }
        }
        payments_text.addTextChangedListener {
            when (it?.length) {
                0, null -> {
                    character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
                    setChatInputViewState(RoomChatFragment.ChatInputState.TYPING_INITIALIZED, null)
                }
                CHAT_TEXT_MAX_COUNT -> { // ERROR_CHAR_LIMIT
                    character_count.text =
                        "${it?.length}/${CHAT_TEXT_MAX_COUNT}"
                    setChatInputViewState(
                        RoomChatFragment.ChatInputState.ERROR_CHAR_LIMIT,
                        RoomChatFragment.InputStateMetaData(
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
                        RoomChatFragment.ChatInputState.TYPING_IN_PROGRESS,
                        RoomChatFragment.InputStateMetaData(
                            it.length,
                            null,
                            resources.getString(R.string.chat_max_time_limit)
                        )
                    )
                }
            }
        }
    }

    private fun hideOverlay() {

        video_play_view_overlay.visibility  = View.GONE
    }

    private fun showOverLay() {
        video_play_view_overlay.visibility  = View.VISIBLE
    }

    private fun setupView() {
//        when (previewMessageType) {
//            PreviewMessageType.VIDEO -> {
                videoPlayer = SimpleExoPlayer.Builder(requireContext()).build()
                video_player_view?.player = videoPlayer
                buildMediaSource()?.let {
                    videoPlayer?.prepare(it)
                }
//                ivSentImage.visibility = View.GONE
//            }
//            PreviewMessageType.IMAGE -> {
//                video_player_view?.visibility = View.GONE
//                mView?.context?.let { Glide.with(it).load(selectedMediaUri).into(ivSentImage) }
//            }
//            else -> {
//
//            }
//        }

        when (roomType) {
            RoomType.CHAT.value -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_CHAT_ROOM_CAPTION_TEXT_MAX_COUNT)?.toInt()
                        ?: 500
            }
            RoomType.AUDIO.value -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_AUDIO_ROOM_CAPTION_TEXT_MAX_COUNT)
                        ?.toInt()
                        ?: 500
            }
            else -> {
                CHAT_TEXT_MAX_COUNT =
                    RoomRemoteConfigHelper.getDouble(KEY_CHAT_ROOM_CAPTION_TEXT_MAX_COUNT)
                        ?.toInt()
                        ?: 500
            }
        }
        if (AudioRoomCommonUtils.hasBypassMaxCharPermission(permissions).not())
            payments_text.maxLength(CHAT_TEXT_MAX_COUNT)
        setChatInputViewState(RoomChatFragment.ChatInputState.INITIALIZED, null)


    }

    private fun EditText.maxLength(max: Int) {
        this.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(max))
    }

    private fun buildMediaSource(): MediaSource? {

        var fileUri = selectedMediaUri
        if (fileUri == null) {
            fileUri = roomChatMessage?.objectProperties?.localUri
        }

        val dataSourceFactory = DefaultDataSourceFactory(requireContext(), "turnip")
        video_player_view.setControllerVisibilityListener {
//            if(it==0){
//                showSystemUi()
//            }else{
//            hideSystemUi()
//            }
        }
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(Uri.parse(fileUri))

    }

    override fun onResume() {
        super.onResume()
        setupView()
        videoPlayer?.playWhenReady = false
    }


    override fun onStop() {
        super.onStop()
        videoPlayer?.playWhenReady = false
        releasePlayer()
    }

    private fun releasePlayer() {
        videoPlayer?.release()
    }

    private fun setChatInputViewState(
        chatInputViewState: RoomChatFragment.ChatInputState,
        inputStateMetaData: RoomChatFragment.InputStateMetaData?
    ) {
        val currentChatInputState = roomChatVieModel.getChatInputViewState()
        if (currentChatInputState != chatInputViewState) {
            roomChatVieModel.setChatInputViewState(chatInputViewState)
            when (chatInputViewState) {
                RoomChatFragment.ChatInputState.INITIALIZED -> {
                    initializeChatInputView()
                }
                RoomChatFragment.ChatInputState.KEYBOARD_OPEN -> {
                    if (AudioRoomCommonUtils.hasBypassMaxCharPermission(permissions)) {
                        character_count.visibility = View.GONE
                    } else {
//                        if (timer_count.isVisible.not())
                        character_count.visibility = View.VISIBLE
                    }

                    submit_btn.visibility = View.VISIBLE

                }

                RoomChatFragment.ChatInputState.KEYBOARD_CLOSED -> {
                    if (AudioRoomCommonUtils.hasBypassMaxCharPermission(permissions)) {
                        character_count.visibility = View.GONE
                    } else {
//                        if (payments_text.text.isNullOrEmpty()) {
//                            character_count.visibility = View.GONE
//                        } else {
//                            character_count.visibility = View.VISIBLE
//                        }
                    }
//                    // only hide submit button if no text is present on screen
//                    if (payments_text.text.isEmpty())
//                        submit_btn.visibility = View.GONE
                }

                RoomChatFragment.ChatInputState.TYPING_INITIALIZED -> {
//                    if (roomChatVieModel.isSlowModeTimeOver()) {
//                        character_count.text = "0/$CHAT_TEXT_MAX_COUNT"
                    character_count.visibility = View.VISIBLE
//                        timer_count.visibility = View.GONE
                    showSendChatView()
                    showChatInputError(false, null)
//                    }
                }

                RoomChatFragment.ChatInputState.TYPING_IN_PROGRESS -> {
//                    if (roomChatVieModel.isSlowModeTimeOver()) {
//                        character_count.text =
//                            "${inputStateMetaData?.textLength}/${CHAT_TEXT_MAX_COUNT}"
                    character_count.visibility = View.VISIBLE
//                        timer_count.visibility = View.GONE
                    showSendChatView()  // TYPING_IN_PROGRESS
                    showChatInputError(false, null)
//                    }
                }
                RoomChatFragment.ChatInputState.ERROR_CHAR_LIMIT -> {
                    if (roomChatVieModel.isSlowModeTimeOver() && AudioRoomCommonUtils.hasBypassMaxCharPermission(
                            permissions
                        ).not()
                    ) {
//                        character_count.text =
//                            "${inputStateMetaData?.textLength}/$CHAT_TEXT_MAX_COUNT"
                        showSendChatView()
                        showChatInputError(true, inputStateMetaData?.errorMessage ?: "")
                    }
                }

                RoomChatFragment.ChatInputState.ERROR_CONTAINS_LINK -> {
                    showEnterChatView()
                    showChatInputError(true, inputStateMetaData?.errorMessage ?: "")
                }
            }
        }
    }

    private fun initializeChatInputView() {
        if (AudioRoomCommonUtils.hasBypassMaxCharPermission(permissions))
            character_count.visibility = View.GONE
        else
            character_count.visibility = View.VISIBLE

        if (character_count.text.isEmpty())
            character_count.text = "0/$CHAT_TEXT_MAX_COUNT"

//        if (payments_text.text.isEmpty()) {
//            submit_btn.visibility = View.GONE
//            showEnterChatView()
//        } else {
        submit_btn.visibility = View.VISIBLE
        showSendChatView()
//        }
        showChatInputError(false, null)
//        timer_count.visibility = View.GONE

        //enable submit_btn to handle edge case.
        submit_btn.isEnabled = true
        submit_btn.isClickable = true
//        roomChatVieModel.setIsSlowModeTimeOver(true)
    }

    private fun showSendChatView() {
        submit_btn?.setImageResource(R.drawable.ic_send_button_with_accent_background)
//        if (AudioRoomCommonUtils.hasEditRoomPermissions(permissions ?: emptyList())) {
//            pin_place.visibility = View.GONE
//            create_poll.visibility = View.GONE
//        }
    }


    private fun showEnterChatView() {
        submit_btn?.setImageResource(R.drawable.ic_send_chat_disable)
//        if (AudioRoomCommonUtils.hasEditRoomPermissions(permissions ?: emptyList())) {
//            pin_place.visibility = View.VISIBLE
//            create_poll.visibility = View.VISIBLE
//        }
    }

    private fun showChatInputError(show: Boolean, errorMessage: String?) {
//        if (RoomCommonUtils.isAdminOrOwner(roomInfo?.role ?: "").not())
        if (show) {
            tv_chat_error.text = errorMessage
            chat_Input_error_container.visibility = View.VISIBLE
            chat_text_container.background =
                resources.getDrawable(R.drawable.send_message_background_grey_darkest_rounded_border_yellow)
        } else {
            chat_Input_error_container.visibility = View.GONE
            chat_text_container.background =
                resources.getDrawable(R.drawable.send_message_background_rounded_border_grey_black)
        }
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

    companion object {

        @JvmStatic
        fun newInstance(
            mediaUri: String,
            chatMessage: RoomChatMessage,
            mediaMessagePreviewCallback: VideoMessagePreviewCallback?,
            permissions: List<String>?,
            roomType: String?
        ) =
            VideoMessagePreviewFragment().apply {
                selectedMediaUri = mediaUri
                roomChatMessage = chatMessage
                this.mediaMessagePreviewCallback = mediaMessagePreviewCallback
                this.permissions = permissions
                this.roomType = roomType
            }
    }

    interface VideoMessagePreviewCallback {
        fun sendVideoMessage(selectedMediaUri: String?, roomChatMessage: RoomChatMessage?)
    }

}