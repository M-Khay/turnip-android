package gg.turnip.android.ui.onBoarding

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.blongho.country_data.World
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.ui.BaseNavFragment
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.ui.onBoarding.bottomsheet.AllCountryListBottomSheet
import gg.turnip.android.ui.onBoarding.bottomsheet.Country
import gg.turnip.android.util.OnboardingUtils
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
        // if user token is present that means phone number has been verified.
        if(AuthUtils.isUserTokenPresent()){
            findNavController().navigate(
               R.id.action_phoneNumberSignupFragment_to_enterUserNameFragment
            )
        }
        return inflater.inflate(R.layout.fragment_phone_number_signup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    requireActivity().finish()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        wireListeners()
        wireObserver()
        setupView()
    }

    override fun onResume() {
        super.onResume()
        view?.user_phone_number?.requestFocus()
    }
    private fun setupView() {
        view?.user_phone_number?.requestFocus()

        view?.country_code_tv?.text =
            "+ ${userCountry?.countryPhoneCode}"

        Glide.with(requireContext()).load(World.getFlagOf(userCountry?.countryNameCode))
            .transform(CenterCrop(), RoundedCorners(40))
            .into(requireView().country_flag_iv)

        val tncTextView = view?.findViewById<TextView>(R.id.tnc)

        tncTextView?.movementMethod = LinkMovementMethod.getInstance();
        tncTextView?.setLinkTextColor(resources.getColor(gg.turnip.auth.R.color.turnipGreyBlack))
        view?.login_tv?.text =TextUtil.getUnderLinedText(
            requireContext(),
            R.string.existing_user_text,
            R.string.login_text,
        )
        view?.user_phone_number?.setText( OnboardingUtils.getUserPhoneNumber())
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
            OnboardingUtils.saveUserPhoneNumber(user_phone_number.text.toString())
        }
        country_code_container.setOnClickListener {
            AllCountryListBottomSheet(object :
                AllCountryListBottomSheet.AllCountryListItemSelector {
                override fun onCountrySelected(country: Country) {
                    view?.country_code_tv?.text =
                        "+ ${phoneNumberUtil?.getCountryCodeForRegion(country.countryNameCode)}"
                    Glide.with(requireContext()).load(World.getFlagOf(country.countryNameCode))
                        .transform(CenterCrop(), RoundedCorners(40))
                        .into(requireView().country_flag_iv)
                    userCountry = country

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
    private fun goToUrl(url: String) {
        val uriUrl = Uri.parse(url)
        val launchBrowser = Intent(Intent.ACTION_VIEW, uriUrl)
        startActivity(launchBrowser)
    }

    companion object {
        @JvmStatic
        fun newInstance() = PhoneNumberSignupFragment()

    }
}