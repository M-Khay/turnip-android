package com.rooms.ui.bottomSheetDialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R

class RegistrationSelectValueAdapter(
private val values: List<String>?,
private val context: Context,
private val positionToSelect: Int?,
private val valueSelected: (value: String?) -> Unit
) : RecyclerView.Adapter<RegistrationSelectValueAdapter.DataObjectHolder>() {
    private var checkedPosition: Int? = positionToSelect


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.registration_select_value_list_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return values?.size?:0
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {

        holder.itemView.isClickable = true
        holder.rbValue.isEnabled = true
        holder.tvValue.text = values?.get(position)

        if (checkedPosition != -1) {
            holder.rbValue.isChecked = checkedPosition == position
        }

        holder.itemView.setOnClickListener {
            holder.rbValue.isChecked = true
            holder.rbValue.isActivated = true
            valueSelected(values?.get(position))

            if (checkedPosition != position) {
                checkedPosition = position
            }

        }
        holder.rbValue.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                holder.rbValue.isActivated = true
                valueSelected(values?.get(position))
                if (checkedPosition != position) {
                    checkedPosition = position
                }
            }
        }


    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val rbValue = itemView.findViewById<RadioButton>(R.id.rb_value)
        val tvValue = itemView.findViewById<TextView>(R.id.tv_value)
    }
}
