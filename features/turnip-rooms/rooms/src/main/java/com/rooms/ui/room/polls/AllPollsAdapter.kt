package com.rooms.ui.room.polls

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ItemAllPollViewBinding
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.PollState
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.UiUtil
import com.turnipstyle.adapter.BaseViewHolder

class AllPollsAdapter(val context : Context, var pollsList: MutableList<PollInfoData>,
                   val isAdmin : Boolean, private val pollListener : PollSelectionListener) : RecyclerView.Adapter<AllPollViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AllPollViewHolder {
        return AllPollViewHolder(context,DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.item_all_poll_view, parent,false), isAdmin, pollListener)
    }

    override fun onBindViewHolder(holder: AllPollViewHolder, position: Int) {
        holder.bind(pollsList[position])
    }

    override fun getItemCount(): Int {
        return pollsList.size
    }

    fun updateItems(mutableList: MutableList<PollInfoData>) {
        Log.d(RoomDetailsContainerViewModel.TAG, "updateItems: $mutableList")
        pollsList = mutableList
        notifyDataSetChanged()
    }
}

class AllPollViewHolder(
    val context: Context, val binding: ItemAllPollViewBinding, val isAdmin: Boolean,
    val pollListener: PollSelectionListener) : BaseViewHolder(binding.root) {

    override fun bind(data: Any?) {
        if (data is PollInfoData) {
            binding.creatorName.text = data.createdBy?.name
            Glide.with(context).load(data.createdBy?.thumbnailUrl).circleCrop()
                .into(binding.creatorAvi)
            binding.question.text = data.title

            binding.voteCount.text =
                context.getString(R.string.x_votes, data.responseCount.toString())
            binding.time.text =
                UiUtil.changeUTCDateFormat(data.createdAt, "yyyy-MM-dd'T'HH:mm:ss", UiUtil.getShortDateFormatToShow(data.createdAt))

            if (isAdmin) {
                binding.pollActions.visibility = View.VISIBLE
                val actionsView = binding.actionsContainer
                binding.pollActions.setOnClickListener {
                    actionsView.visibility = View.VISIBLE
                }

                actionsView.setOnClickListener {
                    actionsView.visibility = View.GONE
                }
                binding.seeResponses.setOnClickListener {
                    pollListener.seeResponses(data._id)
                    actionsView.visibility = View.GONE
                }
                if (data.state != PollState.ENDED.state) {
                    binding.endPoll.visibility = View.VISIBLE
                    binding.endPoll.setOnClickListener {
                        pollListener.endPoll(data._id)
                        actionsView.visibility = View.GONE
                    }
                } else {
                    binding.endPoll.visibility = View.GONE
                }


                binding.deletePoll.setOnClickListener {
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
        binding.optionsContainer.removeAllViews()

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
            binding.optionsContainer.addView(option)
            binding.voteEndedEt.visibility = View.GONE
            binding.voteSeparator.visibility = View.GONE
        }
    }

    private fun showViewForAlreadyVoted(data: PollInfoData) {

        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            setMargins(0,8,0,8)
        }

        val maxFillViewWidth : Int= (UiUtil.getScreenWidth() - 2* AudioRoomCommonUtils.dpToPixel(36,context))

        binding.optionsContainer.removeAllViews()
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
            binding.optionsContainer.addView(option)

            binding.voteEndedEt.visibility = if (data.state == PollState.ENDED.state) View.VISIBLE else View.GONE
            binding.voteSeparator.visibility = if (data.state == PollState.ENDED.state) View.VISIBLE else View.GONE
        }
    }

    private fun onPollOptionSelected(pollId: String, optionId: String) {
        pollListener.onOptionSelection(pollId, optionId)
    }

}
