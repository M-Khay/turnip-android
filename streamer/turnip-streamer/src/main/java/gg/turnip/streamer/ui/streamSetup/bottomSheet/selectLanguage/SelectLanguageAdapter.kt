package gg.turnip.streamer.ui.streamSetup.bottomSheet.selectLanguage

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityAdapter
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.Languages
import kotlinx.android.synthetic.main.select_language_list_item.view.*
import kotlinx.android.synthetic.main.stream_quality_item.view.*

class SelectLanguageAdapter(
    private val languageList: List<Languages>,
    private val context: Context,
    private val positionToSelect: Int,
    private val languageSelected: (language: Languages) -> Unit
) : RecyclerView.Adapter<SelectLanguageAdapter.DataObjectHolder>() {
    private var checkedPosition = positionToSelect


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.select_language_list_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return languageList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        
        holder.itemView.isClickable = true
        holder.rbStreamQuality.isEnabled = true
        holder.tvRecommendedText.text = languageList[position].language
//
//        selectedQualityModel?.let {
//            if (it.value == languageList[position].value) {
//                languageList[position].select = true
//                checkedPosition = position
//            }
//        }

        if (checkedPosition != -1) {
            holder.rbStreamQuality.isChecked = checkedPosition == position
            languageList[position].select = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            holder.rbStreamQuality.isChecked = true
            holder.rbStreamQuality.isActivated = true
            languageSelected(languageList[position])

            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbStreamQuality.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                holder.rbStreamQuality.isActivated = true
                languageSelected(languageList[position])

                if (checkedPosition != position) {
                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
            }
        }


    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rbStreamQuality = itemView.rbLanguage!!
        val tvRecommendedText = itemView.tvLanguage!!
    }
}

