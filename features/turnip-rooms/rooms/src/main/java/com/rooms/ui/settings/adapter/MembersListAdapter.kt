package com.rooms.ui.settings.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.item_members_list_view.view.*
import kotlinx.android.synthetic.main.item_room_details_member.view.*

class MembersListAdapter(val context: Context,
                         private val list : List<Any>,
                         private val muteStatusInfo : MutableMap<Int,Boolean>
) : RecyclerView.Adapter<MembersListAdapter.BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_members_list_view,parent,false)
        return BaseViewHolder(itemView, context)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(null)
    }

    override fun getItemCount(): Int {
        return list.size + 5
    }

    fun updateMembersView(list: List<Any>) {
        Log.d(TAG, "updateMembersView: notify members count ${list.size}")
        notifyDataSetChanged()    }

    class BaseViewHolder(val view : View, val context: Context) : RecyclerView.ViewHolder(view) {

        var isMicEnabled = false

        fun setData(any: Any?) {
            view.remove.setOnClickListener {
                //remove member
            }
            view.speaker_state.setOnClickListener {
                isMicEnabled = !isMicEnabled
                view.speaker_state.isActivated = isMicEnabled
            }

            Glide.with(context).load("member.profilePicUrl")
                .error(
                    Glide.with(context).load(R.drawable.room_member_placeholder).transform(
                        CenterCrop(), RoundedCorners(96)
                    ))
                .transform( CenterCrop(), RoundedCorners(96))
                .into( view.display_pic)
        }
    }

    companion object {
        const val TAG = "MembersListAdapter"
    }
}