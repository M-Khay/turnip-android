package gg.turnip.android.ui.onBoarding.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.android.R
import io.michaelrocks.libphonenumber.android.CountryCodeToRegionCodeMap
import kotlinx.android.synthetic.main.bottomsheet_all_country_list.*
import java.util.*


class AllCountryListBottomSheet(val allCountryListItemSelector: AllCountryListItemSelector) : BottomSheetDialogFragment() {
    interface AllCountryListItemSelector{
        fun onCountrySelected(country: Country)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_all_country_list,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rv_country_list.layoutManager = LinearLayoutManager(requireContext())
        val allCountryList = mutableListOf<Country>()

        CountryCodeToRegionCodeMap.getCountryCodeToRegionCodeMap().forEach {
            val countryName = Locale("",it.value[0]).displayCountry
            val country = Country(countryName, it.key, it.value[0])
            allCountryList.add(country)
       }
        allCountryList.sortBy { it.countryName }

        val adapter = AllCountryListAdapter(requireContext(),allCountryList,object :AllCountryListAdapter.OnItemClickListener<Country>{
            override fun onItemClick(view: View?, position: Int, data: Country) {
                allCountryListItemSelector.onCountrySelected(data)
                dismiss()
            }

        })
        rv_country_list.adapter = adapter
    }


    companion object{
        val TAG = "ALL_COUNTRY_LIST_BOTTOM_SHEET"
    }

}
