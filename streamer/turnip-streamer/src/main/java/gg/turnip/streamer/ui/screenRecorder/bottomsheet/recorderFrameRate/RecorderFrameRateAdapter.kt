package gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderFrameRate

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import kotlinx.android.synthetic.main.stream_quality_item.view.*

class RecorderFrameRateAdapter(private val frameRateQualityList: List<FrameRateModel>,
                               private val context: Context,
                               private val selectedFrameRateModel: FrameRateModel?,
                               private val positionToSelect: Int,
                               private val frameRateSelected: (quality: FrameRateModel) -> Unit):
     RecyclerView.Adapter<RecorderFrameRateAdapter.DataObjectHolder>() {
    private var checkedPosition = positionToSelect


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecorderFrameRateAdapter.DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.record_quality_item, parent, false)
        )
    }
    override fun getItemCount(): Int {
        return frameRateQualityList.size
    }


    override fun onBindViewHolder(holder: RecorderFrameRateAdapter.DataObjectHolder, position: Int) {
        // Log.e("--", checkedPosition.toString() + positionToSelect.toString())
        holder.rbStreamQuality.text = frameRateQualityList[position].frameRateText

        selectedFrameRateModel?.let {
            if (it.frameRateValue == frameRateQualityList[position].frameRateValue) {
                frameRateQualityList[position].select = true
                checkedPosition = position
            }
        }

        if (checkedPosition != -1) {
            holder.rbStreamQuality.isChecked = checkedPosition == position
            frameRateQualityList[position].select = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            holder.rbStreamQuality.isChecked = true
            holder.rbStreamQuality.isActivated = true
            frameRateSelected(frameRateQualityList[position])

            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbStreamQuality.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamQuality.isActivated = true
                frameRateSelected(frameRateQualityList[position])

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