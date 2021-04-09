package com.rooms.ui.room.info.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.registration_unselected_param_list_item_view.view.*

class RegistrationSelectedItemAdapter(
private val items: List<RegistrationItem>,
private val listener: RegistrationItemClickListener
) : RecyclerView.Adapter<RegistrationSelectedItemAdapter.BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegistrationSelectedItemAdapter.BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.registration_selected_param_list_item_view, parent, false)
        return RegistrationSelectedItemAdapter.BaseViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(items[position])
        holder.view.setOnClickListener {
            listener.onItemClicked(items[position], false)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }
    class BaseViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        fun setData(data: RegistrationItem) {
            view.name.text = data.value
        }
    }

}