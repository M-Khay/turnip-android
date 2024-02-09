package com.example.turnip_media_creator.view.bottomsheet

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.annotation.CheckResult
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.Profile
import com.example.turnip_media_creator.databinding.BottomsheetSearchProfileForTagBinding
import com.example.turnip_media_creator.network.data.SearchProfileForTagResponse
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.adapter.ProfileSearchListAdapter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

class SearchProfileForTagBottomSheet(val profileForTagClickListener: ProfileForTagClickListener) : BottomSheetDialogFragment() {
    companion object{
        val TAG = this.javaClass.name
    }
    interface ProfileForTagClickListener {
        fun onProfileIconClicked(data: Profile)
    }

    var adapter: ProfileSearchListAdapter? = null
    val mBinding : BottomsheetSearchProfileForTagBinding by viewBinding(BottomsheetSearchProfileForTagBinding::bind)

    private lateinit var profileSearchViewModel : SearchProfileForTagViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        profileSearchViewModel = SearchProfileForTagViewModel(requireContext())
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        wireObservers()
        adapter = ProfileSearchListAdapter()
        mBinding.rvProfileList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        mBinding.rvProfileList.adapter = adapter
        adapter?.setOnProfileClickListener(onProfileIconClickListener)
        resetSearchListView()
    }

    private fun wireListeners() {
        mBinding.searchTextView.textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    profileSearchViewModel.getProfileListForSearchText(it.toString().trim(), requireContext())
                } else {
                    resetSearchListView()
                }
            }
            .launchIn(lifecycleScope)

        mBinding.cancelSearch.setOnClickListener {
            resetSearchListView()
            dismiss()
        }

        mBinding.clearSearch.setOnClickListener {
            resetSearchListView()
        }

    }

    private fun wireObservers() {
        profileSearchViewModel.profileList.observe(viewLifecycleOwner) { it ->
            when (it) {
                is Success<LiveEvent<SearchProfileForTagResponse>> -> {
                    val searchedProfiles = it.data.peekContent().profiles
                    if (searchedProfiles.isNotEmpty()) {
                        showFreshSearchedResultsState(searchedProfiles)
                    }
                }
                is Loading -> {
                }
                is Failed -> {
                }
                else -> {

                }
            }
        }

    }

    val onProfileIconClickListener =
        object : OnItemClickListener<Profile> {
            override fun onItemClick(view: View?, position: Int, data: Profile) {
                profileForTagClickListener.onProfileIconClicked(data)
                dismiss()
            }
        }

    private fun showFreshSearchedResultsState(searchedProfiles: List<Profile>) {
        adapter?.setSearchedProfileList(searchedProfiles)
        mBinding.emptyTagSearchView.visibility = View.GONE
        mBinding.searchResultHeader.visibility = View.VISIBLE
    }


    private fun resetSearchListView() {
        mBinding.searchTextView.text.clear()
        mBinding.searchTextView.requestFocus()
        mBinding.searchTextView.showKeyboard()


        mBinding.emptyTagSearchView.visibility = View.VISIBLE
        mBinding.clearSearch.visibility = View.GONE
        mBinding.searchResultHeader.visibility = View.GONE
        adapter?.clearSearchResults()
    }


    @ExperimentalCoroutinesApi
    @CheckResult
    fun EditText.textChanges(): Flow<CharSequence?> {
        return callbackFlow<CharSequence?> {
            val listener = object : TextWatcher {
                override fun afterTextChanged(s: Editable?) = Unit
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    trySend(s)
                }
            }
            addTextChangedListener(listener)
            awaitClose { removeTextChangedListener(listener) }
        }.onStart { }

    }

    fun View.showKeyboard() {
        this.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
    }
}