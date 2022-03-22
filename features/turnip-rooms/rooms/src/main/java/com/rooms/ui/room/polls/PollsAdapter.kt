package com.rooms.ui.room.polls

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.ui.main.BaseViewHolder
import com.turnipstyle.UiUtil
import kotlinx.android.synthetic.main.item_poll_view.view.*

class PollsAdapter(val context : Context,var pollsList: MutableList<PollInfoData>, val pollListener : PollSelectionListener) : RecyclerView.Adapter<PollViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PollViewHolder {
        return PollViewHolder(context,LayoutInflater.from(context).inflate(R.layout.item_poll_view, parent,false), pollListener)
    }

    override fun onBindViewHolder(holder: PollViewHolder, position: Int) {
        holder.bind(pollsList[position])
    }

    override fun getItemCount(): Int {
        return pollsList.size
    }

    fun updateItems(mutableList: MutableList<PollInfoData>) {
        pollsList.clear()
        pollsList.addAll(mutableList)
        notifyDataSetChanged()
    }
}

class PollViewHolder(val context: Context, val itemView : View, val pollListener : PollSelectionListener) : BaseViewHolder(itemView) {

    override fun bind(data: Any?) {
        if (data is PollInfoData) {
            itemView.creator_name.text = data.createdBy?.name
            Glide.with(context).load(data.createdBy?.thumbnailUrl).into(itemView.creator_avi)
            itemView.question.text = data.title

            itemView.vote_count.text = context.getString(R.string.x_votes,data.responseCount.toString())
            itemView.time.text = UiUtil.changeUTCDateFormat(data.createdAt,"yyyy-MM-dd'T'HH:mm:ss","hh:mm a")

            itemView.optionsContainer.removeAllViews()


            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                setMargins(0,16,0,16)
            }

            data.options?.values?.forEach {
                val option = LinearLayout.inflate(context, R.layout.item_option_poll, null) as LinearLayout
                option.layoutParams = params
                option.findViewById<TextView>(R.id.option_text).text = it.text
                option.setOnClickListener { view ->
                    onPollOptionSelected(data._id,it._id)
                }
                itemView.optionsContainer.addView(option)
            }
        }
    }

    private fun onPollOptionSelected(pollId: String, optionId: String) {
        pollListener.onOptionSelection(pollId, optionId)
    }

}

interface PollSelectionListener {
    fun onOptionSelection(pollId: String, optionId: String)
}