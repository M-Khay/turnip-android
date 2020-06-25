package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.StreamQualityEvent
import kotlinx.android.synthetic.main.stream_quality_item.view.*
import org.greenrobot.eventbus.EventBus

class StreamQualityAdapter  (
    private val streamQualityList: List<StreamQualityModel>,
    private val context: Context,
    private val maxQuality: Int,
    private val qualitySelected: (quality: StreamQualityModel) -> Unit
) : RecyclerView.Adapter<StreamQualityAdapter.DataObjectHolder>() {
    private var checkedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.stream_quality_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return streamQualityList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        holder.rbStreamQuality.text = streamQualityList[position].quality
        holder.tvStreamQualityDetails.text = streamQualityList[position].network_req
        holder.itemView.isClickable = streamQualityList[position].value <= maxQuality
        holder.rbStreamQuality.isEnabled = streamQualityList[position].value <= maxQuality

        if (streamQualityList[position].recommended) {
            /**
             * Recommended auto select first time
             * */
          //  holder.tvRecommendedText.visibility = View.VISIBLE
            streamQualityList[position].recommended = false
            streamQualityList[position].select = true
            checkedPosition = position
        }

        if (checkedPosition == -1) {
            holder.rbStreamQuality.isChecked = false
            streamQualityList[position].select = false

        } else {
            holder.rbStreamQuality.isChecked = checkedPosition == position
            streamQualityList[position].select = checkedPosition == position
            // holder.rbStreamQuality.isChecked = checkedPosition == position
        }
        /*    holder.itemView.setOnClickListener {
                holder.rbStreamQuality.isActivated = true
                streamQualityList[position].select = true
                if (checkedPosition != position) {
                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
            }*/

        holder.rbStreamQuality.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamQuality.isActivated = true
                qualitySelected(streamQualityList[position])
                EventBus.getDefault().postSticky(StreamQualityEvent(streamQualityList[position]))
                if (checkedPosition != position) {
                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
            }
        }


    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rbStreamQuality = itemView.rbStreamQuality!!
        val tvStreamQualityDetails = itemView.tvStreamQualityDetails!!
        val tvRecommendedText = itemView.tvRecommendedText!!
    }


}