package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.stream_delay_list_item.view.*

import kotlinx.android.synthetic.main.stream_quality_item.view.*


class StreamDelayAdapter(
    private val streamDelayList: List<StreamDelayModel>,
    private val context: Context,
    private val selectedStreamDelay: StreamDelayModel?,
    private val positionToSelect: Int,
    private val delaySelected: (quality: StreamDelayModel) -> Unit
) : RecyclerView.Adapter<StreamDelayAdapter.DataObjectHolder>() {
    private var checkedPosition = positionToSelect




    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.stream_delay_list_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return streamDelayList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        holder.tvStreamDelayTitle.text = streamDelayList[position].delayTitle
        holder.tvStreamDelaySubTitle.text = streamDelayList[position].delaySubTitle
        Glide.with(context).load(streamDelayList[position].delaySubtitleIcon)
            .into(holder.ivStreamDelay)

        if(selectedStreamDelay == null){
            // by default select none
            checkedPosition = 0

        }

        selectedStreamDelay?.let {
            if (it.delayValueInSec == streamDelayList[position].delayValueInSec) {
                checkedPosition = position
            }
        }

        if (checkedPosition != -1) {
            holder.rbStreamDelay.isChecked = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            delaySelected(streamDelayList[position])

            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbStreamDelay.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamDelay.isActivated = true
                delaySelected(streamDelayList[position])
                if (checkedPosition != position) {
                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
            }
        }


    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rbStreamDelay = itemView.rbStreamDelay!!
        val tvStreamDelayTitle = itemView.tvStreamDelayTitle!!
        val ivStreamDelay = itemView.ivStreamDelaySubTitle!!
        val tvStreamDelaySubTitle = itemView.tvStreamDelaySubTitle!!
    }

}