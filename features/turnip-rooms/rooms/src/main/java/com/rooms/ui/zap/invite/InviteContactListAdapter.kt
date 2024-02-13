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
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.InviteContactListRowItemBinding
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.turnipstyle.adapter.BaseViewHolder
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper


class InviteContactListAdapter(
    private var inviteContactList: MutableList<InviteContactList>,
    private val inviteContactListener: OnItemClickListener<InviteContactList>,
    private val followContactListener: OnItemClickListener<InviteContactList>,
) : RecyclerView.Adapter<BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return when (viewType) {
            else -> {
                InviteContactViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.invite_contact_list_row_item, parent, false),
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
        val binding: InviteContactListRowItemBinding,
        val context: Context,
        private val inviteContactListener: OnItemClickListener<InviteContactList>,
        private val followContactListener: OnItemClickListener<InviteContactList>
    ) : BaseViewHolder(binding.root) {
        override fun bind(data: Any?) {
            if (data is InviteContactList) {
                binding.userName.text = data.name
                binding.userSubtext.text = data.phoneNumber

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
                binding.userProfilePic.setImageDrawable(drawable)

                binding.sendInvite.setOnClickListener {
                    inviteContactListener.onItemClick(it, absoluteAdapterPosition, data)
                }

                binding.followProfile.setOnClickListener {
                    followContactListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                val savedContactPhotoUri = getContactPhotoUri(data.phoneNumber)

                binding.bgStroke.visibility = View.VISIBLE
                savedContactPhotoUri?.let {
                    Glide.with(context).load(Uri.parse(it))
                        .transform(CenterCrop(), RoundedCorners(72))
                        .into(binding.userProfilePic)
                    binding.bgStroke.visibility = View.GONE
                }

                if (data.onboarded) {
                    binding.userSubtext.text = "Already on Zaps"
                    binding.sendInvite.visibility = View.INVISIBLE
                    binding.followProfile.visibility = View.VISIBLE
                    binding.followProfile.text =
                        when (data.myFollowState) {
                            FollowState.FOLLOWING.state -> {
                                binding.followProfile.isSelected = false
                                "Following"
                            }
                            FollowState.NOT_FOLLOWING.state -> {
                                binding.followProfile.isSelected = true
                                "Follow"
                            }
                            FollowState.REQUESTED.state -> {
                                binding.followProfile.isSelected = false
                                "Requested"
                            }

                            else -> "Follow"
                        }
                } else {
                    binding.sendInvite.visibility = View.VISIBLE
                    binding.followProfile.text = "Follow"
                    binding.followProfile.visibility = View.INVISIBLE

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