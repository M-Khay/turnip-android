package gg.turnip.streamer.ui.streamSetup.bottomSheet.selectLanguage

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameSelect.Languages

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
        holder.rbLanguage.isEnabled = true
        holder.tvLanguage.text = languageList[position].language

        if (checkedPosition != -1) {
            holder.rbLanguage.isChecked = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            holder.rbLanguage.isChecked = true
            holder.rbLanguage.isActivated = true
            languageSelected(languageList[position])

            if (checkedPosition != position) {
//                notifyItemChanged(checkedPosition)
                checkedPosition = position
            }

        }
        holder.rbLanguage.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                holder.rbLanguage.isActivated = true
                languageSelected(languageList[position])
                if (checkedPosition != position) {
//                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
            }
        }


    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rbLanguage = itemView.findViewById<RadioButton>(R.id.rbLanguage)
        val tvLanguage = itemView.findViewById<TextView>(R.id.tvLanguage)
    }
}
