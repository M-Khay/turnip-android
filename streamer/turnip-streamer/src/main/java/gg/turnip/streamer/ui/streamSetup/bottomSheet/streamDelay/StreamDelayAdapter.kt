package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R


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
        val rbStreamDelay = itemView.findViewById<RadioButton>(R.id.rbStreamDelay)!!
        val tvStreamDelayTitle = itemView.findViewById<TextView>(R.id.tvStreamDelayTitle)
        val ivStreamDelay = itemView.findViewById<ImageView>(R.id.ivStreamDelaySubTitle)
        val tvStreamDelaySubTitle = itemView.findViewById<TextView>(R.id.tvStreamDelaySubTitle)
    }

}