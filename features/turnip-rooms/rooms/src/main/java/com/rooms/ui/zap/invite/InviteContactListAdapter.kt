package com.rooms.ui.zap.invite

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.ui.main.BaseViewHolder
import com.rooms.ui.zap.adapter.OnItemClickListener
import kotlinx.android.synthetic.main.invite_contact_list_row_item.view.*

class InviteContactListAdapter(
    private var inviteContactList: MutableList<InviteContactList>,
    private val inviteContactListener: OnItemClickListener<InviteContactList>,
) : RecyclerView.Adapter<BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView: View
        return when (viewType) {
            else -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.invite_contact_list_row_item, parent, false)
                InviteContactViewHolder(itemView, parent.context, inviteContactListener)
            }
        }
    }

    override fun getItemCount(): Int {
        return inviteContactList.size

    }

    fun setSearchedInviteContactList(searchedInviteContactList: MutableList<InviteContactList>,){
        inviteContactList.clear()
        inviteContactList.addAll(searchedInviteContactList)
        notifyDataSetChanged()
    }

    fun  resetInviteContactList(completeInviteContactList: MutableList<InviteContactList>,){
        inviteContactList.clear()
        inviteContactList.addAll(completeInviteContactList)
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(inviteContactList[position])
    }

    class InviteContactViewHolder(
        val view: View,
        val context: Context,
        private val inviteContactListener: OnItemClickListener<InviteContactList>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is InviteContactList) {
                view.user_name.text = data.name
                view.user_subtext.text = data.phoneNumber

                val font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.resources.getFont(R.font.sans_heavy)
                } else {
                    Typeface.SANS_SERIF
                }
                val drawable: TextDrawable = TextDrawable.builder()
                    .beginConfig()
                    .useFont(font)
                    .textColor(Color.WHITE)
                    .fontSize(68)
                    .withBorder(4)
                    .toUpperCase()
                    .endConfig()
                    .buildRound(
                        data.name?.first().toString(),
                        context.resources.getColor( R.color.turnipGreyDarkest)
                    )
                view.user_profile_pic.setImageDrawable(drawable)

                view.setOnClickListener {
                    inviteContactListener.onItemClick(it, absoluteAdapterPosition, data)
                }

            }
        }

    }



}