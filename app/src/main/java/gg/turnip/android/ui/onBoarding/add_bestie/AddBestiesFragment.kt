package gg.turnip.android.ui.onBoarding.add_bestie

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.rooms.ui.main.BaseViewHolder
import contacts.core.Contacts
import contacts.core.util.phoneList
import gg.turnip.android.databinding.FragmentAddBestiesBinding
import gg.turnip.android.network.data.BestiesContact
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.FollowUserRecommendationAdapter
import kotlinx.coroutines.launch


class AddBestiesFragment : Fragment() {

    private var addBestieListAdapter: AddBestieListAdapter? = null
    private var searchBestieListAdapter: AddBestieListAdapter? = null
    private var binding: FragmentAddBestiesBinding? = null
    private var addBestieslinearLayoutManager: LinearLayoutManager? = null
    private var addedBestieslinearLayoutManager: LinearLayoutManager? = null
    private var searchBestielinearLayoutManager: LinearLayoutManager? = null
    private var bestiesList = mutableListOf<BestiesContact>()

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
//        wireObserver()


    }

    private fun wireListener() {

    }

    private fun setupView() {


        setupAdapter()
    }

    private fun setupAdapter() {
        val contacts = Contacts(requireContext()).query().find()
        contacts.forEachIndexed { index, contact ->
            if (contact.hasPhoneNumber == true)
                bestiesList.add(
                    BestiesContact(
                        contact.displayNamePrimary,
                        contact.phoneList()[0].normalizedNumber,
                        contact.photoUri.toString(),
                        index,
                        false
                    )
                )
        }
        lifecycleScope.launch {
            addBestieslinearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )
            addedBestieslinearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )
            searchBestielinearLayoutManager = LinearLayoutManager(
                context, LinearLayoutManager.VERTICAL, false
            )
            binding?.addBestiesList?.layoutManager = addBestieslinearLayoutManager
            binding?.addedBestiesList?.layoutManager = addedBestieslinearLayoutManager
        }
        bestiesList.sortBy { it.name }
        addBestieListAdapter = AddBestieListAdapter(bestiesList, bestieSelectedListener,bestieRemovedListener)
        searchBestieListAdapter = AddBestieListAdapter(bestiesList,bestieSelectedListener,bestieRemovedListener)
        binding?.addBestiesList?.adapter = addBestieListAdapter

    }

    private val bestieSelectedListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            addBestieListAdapter?.addContactToAddBestieList(data)

        }

    }


    private val bestieRemovedListener = object :
        AddBestieListAdapter.OnItemClickListener<BestiesContact> {
        override fun onItemClick(view: View?, position: Int, data: BestiesContact) {
            addBestieListAdapter?.removeContactFromAddBestieList(data)

        }
    }

    companion object {
        val TAG = AddBestiesFragment::class.java.name

        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance() =
            AddBestiesFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }

    interface AddBestieFragmentListener {
        fun finishAddBestiesFlow()
    }
}