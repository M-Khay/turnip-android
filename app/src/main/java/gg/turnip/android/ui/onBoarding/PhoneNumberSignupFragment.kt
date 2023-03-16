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

import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.fragment.app.Fragment

import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.blongho.country_data.World
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.util.TextUtil

import gg.turnip.android.AppApi
import gg.turnip.android.R
import gg.turnip.android.ui.onBoarding.bottomsheet.AllCountryListBottomSheet
import gg.turnip.android.ui.onBoarding.bottomsheet.Country
import gg.turnip.android.util.OnboardingUtils

import gg.turnip.platform.App
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import gg.turnip.auth.util.UserUtil
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil
import kotlinx.android.synthetic.main.fragment_phone_number_signup.*
import kotlinx.android.synthetic.main.fragment_phone_number_signup.view.*
import okhttp3.ResponseBody
import java.util.*

class PhoneNumberSignupFragment : Fragment() {
    var phoneNumberUtil: PhoneNumberUtil? = null
    var userCountry: Country? = null
    val args: PhoneNumberSignupFragmentArgs by navArgs()

    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        World.init(activity?.applicationContext)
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
        if (OnboardingUtils.hasVerifiedPhoneNumber()) {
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

        val isLoggingIn = args?.isLogginIn
        Log.d("IsLoggingIn", "Value : $isLoggingIn")
        if (isLoggingIn == true) {
            if (args?.userName.isNullOrEmpty().not()) {
                showAddPhoneNumberView()
            } else {
                showLoginView()
            }
        } else {
            showSignUpView()
        }
        view?.user_phone_number?.requestFocus()
        view?.country_code_tv?.text =
            "+ ${userCountry?.countryPhoneCode}"
        Glide.with(requireContext()).load(World.getFlagOf(userCountry?.countryNameCode))
            .transform(CenterCrop(), RoundedCorners(40))
            .into(requireView().country_flag_iv)

        view?.user_phone_number?.setText(OnboardingUtils.getUserPhoneNumber())
    }

    private fun showSignUpView() {
        phone_number_signup_heading.visibility = View.VISIBLE

        phone_number_login_heading.visibility = View.GONE
        login_as_different_user_tv.visibility = View.GONE
        login_tv.visibility = View.VISIBLE
        tnc.visibility = View.VISIBLE
//        phone_number_signup_sub_title.visibility = View.GONE
        privacy_policy_tv.visibility = View.GONE
        val tncTextView = view?.findViewById<TextView>(R.id.tnc)
        tncTextView?.movementMethod = LinkMovementMethod.getInstance();
        tncTextView?.setLinkTextColor(resources.getColor(gg.turnip.auth.R.color.turnipGreyBlack))

        try{
        view?.login_tv?.text = TextUtil.getUnderLinedText(
            requireContext(),
            R.string.existing_user_text,
            R.string.login_text,

        )}catch (exception: Exception){
            view?.login_tv?.text = resources.getString(R.string.existing_user_text)

        }
        continue_button.text = resources.getString(R.string.continue_text)
        iv_phone_number.setBackgroundResource(R.drawable.phone_number_sign_in_image)
    }

    private fun showLoginView() {
        phone_number_signup_heading.visibility = View.GONE
        tnc.visibility = View.GONE
        login_tv.visibility = View.GONE

        login_as_different_user_tv.visibility = View.VISIBLE

//        phone_number_signup_sub_title.visibility = View.VISIBLE
        privacy_policy_tv.visibility = View.VISIBLE
        privacy_policy_tv?.movementMethod = LinkMovementMethod.getInstance();
        privacy_policy_tv?.setLinkTextColor(resources.getColor(gg.turnip.auth.R.color.turnipGreyBlack))
        phone_number_signup_title.text = resources.getString(R.string.phone_number_login_title)
        changeMargins(96, phone_number_signup_title)
        changeMargins(80, country_code_container)

        continue_button.text = resources.getString(R.string.get_otp_text)
        iv_phone_number.setBackgroundResource(R.drawable.phone_number_sign_in_image)


    }

    private fun showAddPhoneNumberView() {
        phone_number_signup_heading.visibility = View.INVISIBLE
        tnc.visibility = View.GONE
        login_tv.visibility = View.INVISIBLE
        login_as_different_user_tv.visibility = View.VISIBLE
//        phone_number_signup_sub_title.visibility = View.VISIBLE
        privacy_policy_tv.visibility = View.VISIBLE
        privacy_policy_tv?.movementMethod = LinkMovementMethod.getInstance();
        privacy_policy_tv?.setLinkTextColor(resources.getColor(gg.turnip.auth.R.color.turnipGreyBlack))
        phone_number_signup_title.text = resources.getString(R.string.phone_number_login_title)
//        changeMargins(96, phone_number_signup_title)
//        changeMargins(80, country_code_container)
        continue_button.text = resources.getString(R.string.get_otp_text)
        iv_phone_number.setBackgroundResource(R.drawable.phone_number_sign_in_image)
        if (args?.userName.isNullOrEmpty().not()) {
            phone_number_login_heading.visibility = View.VISIBLE
            user_name.text = "@${args?.userName}"
        }

        try {
            view?.login_as_different_user_tv?.text = TextUtil.getUnderLinedText(
                requireContext(),
                R.string.login_as_different_user_text,
                R.string.login_as_different_user_underline_text,
            )
        }catch (exception: Exception){
            view?.login_tv?.text = resources.getString(R.string.existing_user_text)

        }
    }

    private fun changeMargins(marginTop: Int, view: View) {
        val currentLayoutParams: ConstraintLayout.LayoutParams = view.layoutParams as LayoutParams
        currentLayoutParams.topMargin = AudioRoomCommonUtils.dpToPixel(96, requireContext())
        view.layoutParams = currentLayoutParams
    }

    private fun wireListeners() {

        login_as_different_user_tv.setOnClickListener {
            userOnboardingViewModel.logoutUser(requireContext())
        }
        login_tv.setOnClickListener {
            initiateLogin(true)
        }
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
            AllCountryListBottomSheet(selectedCountry = userCountry, object :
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

        userOnboardingViewModel.logoutResponse.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer {
                when (it) {
                    is Success<ResponseBody> -> {
                        loading_view.visibility = View.GONE
                        // clear everything from prefs except. IS_FIRST_TIME_USER
                        Prefs.clear()
                        gg.turnip.auth.util.Prefs.clear()
                        Prefs.putBoolean(Constants.NEW_FEATURE_NUMBER, false)
                        // sharedViewModel.clearSelectedStreamAccount()
                        sharedViewModel.clearStreamerDatabase()
                        sharedViewModel.clearStreamingAccounts()
                        sharedViewModel.fbAuthResponse.postValue(null)
                        sharedViewModel.googleAuthResponse.postValue(null)
                        App.getAPI(AppApi::class.java)?.onLoginStateChanged(requireActivity())
//                    findNavController().popBackStack()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Something went wrong, please try again",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            })
    }

    private val phoneNumberTextWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            if (s.isNullOrEmpty().not() && (s?.length ?: 0) > 2)
                try {
                    continue_button.isEnabled =
                        phoneNumberUtil?.isValidNumber(
                            phoneNumberUtil?.parse(
                                s,
                                userCountry?.countryNameCode?.toUpperCase()
                            )
                        ) == true

                } catch (exception: Exception) {
                    Log.d("NumberParseException", "${exception.message}")
                }
        }

        override fun afterTextChanged(s: Editable?) {
        }

    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(true)
    }

    private fun goToUrl(url: String) {
        val uriUrl = Uri.parse(url)
        val launchBrowser = Intent(Intent.ACTION_VIEW, uriUrl)
        startActivity(launchBrowser)
    }

    companion object {

        val isLogginIn = "isLogginIn"
        val userName = "userName"
        val profilePictureUrl = "profilePicUrl"

//        @JvmStatic
//        fun newInstance(isLoggingIn: Boolean): PhoneNumberSignupFragment {
//            return PhoneNumberSignupFragment().apply {
//                arguments = Bundle().apply {
//                    putBoolean(IS_LOGGING_IN, isLoggingIn)
//                }
//            }
//        }
    }
}