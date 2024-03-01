package com.rooms.ui.room.polls

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.PollState
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.UiUtil
import com.turnipstyle.adapter.BaseViewHolder

class PollsAdapter(val context : Context, var pollsList: MutableList<PollInfoData>,
                   val isAdmin : Boolean, private val pollListener : PollSelectionListener) : RecyclerView.Adapter<PollViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PollViewHolder {
        return PollViewHolder(context,LayoutInflater.from(context).inflate(if (pollsList.size == 1) R.layout.item_poll_view_match_parent else R.layout.item_poll_view, parent,false), isAdmin, pollListener)
    }

    override fun onBindViewHolder(holder: PollViewHolder, position: Int) {
        holder.bind(pollsList[position])
    }

    override fun getItemCount(): Int {
        return pollsList.size
    }

    fun updateItems(mutableList: MutableList<PollInfoData>) {
            Log.d(RoomDetailsContainerViewModel.TAG, "updateItems: ${mutableList.size}")
            pollsList = mutableList
            notifyDataSetChanged()
    }
}

class PollViewHolder(val context: Context, val itemView : View, val isAdmin: Boolean,val pollListener : PollSelectionListener) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is PollInfoData) {
            itemView.findViewById<TextView>(R.id.creator_name).text = data.createdBy?.name
            Glide.with(context).load(data.createdBy?.thumbnailUrl).circleCrop()
                .into(itemView.findViewById(R.id.creator_avi))
            itemView.findViewById<TextView>(R.id.question).text = data.title

            itemView.findViewById<TextView>(R.id.vote_count).text =
                context.getString(R.string.x_votes, data.responseCount.toString())
            itemView.findViewById<TextView>(R.id.time).text =
                UiUtil.changeUTCDateFormat(data.createdAt, "yyyy-MM-dd'T'HH:mm:ss",
                    UiUtil.getShortDateFormatToShow(data.createdAt)
                )

            if (isAdmin) {
                val pollAction = itemView.findViewById<AppCompatImageView>(R.id.poll_actions)
                pollAction.visibility = View.VISIBLE
                val actionsView = itemView.findViewById<FrameLayout>(R.id.actions_container)
                pollAction.setOnClickListener {
                    actionsView.visibility = View.VISIBLE
                }

                actionsView.setOnClickListener {
                    actionsView.visibility = View.GONE
                }
                itemView.findViewById<View>(R.id.see_responses).setOnClickListener {
                    pollListener.seeResponses(data._id)
                    actionsView.visibility = View.GONE
                }
                val end_poll = itemView.findViewById<TextView>(R.id.end_poll)
                if (data.state != PollState.ENDED.state) {
                    end_poll.visibility = View.VISIBLE
                    end_poll.setOnClickListener {
                        pollListener.endPoll(data._id)
                        actionsView.visibility = View.GONE
                    }
                } else {
                    end_poll.visibility = View.GONE
                }


                itemView.findViewById<View>(R.id.delete_poll).setOnClickListener {
                    pollListener.deletePoll(data._id)
                    actionsView.visibility = View.GONE
                }
            }

            if (data.userResponse.option == "" && data.state != PollState.ENDED.state) {
                showViewForToBeVoted(data)
            } else {
                showViewForAlreadyVoted(data)
            }
        }
    }

    private fun showViewForToBeVoted(data: PollInfoData) {
        val optionsContainer = itemView.findViewById<LinearLayout>(R.id.optionsContainer)
            optionsContainer.removeAllViews()

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 8, 0, 8)
        }

        val optionsListSorted = data.options?.toSortedMap(compareBy { it })

        optionsListSorted?.forEach {
            val option = LinearLayout.inflate(
                context,
                R.layout.item_option_poll,
                null
            ) as LinearLayout
            option.layoutParams = params
            option.findViewById<TextView>(R.id.option_text).text = it.value.text
            option.setOnClickListener { view ->
                onPollOptionSelected(data._id, it.value._id)
            }
            optionsContainer.addView(option)
            itemView.findViewById<View>(R.id.vote_ended_et).visibility = View.GONE
            itemView.findViewById<View>(R.id.vote_separator).visibility = View.GONE
        }
    }

    private fun showViewForAlreadyVoted(data: PollInfoData) {

        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0,8,0,8)
        }
        val screenWidth = if (itemView.layoutParams.width >0 ) itemView.layoutParams.width else (UiUtil.getScreenWidth()- 2*AudioRoomCommonUtils.dpToPixel(16,context))

        val maxFillViewWidth : Int= screenWidth - 2*AudioRoomCommonUtils.dpToPixel(16,context)

        val optionsContainer = itemView.findViewById<LinearLayout>(R.id.optionsContainer)
        optionsContainer.removeAllViews()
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

            if (data.userResponse.option == it.value._id) {
                bgView.background = ResourcesCompat.getDrawable(context.resources,R.drawable.background_round_corner_accent_4dp,null)
            }
            optionsContainer.addView(option)

            itemView.findViewById<View>(R.id.vote_ended_et).visibility = if (data.state == PollState.ENDED.state) View.VISIBLE else View.GONE
            itemView.findViewById<View>(R.id.vote_separator).visibility = if (data.state == PollState.ENDED.state) View.VISIBLE else View.GONE
        }
    }

    private fun onPollOptionSelected(pollId: String, optionId: String) {
        pollListener.onOptionSelection(pollId, optionId)
    }

}

interface PollSelectionListener {
    fun onOptionSelection(pollId: String, optionId: String)
    fun deletePoll(pollId: String)
    fun endPoll(pollId: String)
    fun seeResponses(pollId: String)
}