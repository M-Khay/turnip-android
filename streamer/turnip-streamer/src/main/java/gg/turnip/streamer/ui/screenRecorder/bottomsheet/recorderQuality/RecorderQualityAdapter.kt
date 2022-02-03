package gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderQuality

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityAdapter
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import kotlinx.android.synthetic.main.stream_quality_item.view.*

class RecorderQualityAdapter(private val streamQualityList: List<StreamQualityModel>,
                             private val context: Context,
                             private val selectedQualityModel: StreamQualityModel?,
                             private val positionToSelect: Int,
                             private val qualitySelected: (quality: StreamQualityModel) -> Unit):
     RecyclerView.Adapter<RecorderQualityAdapter.DataObjectHolder>() {
    private var checkedPosition = positionToSelect


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecorderQualityAdapter.DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.record_quality_item, parent, false)
        )
    }
    override fun getItemCount(): Int {
        return streamQualityList.size
    }


    override fun onBindViewHolder(holder: RecorderQualityAdapter.DataObjectHolder, position: Int) {
        // Log.e("--", checkedPosition.toString() + positionToSelect.toString())
        holder.rbStreamQuality.text = streamQualityList[position].quality

        selectedQualityModel?.let {
            if (it.value == streamQualityList[position].value) {
                streamQualityList[position].select = true
                checkedPosition = position
            }
        }

        if (checkedPosition != -1) {
            holder.rbStreamQuality.isChecked = checkedPosition == position
            streamQualityList[position].select = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            holder.rbStreamQuality.isChecked = true
            holder.rbStreamQuality.isActivated = true
            qualitySelected(streamQualityList[position])

            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbStreamQuality.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamQuality.isActivated = true
                qualitySelected(streamQualityList[position])

                if (checkedPosition != position) {
                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
            }
        }


    }



    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rbStreamQuality = itemView.rbStreamQuality!!
    }

}