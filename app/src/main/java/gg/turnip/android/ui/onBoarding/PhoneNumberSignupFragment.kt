package gg.turnip.android.ui.onBoarding

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.text.method.LinkMovementMethod
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.CheckResult
import androidx.autofill.HintConstants
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import by.kirich1409.viewbindingdelegate.viewBinding
import com.blongho.country_data.World
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.gms.auth.api.identity.GetPhoneNumberHintIntentRequest
import com.google.android.gms.auth.api.identity.Identity
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.util.TextUtil
import gg.turnip.android.AppApi
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentPhoneNumberSignupBinding
import gg.turnip.android.network.data.onboarding.OtpRequest
import gg.turnip.android.ui.onBoarding.bottomsheet.AllCountryListBottomSheet
import gg.turnip.android.ui.onBoarding.bottomsheet.Country
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.AnalyticsConstants.TRACK_CLICK_CONTINUE_BUTTON_PHONE_ONBOARDING_PAGE
import gg.turnip.android.util.AnalyticsConstants.TRACK_CLICK_EVENT_ENTER_PHONE_NUMBER
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.App
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import okhttp3.ResponseBody
import org.json.JSONObject
import java.util.Locale

class PhoneNumberSignupFragment : BaseOnboardingFragment(R.layout.fragment_phone_number_signup) {
    
    private var phoneNumberHintIntentResultLauncher: ActivityResultLauncher<IntentSenderRequest>? =
        null
    var phoneNumberUtil: PhoneNumberUtil? = null
    var userCountry: Country? = null
    val args: PhoneNumberSignupFragmentArgs by navArgs()
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    
    private var defaultCountryCode: Boolean = true
    val mBinding: FragmentPhoneNumberSignupBinding by viewBinding(
        FragmentPhoneNumberSignupBinding::bind
    )
    private var autoFill = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (OnboardingUtils.hasVerifiedPhoneNumber()) {
            try {
                findNavController().navigate(
                    R.id.action_phoneNumberSignupFragment_to_enterUserNameFragment
                )
            } catch (e: Exception) {
                //findNavController().navigate(R.id.enterUserNameFragment)
            }
            return
        }
        World.init(activity?.applicationContext)
        phoneNumberUtil = PhoneNumberUtil.createInstance(requireContext())
            phoneNumberHintIntentResultLauncher =
              registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
                  if (result.resultCode == Activity.RESULT_CANCELED) {
                      return@registerForActivityResult
                  }
                  try {
                      autoFill = true
                      var phoneNumber = Identity.getSignInClient(requireActivity()).getPhoneNumberFromIntent(result.data)
                      if (phoneNumber.contains("+27")) {
                          userCountry = Country("South Africa","27","ZA",true)
                      } else if (phoneNumber.contains("+91")) {
                          userCountry = Country("India","91","IN",true)
                      }
                      mBinding.userPhoneNumber.setText(phoneNumber.replace("+${userCountry?.countryPhoneCode}",""))
                      updateCountryCode()
                      Handler(Looper.getMainLooper()).postDelayed({
                      ZapEventTrackerHelper(requireContext()).trackAutoFillEvent(type = "phone_number",pagetype = AnalyticsConstants.TRACK_PHONE_NUMBER_ONBOARDING_PAGE,
                          default_phone_number = phoneNumber,formatted_phone_number = mBinding.userPhoneNumber.text.toString(), continue_button_state = mBinding.continueButton.isEnabled,
                          countryPhoneCode = userCountry?.countryPhoneCode ?: "")}, 300)
                  } catch(e: Exception) {
                      Log.e("PhoneNumberSignupFragment", "Phone Number Hint failed")
                  }


              }
          
          val request: GetPhoneNumberHintIntentRequest = GetPhoneNumberHintIntentRequest.builder().build()
          Identity.getSignInClient(requireActivity())
              .getPhoneNumberHintIntent(request)
              .addOnSuccessListener { result: PendingIntent ->
                  try {
                      phoneNumberHintIntentResultLauncher?.launch(
                          IntentSenderRequest.Builder(result).build()
                      )
                      ZapEventTrackerHelper(requireContext()).trackViewAutoFIllLauncher(pageType = AnalyticsConstants.TRACK_PHONE_NUMBER_ONBOARDING_PAGE)
                  } catch (e: Exception) {
                      Log.e("PhoneNumberSignupFragment", "Launching the PendingIntent failed")
                  }
              }
              .addOnFailureListener {
                  Log.e("PhoneNumberSignupFragment", it.message.toString())
              }
        
    }
    
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    clickDismiss = true
                    requireActivity().finish()
                    
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        wireListeners()
        wireObserver()
        
    }

    override fun onStart() {
        super.onStart()
        trackPageViewEvent()

        if (userCountry == null) {
            val userCountryNameCode = UserUtil.getUserCountry(requireContext())
            val userCountryPhoneCode =
                phoneNumberUtil?.getCountryCodeForRegion(userCountryNameCode.uppercase()) ?: 0
            val userCountryName = Locale("", userCountryNameCode).displayCountry
            userCountry =
                Country(userCountryName, userCountryPhoneCode.toString(), userCountryNameCode)
        }
        setupView()
        //mBinding.userPhoneNumber.requestFocus()
    }
    
    override fun onStop() {
        super.onStop()
        trackViewPageEventWithDismissReason()
    }

    
    fun trackViewPageEventWithDismissReason() {
        val dismissReason =
            if (clickDismiss) "click_dismiss" else if (clickContinue) "click_continue" else ""
        val gcdDataReceived = Prefs.getBoolean(Constants.GCD_CALL_BACK_RECEIVED, false)
        val acquisitionData = Prefs.getString(Constants.APPSFLYER_ACQUISITION_DATA)
        
        
        val extraProperties = mutableMapOf<String, Any>().apply {
            put("default_country_code", defaultCountryCode.toString())
            put(
                "phone_number",
                "${userCountry?.countryPhoneCode.toString()}${mBinding.userPhoneNumber.text.toString()}"
            )
            put("dismiss_trigger", dismissReason)
            put("autofill", autoFill.toString())
            put(Constants.GCD_CALL_BACK_RECEIVED, gcdDataReceived.toString())
            if (gcdDataReceived) {
                try {
                    val acquisitionDataObject = JSONObject(acquisitionData)
                    put(Constants.APPSFLYER_ACQUISITION_DATA, acquisitionDataObject)
                } catch (_: Exception) {
                
                }
            }
        }
        trackPageViewEventDuration(
            AnalyticsConstants.TRACK_VIEW_PHONE_NUMBER_ONBOARDING_PAGE,
            extraProperties
        )
        clickDismiss = false
        clickContinue = false
    }
    
    fun trackPageViewEvent() {
        val gcdDataReceived = Prefs.getBoolean(Constants.GCD_CALL_BACK_RECEIVED, false)
        val acquisitionData = Prefs.getString(Constants.APPSFLYER_ACQUISITION_DATA)
        
        val extraProperties = mutableMapOf<String, Any>().apply {
            put(Constants.GCD_CALL_BACK_RECEIVED, gcdDataReceived.toString())
            if (gcdDataReceived) {
                try {
                    val acquisitionDataObject = JSONObject(acquisitionData)
                    put(Constants.APPSFLYER_ACQUISITION_DATA, acquisitionDataObject)
                } catch (_: Exception) {
                
                }
            }
        }
        trackPageViewEvent(AnalyticsConstants.TRACK_PHONE_NUMBER_ONBOARDING_PAGE, extraProperties)
        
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
        mBinding.userPhoneNumber.requestFocus()
        updateCountryCode()
        if (mBinding.userPhoneNumber.text.isNullOrEmpty())
            mBinding.userPhoneNumber.setText(OnboardingUtils.getUserPhoneNumber())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mBinding.userPhoneNumber.setAutofillHints( HintConstants.AUTOFILL_HINT_PHONE_NATIONAL)
        }
    }

    private fun updateCountryCode() {
        mBinding.countryCodeTv.text =
            "+ ${userCountry?.countryPhoneCode}"
        Glide.with(requireContext()).load(World.getFlagOf(userCountry?.countryNameCode))
            .transform(CenterCrop(), RoundedCorners(40))
            .into(mBinding.countryFlagIv)
    }

    private fun showSignUpView() {
        mBinding.phoneNumberSignupHeading.visibility = View.VISIBLE
        mBinding.phoneNumberLoginHeading.visibility = View.GONE
        mBinding.loginAsDifferentUserTv.visibility = View.GONE
        mBinding.tnc.visibility = View.VISIBLE
        val tncTextView = view?.findViewById<TextView>(R.id.tnc)
        tncTextView?.movementMethod = LinkMovementMethod.getInstance();
        tncTextView?.setLinkTextColor(resources.getColor(gg.turnip.auth.R.color.turnipGreyBlack))
        mBinding.continueButton.text = resources.getString(R.string.continue_text)
    }
    
    private fun showLoginView() {
        mBinding.phoneNumberSignupHeading.visibility = View.GONE
        mBinding.tnc.visibility = View.GONE
        mBinding.loginAsDifferentUserTv.visibility = View.VISIBLE
        mBinding.phoneNumberSignupTitle.text =
            resources.getString(R.string.phone_number_login_title)
        changeMargins(96, mBinding.phoneNumberSignupTitle)
        changeMargins(80, mBinding.countryCodeContainer)
        
        mBinding.continueButton.text = resources.getString(R.string.get_otp_text)
    }
    
    private fun showAddPhoneNumberView() {
        mBinding.phoneNumberSignupHeading.visibility = View.INVISIBLE
        mBinding.tnc.visibility = View.GONE
        mBinding.loginAsDifferentUserTv.visibility = View.VISIBLE
//        phone_number_signup_sub_title.visibility = View.VISIBLE
        mBinding.phoneNumberSignupTitle.text =
            resources.getString(R.string.phone_number_login_title)
        mBinding.continueButton.text = resources.getString(R.string.get_otp_text)
        if (args?.userName.isNullOrEmpty().not()) {
            mBinding.phoneNumberLoginHeading.visibility = View.VISIBLE
            mBinding.userName.text = "@${args?.userName}"
        }
        
        try {
            mBinding.loginAsDifferentUserTv.text = TextUtil.getUnderLinedText(
                requireContext(),
                R.string.login_as_different_user_text,
                R.string.login_as_different_user_underline_text,
            )
        } catch (exception: Exception) {
        
        }
    }
    
    private fun changeMargins(marginTop: Int, view: View) {
        val currentLayoutParams: ConstraintLayout.LayoutParams = view.layoutParams as LayoutParams
        currentLayoutParams.topMargin = AudioRoomCommonUtils.dpToPixel(96, requireContext())
        view.layoutParams = currentLayoutParams
    }
    
    private fun wireListeners() {
        mBinding.userPhoneNumber.textChanges().debounce(500)
            .onEach { searchText ->
                if (searchText.isNullOrBlank().not()) {
                    val extraProperties = mutableMapOf<String, String>().apply {
                        put("timestamp", System.currentTimeMillis().toString())
                        put(
                            "entered_phone_number",
                            "${userCountry?.countryPhoneCode}${searchText.toString()}"
                        )
                        if (isVisible)
                            put(
                                "continue_button_state",
                                if (mBinding.continueButton.isEnabled) "active" else "inactive"
                            )
                        else
                            put("continue_button_state", "active")
                    }
                    trackClickViewEvent(TRACK_CLICK_EVENT_ENTER_PHONE_NUMBER, extraProperties)
                }
            }
            .launchIn(lifecycleScope)
        
        mBinding.loginAsDifferentUserTv.setOnClickListener {
            userOnboardingViewModel.logoutUser(requireContext())
        }
        mBinding.userPhoneNumber.addTextChangedListener(phoneNumberTextWatcher)
        mBinding.continueButton.setOnClickListener {
            clickContinue = true
            val extraProperties = mutableMapOf<String, String>().apply {
                put(
                    "phone_number",
                    "${userCountry?.countryPhoneCode.toString()}${mBinding.userPhoneNumber.text.toString()}"
                )
            }
            trackClickViewEvent(TRACK_CLICK_CONTINUE_BUTTON_PHONE_ONBOARDING_PAGE, extraProperties)
            findNavController().navigate(
                PhoneNumberSignupFragmentDirections.actionPhoneNumberSignupFragmentToEnterOtpFragment(
                    mBinding.userPhoneNumber.text.toString(),
                    userCountry?.countryPhoneCode.toString()
                )
            )
            OnboardingUtils.saveUserPhoneNumber(mBinding.userPhoneNumber.text.toString())
            userOnboardingViewModel.requestOtp(
                OtpRequest( mBinding.userPhoneNumber.text.toString(),  userCountry?.countryPhoneCode.toString()),
                requireContext()
            )
        }
        mBinding.countryCodeContainer.setOnClickListener {
            AllCountryListBottomSheet(selectedCountry = userCountry, object :
                AllCountryListBottomSheet.AllCountryListItemSelector {
                override fun onCountrySelected(country: Country) {
                    UserUtil.saveUserCountryNameCode(country.countryNameCode)
                    defaultCountryCode = false
                    mBinding.countryCodeTv.text =
                        "+ ${phoneNumberUtil?.getCountryCodeForRegion(country.countryNameCode)}"
                    Glide.with(requireContext()).load(World.getFlagOf(country.countryNameCode))
                        .transform(CenterCrop(), RoundedCorners(40))
                        .into(mBinding.countryFlagIv)
                    userCountry = country
                    validatePhoneNumber(mBinding.userPhoneNumber.text)
                }
                
            }).show(childFragmentManager, AllCountryListBottomSheet.TAG)
        }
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
    
    private fun wireObserver() {
        userOnboardingViewModel.logoutResponse.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer {
                when (it) {
                    is Success<ResponseBody> -> {
                        mBinding.loadingView.visibility = View.GONE
                        // clear everything from prefs except. IS_FIRST_TIME_USER
                        Prefs.clear()
                        Prefs.putBoolean(Constants.NEW_FEATURE_NUMBER, false)
                        // sharedViewModel.clearSelectedStreamAccount()
                        sharedViewModel.clearStreamerDatabase()
                        sharedViewModel.clearStreamingAccounts()
                        sharedViewModel.fbAuthResponse.postValue(null)
                        sharedViewModel.googleAuthResponse.postValue(null)
                        App.getAPI(AppApi::class.java)?.onUserLogoutSuccess(requireActivity())
                    }
                    
                    is Loading -> {
                        mBinding.loadingView.visibility = View.VISIBLE
                    }
                    
                    is Failed -> {
                        mBinding.loadingView.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Something went wrong, please try again",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    
                    else -> {}
                }
            })
    }
    
    private val phoneNumberTextWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }
        
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            
            
            if (s.isNullOrEmpty().not() && (s?.length ?: 0) > 2)
                validatePhoneNumber(s)
        }
        
        override fun afterTextChanged(s: Editable?) {
        }
        
    }

    private fun validatePhoneNumber(s: CharSequence?) {
        try {
            mBinding.continueButton.isEnabled =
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
        val userCountryCodeName = "userCountryCodeName"
        const val userName = "userName"
        val profilePictureUrl = "profilePicUrl"
        
    }
}