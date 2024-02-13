package gg.turnip.android.ui.onBoarding.bottomsheet

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.annotation.CheckResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.android.databinding.BottomsheetAllCountryListBinding
import gg.turnip.android.ui.onBoarding.UserOnboardingViewModel
import io.michaelrocks.libphonenumber.android.CountryCodeToRegionCodeMap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import java.util.Locale


class AllCountryListBottomSheet(val selectedCountry : Country?,val allCountryListItemSelector: AllCountryListItemSelector) : BottomSheetDialogFragment() {
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    var adapter : AllCountryListAdapter? = null
    val allCountryList = mutableListOf<Country>()

    interface AllCountryListItemSelector{
        fun onCountrySelected(country: Country)
    }


    val mBinding : BottomsheetAllCountryListBinding by viewBinding(
        BottomsheetAllCountryListBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding.rvCountryList.layoutManager = LinearLayoutManager(requireContext())

        CountryCodeToRegionCodeMap.getCountryCodeToRegionCodeMap().forEach {
            val countryName = Locale("",it.value[0]).displayCountry
            val country = Country(countryName, it.key, it.value[0])
            if(country.countryPhoneCode == selectedCountry?.countryPhoneCode){
                country.isSelected = true
            }
            allCountryList.add(country)
       }
        allCountryList.sortBy { it.countryName }

       val selectedCountryIndex  =  allCountryList.indexOfFirst { it.countryPhoneCode == selectedCountry?.countryPhoneCode }

         adapter = AllCountryListAdapter(requireContext(),allCountryList,object :AllCountryListAdapter.OnItemClickListener<Country>{
            override fun onItemClick(view: View?, position: Int, data: Country) {
                allCountryListItemSelector.onCountrySelected(data)
                dismiss()
            }

        })
        mBinding.rvCountryList.adapter = adapter
        mBinding.rvCountryList.scrollToPosition(selectedCountryIndex)
        wireListener()
    }

    private fun wireListener() {
        mBinding.searchTextView.textChanges().debounce(400)
            .onEach {searchText ->
                if (searchText.isNullOrBlank().not()) {
//                    userOnboardingViewModel.getCountryListForSearchText(it.toString().trim())
                    val filteredCountryList = emptyList<Country>().toMutableList()
                    allCountryList.forEach {
                        if(it.countryName.startsWith(searchText?:"")||it.countryNameCode.startsWith(searchText?:"") ){
                            filteredCountryList.add(it)
                        }
                    }
                    adapter?.setCountryList(filteredCountryList)
                } else {
                    resetCountrySearchListView()
                }
            }
            .launchIn(lifecycleScope)

        mBinding.cancelSearch.setOnClickListener {
            dismiss()
        }

    }

    private fun resetCountrySearchListView() {
        adapter?.setCountryList(allCountryList)
    }


    companion object{
        val TAG = "ALL_COUNTRY_LIST_BOTTOM_SHEET"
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
}
