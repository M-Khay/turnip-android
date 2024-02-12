package com.rooms.ui.room.info.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.Fields


class RegistrationUnselectedItemAdapter(
    private val items: List<Fields>,
    private val listener: RegistrationItemClickListener
) : RecyclerView.Adapter<RegistrationUnselectedItemAdapter.BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.registration_unselected_param_list_item_view, parent, false)
        return BaseViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(items.elementAt(position))
        holder.view.setOnClickListener {
            listener.onItemClicked(position, true)
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class BaseViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        fun setData(data: Fields) {
            view.findViewById<TextView>(R.id.name).text = data.name
        }
    }
}

interface RegistrationItemClickListener {
    fun onItemClicked(position: Int, selected: Boolean)
}