package com.rooms.ui.bottomSheetDialog.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R

const val TYPE_SELECTED = 0
const val TYPE_DEFAULT = 1

class IconsOptionsAdapter(
    val context: Context,
    private val items: List<SelectionData>,
    private val listener: OptionClickListener,
    private var selectedPosition: Int
) : RecyclerView.Adapter<IconsOptionsAdapter.BaseViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BaseViewHolder {
        val itemView = LayoutInflater.from(context).inflate(
            if (viewType == TYPE_SELECTED) R.layout.game_selection_active else R.layout.game_selection_inactive,
            parent,
            false
        )
        return BaseViewHolder(itemView, context)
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


    class BaseViewHolder(val view: View, val context: Context) : RecyclerView.ViewHolder(view) {

        fun setData(data: SelectionData, isActive: Boolean) {
            if (isActive) {
                Glide.with(context).load(data.activeDrawable)
                    .into(view.findViewById(R.id.selection_image))
            } else {
                Glide.with(context).load(data.inactiveDrawable)
                    .into(view.findViewById(R.id.selection_image_inactive))
            }
        }

    }

    data class SelectionData(val activeDrawable: String, val inactiveDrawable: String)

    interface OptionClickListener {
        fun onSelected(selectionData: SelectionData)
    }
}
