package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.Constants

import kotlinx.android.synthetic.main.stream_quality_item.view.*


class StreamQualityAdapter(
    private val streamQualityList: List<StreamQualityModel>,
    private val context: Context,
    private val selectedQualityModel: StreamQualityModel?,
    private val positionToSelect: Int,
    private val qualitySelected: (quality: StreamQualityModel) -> Unit
) : RecyclerView.Adapter<StreamQualityAdapter.DataObjectHolder>() {
    private var checkedPosition = positionToSelect
    private var mListener: StreamQualityListener? = null

    interface StreamQualityListener {
        fun onClick(streamQualityModel: StreamQualityModel)
    }

    fun setListener(listener: StreamQualityListener) {
        mListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.stream_quality_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return streamQualityList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        // Log.e("--", checkedPosition.toString() + positionToSelect.toString())
        holder.rbStreamQuality.text = streamQualityList[position].quality
        holder.tvStreamQualityDetails.text = streamQualityList[position].network_req
        holder.itemView.isClickable = streamQualityList[position].enabled
        holder.rbStreamQuality.isEnabled = streamQualityList[position].enabled
        holder.tvRecommendedText.visibility =
            if (streamQualityList[position].recommended) View.VISIBLE else View.GONE

        if (streamQualityList[position].recommended && selectedQualityModel == null) {
            /**
             * Recommended auto select first time
             * */
            AnalyticsApiImpl.track(
                context,
                Constants.TRACK_SELECT_STREAM_QUALITY,
                Property(Constants.RECOMMENDED_QUALITY, streamQualityList[position].quality)
            )
            streamQualityList[position].select = true
            checkedPosition = position
        }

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
        if (holder.rbStreamQuality.isChecked) AnalyticsApiImpl.track(
            context,
            Constants.TRACK_SELECT_STREAM_QUALITY,
            Property(Constants.EXISTING_QUALITY, streamQualityList[position].quality)
        )
        holder.itemView.setOnClickListener {
            holder.rbStreamQuality.isChecked = true
            holder.rbStreamQuality.isActivated = true
            qualitySelected(streamQualityList[position])
            mListener?.onClick(streamQualityList[position])
            AnalyticsApiImpl.track(
                context,
                Constants.TRACK_SELECT_STREAM_QUALITY,
                Property(Constants.NEW_QUALITY, streamQualityList[position].quality)
            )
            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbStreamQuality.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamQuality.isActivated = true
                qualitySelected(streamQualityList[position])
                mListener?.onClick(streamQualityList[position])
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