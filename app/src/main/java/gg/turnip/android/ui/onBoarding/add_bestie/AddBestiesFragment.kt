package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.ListenableWorker.Result.Success
import com.rooms.ui.main.BaseViewHolder
import com.turnipstyle.util.TextUtil.textChanges
import contacts.core.Contacts
import contacts.core.util.phoneList
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.android.databinding.FragmentAddBestiesBinding
import gg.turnip.android.network.data.AddBestiesBody
import gg.turnip.android.network.data.AddBestiesRequest
import gg.turnip.android.network.data.BestiesContact
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.utils.Constants
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import okhttp3.ResponseBody


class AddBestiesFragment : Fragment() {

    private var addBestieListAdapter: AddBestieListAdapter? = null
    private var searchBestieListAdapter: AddBestieListAdapter? = null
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
        setupView()
        wireListener()
        wireObserver()


    }

    private fun wireObserver() {
        addBestiesViewModel.addBestieResponse.observe(viewLifecycleOwner){
            when(it){
                is gg.turnip.streamer.network.remote.Success<ResponseBody> -> {
                    UserUtil.setShouldShowAddBestie(false)
                    (activity as AddBestieFragmentListener).finishAddBestiesFlow()
                }
                is Failed->{

                }
            }
        }
    }

    private fun wireListener() {
        binding?.startZappingButton?.setOnClickListener {
            val addBestiesRequest = AddBestiesRequest(finalBestiesList)
            addBestiesViewModel.addBesties(addBestiesRequest, requireContext())
        }
        binding?.searchTextView?.textChanges()?.debounce(400)
            ?.onEach {
                if (it.isNullOrBlank().not()) {
                    val contacts = addBestiesViewModel.getContactForSearchText(
                        it.toString().trim(),
                        requireContext()
                    )
                    val searchBestieList = mutableListOf<BestiesContact>()

                    searchBestieList.add(
                        BestiesContact(
                            "All Results", "",
                            "",
                            0,
                            false,
                            AddBestieListAdapter.BestiesViewType.CONTACTS_HEADER
                        )
                    )
                    contacts.forEachIndexed { index, contact ->
                        if (contact.hasPhoneNumber == true) {
                            val bestiecontact =
                                bestiesList.find { it.phoneNumber == contact.phoneList()[0].normalizedNumber && !it.isAddedAsBestie }
                            bestiecontact?.let { it1 ->
                                searchBestieList.add(
                                    it1
                                )
                            }
                        }
                    }
                    searchBestieListAdapter?.addAllContactToAddBestieList(searchBestieList)
                    showSearchedResultView()

                } else {
                    removeSearchedResultView()
                }
            }
            ?.launchIn(lifecycleScope)


    }

    private fun showSearchedResultView() {
        binding?.addBestiesList?.visibility = View.GONE
        binding?.searchContactList?.visibility = View.VISIBLE
    }

    private fun removeSearchedResultView() {
        binding?.addBestiesList?.visibility = View.VISIBLE
        binding?.searchContactList?.visibility = View.GONE
        binding?.searchTextView?.hideKeyboard()
        binding?.searchTextView?.text?.clear()

    }

    private fun setupView() {

        setupAdapter()
    }

    private fun setupAdapter() {
        val contacts = Contacts(requireContext()).query().find()
        bestiesList.add(
            BestiesContact(
                "your Contacts", "",
                "",
                0,
                false,
                AddBestieListAdapter.BestiesViewType.CONTACTS_HEADER
            )
        )
        contacts.forEachIndexed { index, contact ->
            if (contact.hasPhoneNumber == true)
                bestiesList.add(
                    BestiesContact(
                        contact.displayNamePrimary,
                        contact.phoneList()[0].normalizedNumber,
                        contact.photoUri.toString(),
                        index + 1,
                        false,
                        AddBestieListAdapter.BestiesViewType.NOT_ADDED_AS_BESTIE

                    )
                )
        }

        bestiesList.sortBy { it.type.value }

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

    }

    private val bestieSelectedListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            addBestieListAdapter?.addContactToAddBestieList(data)
            finalBestiesList.add(AddBestiesBody(data.phoneNumber))
            binding?.startZappingButton?.isEnabled = true

        }

    }

    private val bestieSelectedFromSearchedContactListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            removeSearchedResultView()
            addBestieListAdapter?.addContactToAddBestieList(data)
            finalBestiesList.add(AddBestiesBody(data.phoneNumber))
            binding?.startZappingButton?.isEnabled = true

        }

    }




    private val bestieRemovedListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            addBestieListAdapter?.removeContactFromAddBestieList(data)
            finalBestiesList.remove(AddBestiesBody(data.phoneNumber))
            if (finalBestiesList.size == 0) {
                binding?.startZappingButton?.isEnabled = false
            }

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

    interface AddBestieFragmentListener {
        fun finishAddBestiesFlow()
    }
}