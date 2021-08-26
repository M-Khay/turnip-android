package com.rooms.ui.bottomSheetDialog.createRoom

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.suggested_room_name_item_view.view.*

@Keep
data class SuggestedRoomNames(
    val name: String,
    val room_title_text: String,
    val room_icon: String,
    val room_thumbnail_icon: String,
    val background: String,
    val type: String,
    var selectedState: SelectedState = SelectedState.HIGHLIGHTED
)

enum class SuggestedRoomNameType(val value: String) {
    CUSTOM("custom"),
    DEFAULT("default")
}

enum class SelectedState() {
    HIGHLIGHTED,
    SELECTED,
    UNSELECTED
}

@Keep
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

            when (data.selectedState) {
                SelectedState.HIGHLIGHTED -> {
                    drawable.setColor(Color.parseColor(data.background))
                    view.roomName.setTextColor(view.context.resources.getColor(R.color.turnipGreyDarkest))
                    Glide.with(view.context).load(data.room_thumbnail_icon)
                        .into(view.roomIcon)
                    if (data.type == SuggestedRoomNameType.CUSTOM.value) {
                        view.roomName.setTextColor(view.context.resources.getColor(R.color.turnipWhite))
                    }

                }
                SelectedState.UNSELECTED -> {
                    view.roomName.setTextColor(view.context.resources.getColor(R.color.turnipGreyMedium))
                    drawable.setColor(view.context.resources.getColor(R.color.turnipGreyBlack))
                    Glide.with(view.context).load(data.room_thumbnail_icon)
                        .into(view.roomIcon)
                }
                SelectedState.SELECTED -> {
                    drawable.setColor(Color.parseColor(data.background))
                    view.roomIcon.setImageResource(R.drawable.background_rounded_corner_accent_16dp_with_border_grey_darkest)
                    view.roomName.setTextColor(view.context.resources.getColor(R.color.turnipGreyDarkest))
                }
            }

            view.roomName.text = data.name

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
            if (index == position)
                item.selectedState = SelectedState.SELECTED
            else
                item.selectedState = SelectedState.UNSELECTED

        }
    }

    override fun getItemCount(): Int {
        return suggestedNamesList.size
    }
}