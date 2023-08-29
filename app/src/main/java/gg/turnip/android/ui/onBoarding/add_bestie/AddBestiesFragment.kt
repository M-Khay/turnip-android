package gg.turnip.android.ui.onBoarding.add_bestie

import android.Manifest
import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.Analytics
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import com.turnipstyle.util.TextUtil.textChanges
import contacts.core.Contacts
import contacts.core.util.phoneList
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentAddBestiesBinding
import gg.turnip.android.network.data.AddBestiesBody
import gg.turnip.android.network.data.AddBestiesRequest
import gg.turnip.android.network.data.BestiesContact
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import okhttp3.ResponseBody


class AddBestiesFragment : BaseNavFragment() {

    private var addBestieListAdapter: AddBestieListAdapter? = null
    private var searchBestieListAdapter: AddBestieListAdapter? = null
    private var bestieListAdapter : BestiesBubbleAdapter? = null
    private var binding: FragmentAddBestiesBinding? = null
    private var addBestieslinearLayoutManager: LinearLayoutManager? = null
    private var searchBestielinearLayoutManager: LinearLayoutManager? = null
    private var bestiesList = mutableListOf<BestiesContact>()
    private var finalBestiesList: MutableList<AddBestiesBody> =
        emptyList<AddBestiesBody>().toMutableList()
    val addBestiesViewModel: AddBestieViewModel by viewModels({ requireActivity() })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentAddBestiesBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        setupView()
        wireListener()
        wireObserver()
    }

    override fun onDestroyView() {
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        super.onDestroyView()
    }

    private fun wireObserver() {
        addBestiesViewModel.addBestieResponse.observe(viewLifecycleOwner){
            when(it){
                is gg.turnip.streamer.network.remote.Success<ResponseBody> -> {
                    (activity as AddBestieFragmentListener).showPnPermissionPage()
                }
                is Failed->{

                }
            }
        }
    }

    private fun wireListener() {
        binding?.startZappingButton?.clickWithDebounce {
            val addBestiesRequest = AddBestiesRequest(finalBestiesList)
            addBestiesViewModel.addBesties(addBestiesRequest, requireActivity())
        }
        binding?.searchTextView?.textChanges()?.debounce(400)
            ?.onEach {
                if (it.isNullOrBlank().not()) {
                    val contacts = addBestiesViewModel.getContactForSearchText(
                        it.toString().trim(),
                        requireContext()
                    )
                    val searchBestieList = mutableListOf<BestiesContact>()
                    val numberedDigitList = mutableListOf<BestiesContact>()

                    contacts.forEachIndexed { index, contact ->
                        if (contact.hasPhoneNumber == true) {
                            val bestiecontact =
                                bestiesList.find { it.phoneNumber == contact.phoneList()[0].normalizedNumber }
                            bestiecontact?.let { it1 ->
                                if (it1.name.isNullOrEmpty() || it1.name[0].isDigit()) {
                                    numberedDigitList.add(it1)
                                } else {
                                    searchBestieList.add(
                                        it1
                                    )
                                }
                            }
                        }
                    }
                    searchBestieList.sortBy { it.name?.lowercase() }
                    numberedDigitList.sortBy { it.name?.lowercase() }
                    searchBestieList.addAll(numberedDigitList)
                    searchBestieListAdapter?.addAllContactToAddBestieList(searchBestieList)
                    showSearchedResultView()

                    if (searchBestieList.isEmpty()) {
                        binding?.emptyResultsView?.visibility = View.VISIBLE
                    } else {
                        binding?.emptyResultsView?.visibility = View.GONE
                    }
                } else {
                    removeSearchedResultView()
                }
            }
            ?.launchIn(lifecycleScope)
    }

    private fun showSearchedResultView() {
        binding?.addBestiesList?.visibility = View.GONE
        binding?.searchContactList?.visibility = View.VISIBLE
        //binding?.listHeader.visibility = View.VISIBLE
        binding?.searchHeader?.root?.visibility = View.VISIBLE
        binding?.listHeader?.root?.visibility = View.GONE
    }

    private fun removeSearchedResultView() {
        binding?.addBestiesList?.visibility = View.VISIBLE
        binding?.searchContactList?.visibility = View.GONE
//        binding?.searchTextView?.hideKeyboard()
        binding?.searchTextView?.text?.clear()
        binding?.emptyResultsView?.visibility = View.GONE
        binding?.searchHeader?.root?.visibility = View.GONE
        binding?.listHeader?.root?.visibility = View.VISIBLE

    }

    private fun setupView() {
        binding?.icContact?.let {
            val resource = Glide.with(requireContext()).asGif()
                .load(R.drawable.ic_doggie);
                resource.into(it);
                resource.into(binding!!.icAvatar);
        }
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(), listOf(Manifest.permission.READ_CONTACTS)
            )
        ) {
            (activity as AddBestieFragmentListener).showRequestReadContactMandatoryPage()
        }
        setupAdapter()
    }

    private fun setupAdapter() {
        val contacts = Contacts(requireContext()).query().find()

        var numberedDigitList = mutableListOf<BestiesContact>()

        contacts.forEachIndexed { index, contact ->
            if (contact.hasPhoneNumber == true && contact.phoneList().isNotEmpty() &&
                contact.displayNamePrimary.equals(contact.phoneList()[0].number).not()
            ) {
                val contact = BestiesContact(
                    contact.displayNamePrimary,
                    contact.phoneList()[0].normalizedNumber,
                    contact.photoUri.toString(),
                    index + 1,
                    false,
                    AddBestieListAdapter.BestiesViewType.NOT_ADDED_AS_BESTIE
                )

                if (contact.name.isNullOrEmpty() || contact.name[0].isLetter().not()) {
                    numberedDigitList.add(contact)
                } else {
                    bestiesList.add(contact)
                }
            }
        }
        bestiesList.sortBy { it.name?.lowercase() }
        numberedDigitList.sortBy { it.name?.lowercase() }
        bestiesList.addAll(numberedDigitList)

        lifecycleScope.launch {
            addBestieslinearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )
            searchBestielinearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )

            binding?.addBestiesList?.layoutManager = addBestieslinearLayoutManager
            binding?.searchContactList?.layoutManager = searchBestielinearLayoutManager
        }

        addBestieListAdapter =
            AddBestieListAdapter(bestiesList, bestieSelectedListener, bestieRemovedListener)
        searchBestieListAdapter =
            AddBestieListAdapter(
                emptyList<BestiesContact>().toMutableList(),
                bestieSelectedFromSearchedContactListener,
                bestieRemovedListener
            )
        binding?.addBestiesList?.adapter = addBestieListAdapter
        binding?.searchContactList?.adapter = searchBestieListAdapter

        bestieListAdapter = BestiesBubbleAdapter(requireContext(),
            mutableListOf(),bestieRemovedListener)
        binding?.addedBestiesRv?.layoutManager = LinearLayoutManager(requireContext(),
            RecyclerView.HORIZONTAL,false)
        binding?.addedBestiesRv?.adapter = bestieListAdapter
    }

    private val bestieSelectedListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            if (finalBestiesList.firstOrNull { it.phoneNumber == data.phoneNumber } == null) {
                onBestieAdded(data)
            }
        }

    }

    private val bestieSelectedFromSearchedContactListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            //removeSearchedResultView()
            onBestieAdded(data)
            searchBestieListAdapter?.notifyBestieUpdated(data,true)
        }
    }

    fun onBestieAdded(data: BestiesContact) {
        //addBestieListAdapter?.addContactToAddBestieList(data)
        if (finalBestiesList.size == 0) {
            binding?.bestiesItems?.visibility = View.VISIBLE
        } else if (finalBestiesList.size > 1) {
            binding?.recommendationTitleStart?.text = getString(R.string.add_besties_title_more)
        }
        bestieListAdapter?.addItem(data)
        finalBestiesList.add(AddBestiesBody(data.phoneNumber,data.name?:"undefined"))
        binding?.startZappingButton?.isEnabled = true
        //binding?.addBestiesList?.scrollToPosition(0)
        addBestieListAdapter?.notifyBestieUpdated(data,true)
        searchBestieListAdapter?.notifyBestieUpdated(data,true)

    }

    fun onBestieRemoved(data: BestiesContact) {
        //addBestieListAdapter?.removeContactFromAddBestieList(data)
        finalBestiesList.remove(AddBestiesBody(data.phoneNumber,data.name?:"undefined"))
        bestieListAdapter?.removeItem(data)
        if (finalBestiesList.size == 0) {
            binding?.bestiesItems?.visibility = View.GONE
            binding?.startZappingButton?.isEnabled = false
        }
        if (finalBestiesList.size == 2) {
            binding?.recommendationTitleStart?.text = getString(R.string.add_besties_title)
        }
        addBestieListAdapter?.notifyBestieUpdated(data,false)
        searchBestieListAdapter?.notifyBestieUpdated(data,false)
    }

    private val bestieRemovedListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            onBestieRemoved(data)
        }
    }

    companion object {
        val TAG = AddBestiesFragment::class.java.name

        @JvmStatic
        fun newInstance() =
            AddBestiesFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }

    private fun EditText.hideKeyboard(
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            context,
            Constants.Analytics.REPLY_TO_CHAT
        )
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(this.windowToken, 0)
    }

    override fun onResume() {
        super.onResume()
        logPageViewEvent()
    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
                eventName = Analytics.TRACK_VIEW_ONBOARDING_BESTIE_PAGE,
                startTime = pageViewTimeStamp,
                Pair("count_besties_added",finalBestiesList.size.toString())
            )
        }
    }

    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "onboarding_bestie_page")
    }

    interface AddBestieFragmentListener {
        fun showRequestReadContactMandatoryPage()

        fun showPnPermissionPage()
    }
}