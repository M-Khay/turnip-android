package com.rooms.ui.zap.invite

import android.Manifest
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.invite.InviteContactList
import com.turnipstyle.adapter.BaseViewHolder
import com.rooms.ui.zap.adapter.OnItemClickListener
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.invite_contact_list_row_item.view.*


class InviteContactListAdapter(
    private var inviteContactList: MutableList<InviteContactList>,
    private val inviteContactListener: OnItemClickListener<InviteContactList>,
    private val followContactListener: OnItemClickListener<InviteContactList>,
) : RecyclerView.Adapter<BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView: View
        return when (viewType) {
            else -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.invite_contact_list_row_item, parent, false)
                InviteContactViewHolder(
                    itemView,
                    parent.context,
                    inviteContactListener,
                    followContactListener
                )
            }
        }
    }

    override fun getItemCount(): Int {
        return inviteContactList.size
    }

    fun updateFollowStateForProfile(profileId: String?, state: String?) {
        val contactToUpdateIndex = inviteContactList.indexOfFirst { it.profileId == profileId }
        if (state != null) {
            inviteContactList.find { it.profileId == profileId }?.myFollowState = state
        }
        notifyItemChanged(contactToUpdateIndex)
    }

    fun setSearchedInviteContactList(searchedInviteContactList: MutableList<InviteContactList>) {
        inviteContactList.clear()
        inviteContactList.addAll(searchedInviteContactList)
        notifyDataSetChanged()
    }

    fun resetInviteContactList(completeInviteContactList: MutableList<InviteContactList>) {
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
        private val inviteContactListener: OnItemClickListener<InviteContactList>,
        private val followContactListener: OnItemClickListener<InviteContactList>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is InviteContactList) {
                view.user_name.text = data.name
                view.user_subtext.text = data.phoneNumber

                val font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.resources.getFont(R.font.rubik_medium)
                } else {
                    Typeface.SANS_SERIF
                }
                val drawable: TextDrawable = TextDrawable.builder()
                    .beginConfig()
                    .useFont(font)
                    .textColor(Color.WHITE)
                    .fontSize(64)
                    .withBorder(4)
                    .toUpperCase()
                    .endConfig()
                    .buildRound(
                        data.name?.first().toString(),
                        context.resources.getColor(R.color.turnipGreyDarkest)
                    )
//                27223D
                view.user_profile_pic.setImageDrawable(drawable)

                view.sendInvite.setOnClickListener {
                    inviteContactListener.onItemClick(it, absoluteAdapterPosition, data)
                }

                view.followProfile.setOnClickListener {
                    followContactListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                val savedContactPhotoUri = getContactPhotoUri(data.phoneNumber)

                view.bg_stroke.visibility = View.VISIBLE
                savedContactPhotoUri?.let {
                    Glide.with(context).load(Uri.parse(it))
                        .transform(CenterCrop(), RoundedCorners(72))
                        .into(view.user_profile_pic)
                    view.bg_stroke.visibility = View.GONE
                }

                if (data.onboarded) {
                    view.user_subtext.text = "Already on Zaps"
                    view.sendInvite.visibility = View.INVISIBLE
                    view.followProfile.visibility = View.VISIBLE
                    view.followProfile.text =
                        when (data.myFollowState) {
                            FollowState.FOLLOWING.state -> {
                                view.followProfile.isSelected = false
                                "Following"
                            }
                            FollowState.NOT_FOLLOWING.state -> {
                                view.followProfile.isSelected = true
                                "Follow"
                            }
                            FollowState.REQUESTED.state -> {
                                view.followProfile.isSelected = false
                                "Requested"
                            }

                            else -> "Follow"
                        }
                } else {
                    view.sendInvite.visibility = View.VISIBLE
                    view.followProfile.text = "Follow"
                    view.followProfile.visibility = View.INVISIBLE

                }

            }
        }

        fun getContactPhotoUri(phoneNumber: String?): String? {
            var contactPhotoUri: String? = null

            if ( PermissionHelper.hasPermissionsGranted(
                    context, listOf(Manifest.permission.READ_CONTACTS)
                )
            ) {
                val uri: Uri = Uri.withAppendedPath(
                    ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                    Uri.encode(phoneNumber)
                )
                val cursor = context.getContentResolver().query(
                    uri,
                    arrayOf<String>(
                        ContactsContract.Contacts.DISPLAY_NAME,
                        ContactsContract.PhoneLookup._ID,
                        ContactsContract.PhoneLookup.PHOTO_URI
                    ),
                    null,
                    null,
                    null
                )
                var contactId = ""
                var contactName = ""
                if (cursor?.moveToFirst() == true) {
                    do {
                        if (cursor.getColumnIndex(ContactsContract.Contacts._ID) >= 0 && cursor.getColumnIndex(
                                ContactsContract.Contacts.PHOTO_URI
                            ) >= 0
                        ) {
                            val contactIdColumnIndex =
                                cursor.getColumnIndex(ContactsContract.Contacts._ID)
                            val contactPhotoUriIndex =
                                cursor.getColumnIndex(ContactsContract.Contacts.PHOTO_URI)
                            val contactNameIndex =
                                cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                            contactId = cursor.getString(contactIdColumnIndex)
                            contactName = cursor.getString(contactNameIndex)
                            cursor.getString(contactPhotoUriIndex)?.let {
                                contactPhotoUri = it
                            }
                            Log.d(
                                "InviteContactListAdapter",
                                "Contact Id ${contactId}, photoUri ${contactPhotoUri}, name ${contactName}"
                            )
                        }
                    } while (cursor.moveToNext())
                }
            }
            return contactPhotoUri
        }
    }
}