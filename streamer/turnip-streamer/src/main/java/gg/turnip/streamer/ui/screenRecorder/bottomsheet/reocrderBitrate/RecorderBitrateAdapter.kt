package gg.turnip.streamer.ui.screenRecorder.bottomsheet.reocrderBitrate

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import kotlinx.android.synthetic.main.stream_quality_item.view.*

class RecorderBitrateAdapter(private val bitrateList: List<BitrateModel>,
                             private val context: Context,
                             private val selectedBitrateModel: BitrateModel?,
                             private val positionToSelect: Int,
                             private val bitrateSelected: (quality: BitrateModel) -> Unit):
     RecyclerView.Adapter<RecorderBitrateAdapter.DataObjectHolder>() {
    private var checkedPosition = positionToSelect


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecorderBitrateAdapter.DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.record_quality_item, parent, false)
        )
    }
    override fun getItemCount(): Int {
        return bitrateList.size
    }


    override fun onBindViewHolder(holder: RecorderBitrateAdapter.DataObjectHolder, position: Int) {
        // Log.e("--", checkedPosition.toString() + positionToSelect.toString())
        holder.rbStreamQuality.text = bitrateList[position].bitrateText

        selectedBitrateModel?.let {
            if (it.bitrateValue == bitrateList[position].bitrateValue) {
                bitrateList[position].select = true
                checkedPosition = position
            }
        }

        if (checkedPosition != -1) {
            holder.rbStreamQuality.isChecked = checkedPosition == position
            bitrateList[position].select = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            holder.rbStreamQuality.isChecked = true
            holder.rbStreamQuality.isActivated = true
            bitrateSelected(bitrateList[position])

            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbStreamQuality.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamQuality.isActivated = true
                bitrateSelected(bitrateList[position])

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