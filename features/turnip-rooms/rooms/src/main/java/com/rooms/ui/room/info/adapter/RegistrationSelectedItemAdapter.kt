package com.rooms.ui.room.info.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.RegistrationSelectedParamListItemViewBinding
import com.rooms.network.data.roomdetails.Fields

class RegistrationSelectedItemAdapter(
    private val items: List<Fields>,
    private val listener: RegistrationItemClickListener,
    private val context: Context
) : RecyclerView.Adapter<RegistrationSelectedItemAdapter.BaseViewHolder>() {


    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BaseViewHolder {
        return BaseViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.registration_selected_param_list_item_view, parent, false))
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        val item = items.elementAt(position)
        holder.setData(item)
        holder.binding.name.setOnClickListener {
            listener.onItemClicked(position, false)
            notifyDataSetChanged()
        }
        holder.binding.isMandatoryCB.setOnCheckedChangeListener { buttonView, isChecked ->
            item.isRequired = isChecked
        }

        if (isNameField(item.name)) {
            holder.binding.name.setCompoundDrawablesRelativeWithIntrinsicBounds(0,0,0,0)
            holder.binding.isMandatoryCB.visibility = View.GONE
            holder.binding.isMandatoryTV.text = context.getString(R.string.this_is_mandatory)
            holder.binding.name.isEnabled = false
            holder.binding.isMandatoryCB.isChecked = true
        }

    }

    private fun isNameField(fieldKey : String) : Boolean {
        return fieldKey == "Name"
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class BaseViewHolder(val binding: RegistrationSelectedParamListItemViewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun setData(data: Fields) {
            binding.name.text = data.name
            binding.isMandatoryCB.isChecked = data.isRequired
        }
    }

}