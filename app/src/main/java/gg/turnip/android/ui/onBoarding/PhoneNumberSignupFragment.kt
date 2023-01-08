package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.blongho.country_data.World
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import gg.turnip.android.R
import gg.turnip.android.ui.onBoarding.bottomsheet.AllCountryListBottomSheet
import gg.turnip.android.ui.onBoarding.bottomsheet.Country
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.utils.UserUtil
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil
import kotlinx.android.synthetic.main.fragment_phone_number_signup.*
import kotlinx.android.synthetic.main.fragment_phone_number_signup.view.*
import java.util.*

class PhoneNumberSignupFragment : Fragment() {
    var phoneNumberUtil: PhoneNumberUtil? = null
    var userCountry: Country? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        World.init(activity?.applicationContext);
        phoneNumberUtil = PhoneNumberUtil.createInstance(requireContext())
        val userCountryNameCode = UserUtil.getUserCountry(requireContext())
        val userCountryPhoneCode =
            phoneNumberUtil?.getCountryCodeForRegion(userCountryNameCode.uppercase()) ?: 0
        val userCountryName = Locale("", userCountryNameCode).displayCountry
        userCountry = Country(userCountryName, userCountryPhoneCode, userCountryNameCode)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_phone_number_signup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireListeners()
        wireObserver()

    }

    private fun setupView() {
        view?.user_phone_number?.requestFocus()
        view?.country_code_tv?.text =
            "+ ${userCountry?.countryPhoneCode}"
        Glide.with(requireContext()).load(World.getFlagOf(userCountry?.countryNameCode))
            .transform( FitCenter(),RoundedCorners(20))
            .into(requireView().country_flag_iv)
    }

    private fun wireListeners() {
        user_phone_number.addTextChangedListener(phoneNumberTextWatcher)
        continue_button.setOnClickListener {
            findNavController().navigate(
                PhoneNumberSignupFragmentDirections.actionPhoneNumberSignupFragmentToEnterOtpFragment(
                    user_phone_number.text.toString(),
                    userCountry?.countryPhoneCode.toString()
                )
            )
        }
        country_code_container.setOnClickListener {
            AllCountryListBottomSheet(object :
                AllCountryListBottomSheet.AllCountryListItemSelector {
                override fun onCountrySelected(country: Country) {
                    view?.country_code_tv?.text =
                        "+ ${phoneNumberUtil?.getCountryCodeForRegion(country.countryNameCode)}"
                    Glide.with(requireContext()).load(World.getFlagOf(country.countryNameCode))
                        .transform(FitCenter(), RoundedCorners(20))
                        .into(requireView().country_flag_iv)
                }

            }).show(childFragmentManager, AllCountryListBottomSheet.TAG)
        }
    }

    private fun wireObserver() {

    }

    private val phoneNumberTextWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            when (s?.length) {
                10 -> {
                    continue_button.isEnabled = true
                }
                else -> {
                    continue_button.isEnabled = false
                }
            }
        }

        override fun afterTextChanged(s: Editable?) {
        }

    }

    companion object {
        @JvmStatic
        fun newInstance() = PhoneNumberSignupFragment()

    }
}