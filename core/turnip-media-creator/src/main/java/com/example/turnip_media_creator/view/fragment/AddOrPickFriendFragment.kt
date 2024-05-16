package com.example.turnip_media_creator.view.fragment

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.databinding.FragmentAddPickFriendBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.network.data.ContactListResponseBody
import com.example.turnip_media_creator.network.data.SelectFriendContactList
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

const val HEIGHT_PADDING_FACTOR_IMAGE = 0.4
const val WIDTH_PADDING_FACTOR_IMAGE = 0.2

class AddOrPickFriendFragment(val item: FaceItem, val profile: ContactList?, val coverId : String? = null) : DialogFragment() {

    private lateinit var mBinding : FragmentAddPickFriendBinding
    private var selectContactListAdapter: SelectFriendAdapter? = null
    var pageViewTimeStamp : Long? = null
    var search : Boolean = false


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(inflater,R.layout.fragment_add_pick_friend,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pageViewTimeStamp = System.currentTimeMillis()

        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        wireListener()
        wireObserver()
        profile?.let {
            onUserSelected(it, -1)
        }
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(getPageType())
    }


    override fun onStart() {
        super.onStart()
        val dialog = dialog
        if (dialog != null) {
            val width = ViewGroup.LayoutParams.MATCH_PARENT
            val height = ViewGroup.LayoutParams.MATCH_PARENT
            dialog.window!!.setLayout(width, height)
        }
    }

    private fun setupView() {
        mBinding.inviteContactsRV.layoutManager = LinearLayoutManager(
            requireContext(),
            RecyclerView.VERTICAL, false
        )
    }

    private fun getAddPickFriendViewModel() : AddPickFriendViewModel = (requireActivity() as AICoverCreatorActivity).selectContactsViewModel

    private fun wireListener() {
        mBinding.backIcon.setOnClickListener {
            dismiss()
            logViewPageEvent(true,false, contactProperties =  "", contactType = "")
        }
        mBinding.searchTextView?.textChanges()?.debounce(400)
            ?.onEach { searchedText ->
                if (searchedText.isNullOrBlank().not()) {
                    mBinding.seperator.visibility = View.GONE
                    mBinding.searchResultHeader.visibility = View.VISIBLE
                    mBinding.clearSearch.visibility = View.VISIBLE
                    //inviteAll?.visibility = View.GONE

                    val inviteContacts = getAddPickFriendViewModel().receivedInviteContactList
                    val searchedInviteContacts: MutableList<ContactList> =
                        emptyList<ContactList>().toMutableList()
                    inviteContacts?.forEachIndexed { index, contact ->
                        if (contact.name.contains(searchedText!!,true)) {
                            searchedInviteContacts.add(contact)
                        }
                    }
                    if (searchedInviteContacts.isEmpty()) {
                        mBinding.inviteContactsRV.visibility = View.GONE
                        mBinding.emptyResultsView.visibility = View.VISIBLE
                        mBinding.internetError.visibility = View.GONE
                    } else {
                        mBinding.emptyResultsView.visibility = View.GONE
                        mBinding.inviteContactsRV.visibility = View.VISIBLE
                    }

                    selectContactListAdapter?.setSearchedInviteContactList(searchedInviteContacts)
                    search = true
                } else {
                    removeSearchedResultView()
                }
            }?.launchIn(lifecycleScope)

        mBinding.clearSearch.setOnClickListener {
            removeSearchedResultView()
        }
    }

    private fun removeSearchedResultView() {
        mBinding.inviteContactsRV.visibility = View.VISIBLE
        getAddPickFriendViewModel().receivedInviteContactList?.toMutableList()
            ?.let { selectContactListAdapter?.setSearchedInviteContactList(it) }
        mBinding.emptyResultsView.visibility = View.GONE
        mBinding.searchResultHeader.visibility = View.GONE
        mBinding.clearSearch.visibility = View.GONE
        //inviteAll?.visibility = View.VISIBLE
        mBinding.seperator.visibility = View.VISIBLE
        mBinding.searchTextView.text.clear()
        search = false

    }

    private fun wireObserver() {
        getAddPickFriendViewModel().inviteContactList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<SelectFriendContactList>> -> {
                    mBinding.loadingView.visibility = View.GONE
                    mBinding.internetError.visibility = View.GONE
                        it.data.peekContent().let {
                        setupView()
                        val newContactList = addSelfToContacts(it.data)
                        getAddPickFriendViewModel().receivedInviteContactList = newContactList;
                        // set invite contact list to adapter.
                        selectContactListAdapter = SelectFriendAdapter(
                            newContactList.toMutableList(),
                            object : OnItemClickListener<ContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: ContactList
                                ) {
                                    onUserSelected(data , position)
                                }

                            },AuthPrefsUtil.getPrimaryClubId())
                        mBinding.inviteContactsRV.adapter = selectContactListAdapter

                    }
                }
                is Loading -> {
                    mBinding.loadingView.visibility = View.VISIBLE

                }

                is Failed -> {
                    mBinding.loadingView.visibility = View.GONE
                    mBinding.internetError.visibility = View.VISIBLE
                }

                else -> {}
            }
        }
    }

    private fun addSelfToContacts(it: ContactListResponseBody): List<ContactList> {
        val newList : MutableList<ContactList> = mutableListOf()
        val sorted = it.contacts.sortedByDescending { it.priority }
        newList.add(ContactList(_id = AuthPrefsUtil.getPrimaryClubId(), phoneNumber = AuthPrefsUtil.getPhoneNumber(), userId = AuthPrefsUtil.getUserId(), name = AuthPrefsUtil.getPrimaryClubName(),
            profileId = AuthPrefsUtil.getPrimaryClubId(), userUploadedImage =it.userUploadedImage, priority = 0))
        newList.addAll(sorted)
        return newList
    }

    private var selectedUser : ContactList? = null
    private var selectedContactPosition : Int = -1

    private fun onUserSelected(data: ContactList, position: Int) {
        selectedUser = data
        selectedContactPosition = position
        if (data.userUploadedImage.isNullOrEmpty()) {
            (requireActivity() as AICoverCreatorActivity).launchImagePicker(selectedUser!!,item)
            logViewPageEvent(false,selectedUser?.profileId != null, contactProperties = selectedUser?.toString() ?: "",
                contactType = if (AuthPrefsUtil.getPrimaryClubId() == selectedUser?.profileId) "self" else "friends")
            dismiss()
        } else {
            (requireActivity() as AICoverCreatorActivity).onPreExistingMediaExist(selectedUser!!,item)
            logViewPageEvent(false,selectedUser?.userId != null, contactProperties = selectedUser?.toString() ?: "",
                contactType = if (AuthPrefsUtil.getPrimaryClubId() == selectedUser?.profileId) "self" else "friends")
            dismiss()
        }
    }

    private fun logViewPageEvent(pageDismiss : Boolean, existingUser : Boolean, contactProperties : String, contactType : String ) {
        pageViewTimeStamp?.let {
            MediaCreatorEventLogger(requireContext()).trackPageViewDuration("view_select_contact_page",it,
                mutableMapOf<String, String>().apply {
                    put("cover_id",coverId ?: "")
                    put("page_dismiss",if (pageDismiss) "true" else "false")
                    put("existing_user", if (existingUser) "true" else "false")
                    put("contact_type",contactType)
                    put("contact_properties",contactProperties)
                    put("contacts_loaded",selectContactListAdapter?.isContactsLoaded().toString())
                    put("selected_contact_rank", if (selectedContactPosition < 0) "null" else if (search) getPositionInOriginalList() else selectedContactPosition.toString())
                    put("search", search.toString())
                }
            )
        }
    }

    private fun getPositionInOriginalList(): String {
        return getAddPickFriendViewModel().receivedInviteContactList?.indexOfFirst { it.name == selectedUser?.name }.toString()
    }


    private fun getPageType() = "select_contacts_page"

    companion object {
        const val TAG = "AddOrPickFriend"
    }
}