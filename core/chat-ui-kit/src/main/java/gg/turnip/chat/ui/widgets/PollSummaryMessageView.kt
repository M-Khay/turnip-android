package gg.turnip.chat.ui.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.UserOption
import com.turnipstyle.UiUtil
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewPollSummaryMessageComponentBinding
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs

class PollSummaryMessageView  @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {

    private var binding: SbViewPollSummaryMessageComponentBinding? = null

    private var response : UserOption? = null
    private var pollInfoData : PollInfoData? = null

    override fun getBinding(): SbViewPollSummaryMessageComponentBinding {
        return binding!!
    }

    override fun getLayout(): View {
        return binding!!.root
    }


    private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
        val a =
            context.theme.obtainStyledAttributes(attrs, R.styleable.MessageView_File, defStyle, 0)
        try {
            binding = DataBindingUtil.inflate(
                LayoutInflater.from(getContext()),
                R.layout.sb_view_poll_summary_message_component,
                this,
                true
            )
        } finally {
            a.recycle()
        }
    }

    override fun drawMessage(message: RoomChatMessage, replyToMessage: RoomChatMessage?) {

        if (message.type == ChatMessageType.POLL_SUMMARY.value && message.deleted.not() && message.objectKey.isNullOrEmpty().not() && message.clubId !=null && message.roomId != null) {

            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getPollResponseForUser(message.objectKey ?: "",message.clubId!!,message.roomId!!,
                Prefs.getString(Constants.PRIMARY_CLUB)
            ) { data ->
                try {
                    data.result?.getValue(UserOption::class.java)?.let { info ->
                        response = info
                        pollInfoData?.let {
                            populateUI(it,message)
                        }
                    }
                } catch (e: java.lang.Exception) {
                    Log.e(TAG, "populateSelectedResponseForPollId: ", e)
                }
            }

            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getPollDetails(message.objectKey!!,message.clubId!!,message.roomId!! ) { pollData ->
                try {
                    pollData.result?.getValue(PollInfoData::class.java)?.let { info ->
                        pollInfoData =info
                        populateUI(info,message)
                    }
                } catch (e: java.lang.Exception) {
                    Log.e(
                        TAG,
                        "populateSelectedResponseForPollId: ",
                        e
                    )
                }
            }
        }
    }

    fun populateUI(data: PollInfoData, message: RoomChatMessage) {
        binding?.creatorName?.text = message.sender
        binding?.creatorAvi?.let {
            Glide.with(context).load(message.profilePic).circleCrop().into(it)
        }

        binding?.question?.text = data.title

        binding?.voteCount?.text =
            context.getString(R.string.x_votes, data.responseCount.toString())
        binding?.time?.text =
            UiUtil.changeUTCDateFormat(data.createdAt, "yyyy-MM-dd'T'HH:mm:ss", UiUtil.getShortDateFormatToShow(data.createdAt))
        binding!!.timeStamp.text = DateTimeUtil.getChatMessageTimeStamp(message.clientTimestamp)



        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0,8,0,8)
        }

        val maxFillViewWidth : Int= (UiUtil.getScreenWidth() * 0.65).toInt()

        binding?.optionsContainer?.removeAllViews()

        val optionsListSorted = data.options?.toSortedMap(compareBy { it })

        optionsListSorted?.forEach {
            val option = LinearLayout.inflate(
                context,
                R.layout.item_voted_poll_option,
                null
            ) as ConstraintLayout
            option.layoutParams = params


            val votePercent : Int = if(data.responseCount > 0) (it.value.count * 100)/data.responseCount else 0
            option.findViewById<TextView>(R.id.vote_percent).text = "${votePercent}%"
            option.findViewById<TextView>(R.id.option_text).text = it.value.text

            val bgView = option.findViewById<View>(R.id.fill_background)
            bgView.layoutParams.width  = (maxFillViewWidth * Math.max(votePercent,2))/100

            if (response?.option == it.value._id) {
                bgView.background = ResourcesCompat.getDrawable(context.resources,R.drawable.background_round_corner_accent_4dp,null)
            }
            binding?.optionsContainer?.addView(option)
        }

        binding!!.rvEmojiReactionList.visibility = if(message?.reactions != null ) View.VISIBLE else View.GONE

    }

    init {
        init(context, attrs, defStyle)
    }

    companion object {
        const val TAG = "PollSummaryMessageView"
    }
}