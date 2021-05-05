package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.game_selection_active.view.*
import kotlinx.android.synthetic.main.game_selection_inactive.view.*

const val TYPE_SELECTED = 0
const val TYPE_DEFAULT = 1

class StreamGameOptionsAdapter(
    val context: Context,
    private val items : List<SelectionData>,
    private val listener : OptionClickListener,
    private var selectedPosition : Int
) : RecyclerView.Adapter<StreamGameOptionsAdapter.BaseViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BaseViewHolder {
        val itemView = LayoutInflater.from(context).inflate(
            if (viewType == TYPE_SELECTED) R.layout.game_selection_active else R.layout.game_selection_inactive
            ,parent,false)
        return BaseViewHolder(itemView,context)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(items[position], selectedPosition == position)
        holder.view.setOnClickListener {
            listener.onSelected(items[position])
            selectedPosition = position
            notifyDataSetChanged()
        }
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == selectedPosition) TYPE_SELECTED else TYPE_DEFAULT
    }


class BaseViewHolder(val view : View, val context: Context) : RecyclerView.ViewHolder(view) {

    fun setData(data : SelectionData, isActive : Boolean) {
        if (isActive) {
            if (data.isImage) {
                view.selection_image.visibility = View.VISIBLE
                view.userRegisteredStatetitle.visibility = View.GONE
                view.selection_image.setImageResource(data.activeDrawable ?: 0)
            } else {
                view.userRegisteredStatetitle.text = data.contentText
                view.selection_image.visibility = View.GONE
                view.userRegisteredStatetitle.visibility = View.VISIBLE
            }
            view.subtitle.text = data.descText
        } else {
            if (data.isImage) {
                view.selection_image_inactive.visibility = View.VISIBLE
                view.title_inactive.visibility = View.GONE
                view.selection_image_inactive.setImageResource(data.inactiveDrawable ?: 0)
            } else {
                view.title_inactive.text = data.contentText
                view.selection_image_inactive.visibility = View.GONE
                view.title_inactive.visibility = View.VISIBLE
            }
            view.subtitle_inactive.text = data.descText
        }
    }

}

    data class SelectionData(val isImage : Boolean, val descText : String, val contentText : String?, val activeDrawable : Int?, val inactiveDrawable : Int?)

    interface OptionClickListener {
        fun onSelected(selectionData: SelectionData)
    }
}
