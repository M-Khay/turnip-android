package com.rooms.ui.bottomSheetDialog.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.Club
import com.rooms.ui.bottomSheetDialog.SelectClubDialogFragment

class SelectClubAdapter(
    val context: Context,
    private val items: List<Club>,
    private val listener: SelectClubDialogFragment.SelectedClubListener
) : RecyclerView.Adapter<SelectClubAdapter.BaseViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BaseViewHolder {
        val itemView = LayoutInflater.from(context).inflate(
            R.layout.select_club_item_view,
            parent,
            false
        )
        return BaseViewHolder(itemView, context)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(items[position])
        holder.view.setOnClickListener {
            listener.selectedClub(items[position])
        }
    }

    class BaseViewHolder(val view: View, val context: Context) : RecyclerView.ViewHolder(view) {
        fun setData(data: Club) {
            Glide.with(context).load(data.thumbnailUrl)
                .into(view.findViewById(R.id.club_image))
            view.findViewById<TextView>(R.id.club_name).text = data.name


        }
    }

}

