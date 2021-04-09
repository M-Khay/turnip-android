package com.rooms.ui.room.info.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.registration_unselected_param_list_item_view.view.*

data class RegistrationItem(val name: String, val value: String, val isMandatory: Boolean)
interface RegistrationItemClickListener {
    fun onItemClicked(registrationItem: RegistrationItem, selected: Boolean)
}

class RegistrationUnselectedItemAdapter(
    private val items: List<RegistrationItem>,
    private val listener: RegistrationItemClickListener
) : RecyclerView.Adapter<RegistrationUnselectedItemAdapter.BaseViewHolder>() {

    class BaseViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        fun setData(data: RegistrationItem) {
            view.name.text = data.value
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.registration_unselected_param_list_item_view, parent, false)
        return BaseViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(items[position])
        holder.view.setOnClickListener {
            listener.onItemClicked(items[position], true)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }
}