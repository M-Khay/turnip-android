package com.example.turnip_media_creator.view.fragment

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
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.SelectContactListRowItemBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.turnipstyle.adapter.BaseViewHolder
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper

class SelectFriendAdapter (
    private var inviteContactList: MutableList<ContactList>,
    private val onContactSelected: OnItemClickListener<ContactList>,
) : RecyclerView.Adapter<BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = DataBindingUtil.inflate<SelectContactListRowItemBinding>(LayoutInflater.from(parent.context),R.layout.select_contact_list_row_item, parent, false)
        return SelectContactViewHolder(
            itemView,
            parent.context,
            onContactSelected
        )
    }

    override fun getItemCount(): Int {
        return inviteContactList.size
    }

    fun setSearchedInviteContactList(searchedInviteContactList: MutableList<ContactList>) {
        inviteContactList.clear()
        inviteContactList.addAll(searchedInviteContactList)
        notifyDataSetChanged()
    }

    fun resetInviteContactList(completeInviteContactList: MutableList<ContactList>) {
        inviteContactList.clear()
        inviteContactList.addAll(completeInviteContactList)
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(inviteContactList[position])
    }

    class SelectContactViewHolder(
        val view: SelectContactListRowItemBinding,
        val context: Context,
        private val onContactSelected: OnItemClickListener<ContactList>
    ) : BaseViewHolder(view.root) {
        override fun bind(data: Any?) {
            if (data is ContactList) {
                view.userName.text = data.name
                view.userSubtext.text = data.phoneNumber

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
                        data.name.first().toString(),
                        context.resources.getColor(R.color.turnipGreyDarkest)
                    )
//                27223D
                view.userProfilePic.setImageDrawable(drawable)

                val savedContactPhotoUri = getContactPhotoUri(data.phoneNumber)

                view.bgStroke.visibility = View.VISIBLE
                savedContactPhotoUri?.let {
                    Glide.with(context).load(Uri.parse(it))
                        .transform(CenterCrop(), RoundedCorners(72))
                        .into(view.userProfilePic)
                    view.bgStroke.visibility = View.GONE
                }

                view.selectUser.clickWithDebounce {
                    onContactSelected.onItemClick(view.selectUser,0,data)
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

interface OnItemClickListener<T> {
    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     */
    fun onItemClick(view: View?, position: Int, data: T)
}