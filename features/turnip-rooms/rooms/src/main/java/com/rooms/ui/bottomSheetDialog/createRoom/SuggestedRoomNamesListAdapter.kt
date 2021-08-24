package com.rooms.ui.bottomSheetDialog.createRoom

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.suggested_room_name_item_view.view.*

data class SuggestedRoomNames(
    val name: String,
    val icon: String,
    val background: String,
    val type: String,
    var isSelected: Boolean = true
)

enum class SuggestedRoomNameType(val value: String) {
    CUSTOM("custom"),
    DEFAULT("default")
}

data class SuggestedRoomNamesList(val data: List<SuggestedRoomNames>)

class SuggestedRoomNamesListAdapter(
    val suggestedNamesList: List<SuggestedRoomNames>,
    val listener: SuggestedRoomNameClickListener
) :

    RecyclerView.Adapter<SuggestedRoomNamesListAdapter.BaseViewHolder>() {


    interface SuggestedRoomNameClickListener {
        fun onRoomNameClicked(room: SuggestedRoomNames)
    }

    class BaseViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        fun setData(data: SuggestedRoomNames) {
            val drawable: GradientDrawable = view.background as GradientDrawable
            if (data.isSelected) {
                drawable.setColor(Color.parseColor(data.background))
                view.roomName.setTextColor(view.context.resources.getColor(R.color.turnipGreyDarkest))
            }else {
                drawable.setColor(view.context.resources.getColor(R.color.turnipGreyBlack))
                view.roomName.setTextColor(view.context.resources.getColor(R.color.turnipGreyMedium))
            }
            view.roomName.text = data.name
            Glide.with(view.context).load(data.icon)
                .into(view.roomIcon)

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(
            R.layout.suggested_room_name_item_view,
            parent,
            false
        )
        return BaseViewHolder(itemView)

    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(suggestedNamesList[position])
        holder.view.setOnClickListener {
            setSelectedName(position)
            listener.onRoomNameClicked(suggestedNamesList[position])
            notifyDataSetChanged()
        }
    }

    private fun setSelectedName(position: Int) {

        suggestedNamesList.forEachIndexed { index, item ->
            item.isSelected = index == position
        }
    }

    override fun getItemCount(): Int {
        return suggestedNamesList.size
    }
}