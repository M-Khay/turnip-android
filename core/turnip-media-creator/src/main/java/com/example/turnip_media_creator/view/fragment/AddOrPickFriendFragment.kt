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
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.databinding.FragmentAddPickFriendBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.network.data.ContactListResponseBody
import com.example.turnip_media_creator.network.data.SelectFriendContactList
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


class AddOrPickFriendFragment(item: FaceItem) : DialogFragment() {

    private val selectContactsViewModel: AddPickFriendViewModel by viewModels()
    private lateinit var mBinding : FragmentAddPickFriendBinding
    private var selectContactListAdapter: SelectFriendAdapter? = null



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

        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        selectContactsViewModel.getSelectContactList(requireContext())
        wireListener()
        wireObserver()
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
    
    private fun setupView(contactListResponseBody: ContactListResponseBody) {
        mBinding.inviteContactsRV.layoutManager = LinearLayoutManager(
            requireContext(),
            RecyclerView.VERTICAL, false
        )
    }


    private fun wireListener() {
        mBinding.backIcon.setOnClickListener {
            dismiss()
        }
        mBinding.searchTextView?.textChanges()?.debounce(400)
            .onEach { searchedText ->
                if (searchedText.isNullOrBlank().not()) {
                    mBinding.seperator.visibility = View.GONE
                    mBinding.searchResultHeader.visibility = View.VISIBLE
                    mBinding.clearSearch.visibility = View.VISIBLE
                    //inviteAll?.visibility = View.GONE

                    val inviteContacts = selectContactsViewModel.receivedInviteContactList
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
        selectContactsViewModel.receivedInviteContactList?.toMutableList()
            ?.let { selectContactListAdapter?.setSearchedInviteContactList(it) }
        mBinding.emptyResultsView.visibility = View.GONE
        mBinding.searchResultHeader.visibility = View.GONE
        mBinding.clearSearch.visibility = View.GONE
        //inviteAll?.visibility = View.VISIBLE
        mBinding.seperator.visibility = View.VISIBLE
        mBinding.searchTextView.text.clear()

    }

    private fun wireObserver() {
        selectContactsViewModel.inviteContactList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<SelectFriendContactList>> -> {
                    mBinding.loadingView.visibility = View.GONE
                    mBinding.internetError.visibility = View.GONE
                    val data = it.data.getContentIfNotHandled()
                    data?.data?.let {
                        setupView(it)
                        selectContactsViewModel.receivedInviteContactList = it.contacts
                        // set invite contact list to adapter.
                        selectContactListAdapter = SelectFriendAdapter(
                            it.contacts.toMutableList(),
                            object : OnItemClickListener<ContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: ContactList
                                ) {
                                    //TODO click listener
                                }

                            })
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
            }
        }
    }
}