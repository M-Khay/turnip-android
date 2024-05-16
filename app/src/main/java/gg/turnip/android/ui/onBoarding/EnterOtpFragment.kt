package gg.turnip.android.ui.onBoarding

import android.content.IntentFilter
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.view.KeyEvent
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import by.kirich1409.viewbindingdelegate.viewBinding
import com.appsflyer.AFInAppEventType
import com.appsflyer.AppsFlyerLib
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.auth.api.phone.SmsRetrieverClient
import com.google.android.gms.tasks.Task
import com.turnipstyle.util.TextUtil
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.R
import gg.turnip.android.broadcastReceiver.MySMSBroadcastReceiver
import gg.turnip.android.broadcastReceiver.MySMSBroadcastReceiver.OTPReceiveListener
import gg.turnip.android.databinding.FragmentEnterOtpBinding
import gg.turnip.android.network.data.onboarding.GenerateOtpResponse
import gg.turnip.android.network.data.onboarding.OTPErrorResponseCode
import gg.turnip.android.network.data.onboarding.OtpRequest
import gg.turnip.android.network.data.onboarding.ResendOtpResponse
import gg.turnip.android.network.data.onboarding.VerifyOtpRequest
import gg.turnip.android.network.data.onboarding.VerifyOtpResponse
import gg.turnip.android.ui.onBoarding.dialogbox.OTPErrorStateDialog
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.android.util.Util
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import org.json.JSONObject
import kotlin.math.roundToInt


class EnterOtpFragment : BaseOnboardingFragment(R.layout.fragment_enter_otp) {

    val args: EnterOtpFragmentArgs by navArgs()
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private var countDownTimer: CountDownTimer? = null
    val mySMSBroadcastReceiver = MySMSBroadcastReceiver();
    private var autoFillOtp: Boolean = false


    val mBinding: FragmentEnterOtpBinding by viewBinding(
        FragmentEnterOtpBinding::bind
    )

    fun wireListener() {
        mBinding.progressBar.setOnClickListener {
            // do nothing.
        }
        mBinding.backButton.setOnClickListener {
            gotoPhoneNumberSignupPage()
        }
        mBinding.continueButton.setOnClickListener {
            userOnboardingViewModel.verifyOtp(
                VerifyOtpRequest(
                    args.countryCode,
                    args.phoneNumber,
                    userOnboardingViewModel.enteredOtpValue.toInt(),
                    AppsFlyerLib.getInstance().getAppsFlyerUID(requireContext()) ?: ""
                ), requireContext()
            )

        }

        mBinding.resendOtp.setOnClickListener {
            mBinding.resendOtp.isEnabled = false
            userOnboardingViewModel.resentOptRequest(
                OtpRequest(args.phoneNumber, args.countryCode),
                requireContext()
            )
            trackClickResendOtp()
            startCountDowntimer()
            
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    gotoPhoneNumberSignupPage()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        mBinding.opt2.setOnKeyListener(GenericKeyEvent(mBinding.opt2, mBinding.opt1))
        mBinding.opt3.setOnKeyListener(GenericKeyEvent(mBinding.opt3, mBinding.opt2))
        mBinding.opt4.setOnKeyListener(GenericKeyEvent(mBinding.opt4, mBinding.opt3))
        wireListener()
        wireObserver()

        configOtpEditText(
            mBinding.opt1,
            mBinding.opt2,
            mBinding.opt3,
            mBinding.opt4
        )
        mBinding.enterOtpNumber.text = "+${args.countryCode}${args.phoneNumber}"
        mBinding.incorrectOtpTv.visibility = View.GONE

        startCountDowntimer()
    }
    
    private fun startCountDowntimer() {
        countDownTimer = object :
            CountDownTimer(
                30000,
                1000
            ) {
            override fun onTick(duration: Long) {
                if (isAdded && isResumed) {
                    mBinding.resendOtp.isEnabled = false
                    val Ssec = duration / 1000 % 60
                    mBinding.resendOtp.text = requireContext().getString(
                        R.string.didnt_receive_otp_timer,
                        Ssec.toString()
                    )
                }
            }
            
            override fun onFinish() {
                if (isAdded && isResumed) {
                    mBinding.resendOtp.isEnabled = true
                    mBinding.resendOtp.text = TextUtil.getUnderLinedText(
                        requireContext(),
                        R.string.didnt_receive_otp,
                        R.string.didnt_receive_otp_send_again
                    )
                }
            }
        }.start()
    }

    override fun onResume() {
        super.onResume()
        trackPageViewEvent()
        mBinding.opt1.requestFocus()
        mBinding.opt1.isSelected = true
        startSMSRetrieverClient() // Already implemented above.
        requireContext().registerReceiver(
            mySMSBroadcastReceiver,
            IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
        )

        mySMSBroadcastReceiver.init(object : OTPReceiveListener {
            override fun onOTPReceived(otp: String?) {
                if (isAdded) {
                    autoFillOtp = true
                    mBinding.opt1.setText(otp)
                }
                trackReceivedOtpEvent()
            }

            override fun onOTPTimeOut() {

            }
        })

    }


    override fun onStop() {
        super.onStop()
        trackPageViewEventWithDismissReason()
    }

    override fun onPause() {
        super.onPause()
    }

    private fun wireObserver() {
        userOnboardingViewModel.verifyOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<VerifyOtpResponse> -> {
                    mBinding.progressBar.visibility = View.GONE
                    mBinding.incorrectOtpTv.visibility = View.GONE
                    when (it.data.data.error) {
                        OTPErrorResponseCode.INCORRECT_OTP.errorCode -> {
                            userOnboardingViewModel.trackViewErrorMessage(requireContext(),"incorrect_otp",it.data.data.error!!)
                            userOnboardingViewModel.otpErrorCount += 1
                            mBinding.incorrectOtpTv.visibility = View.VISIBLE
                            clearOtpFields()
                        }

                        OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED.errorCode -> {
                            userOnboardingViewModel.otpErrorCount += 1

                            OTPErrorStateDialog(requireContext()).showDialog(
                                args.countryCode + args.phoneNumber,
                                OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED,
                                object : OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                    override fun onOkayButtonClicked() {

                                        gotoPhoneNumberSignupPage()
                                    }
                                })
                        }
                        
                        OTPErrorResponseCode.OTP_EXPIRED.errorCode->{
                            Toast.makeText(requireContext(),"OTP Expired, please click resend to generate new OTP",Toast.LENGTH_LONG).show()
                        }

                        else -> {
                            if (it.data.data.verified) {
                                clickContinue = true
                                if(autoFillOtp.not()){
                                    trackReceivedOtpEvent()
                                }
                                AuthUtils.saveAccessToken(it.data.data.accessToken)
                                AppsFlyerLib.getInstance().setCustomerUserId(it.data.data.user.id)
                                (requireActivity() as UserOnBoardingActivity).saveFeatureFlags(it.data.data.user.featureFlags)
                                OnboardingUtils.saveHasVerifiedPhoneNumber()
                                AuthPrefsUtil.setUserId(it.data.data.user.id)
                                identifyAndSetUserPropertiesOnMixpanel(it.data.data.user.id)
                                OnboardingUtils.saveUserOnboardedState(it.data.data.user.onboarded)
                                it.data.data.clubs?.firstOrNull()?.let { primaryClub ->
                                        AuthPrefsUtil.savePrimaryClub(primaryClub)
                                        AuthPrefsUtil.saveClubsList(it.data.data.clubs!!)
                                    (requireActivity() as UserOnBoardingActivity).saveShouldShowRecommendation(it.data.data.clubs!!)
                                }
                                it.data.data.contactList?.let {
                                    UserUtil.saveUserContactListSharingPreference(it)
                                }

                                AppsFlyerLib.getInstance().logEvent(requireContext(), AFInAppEventType.LOGIN, null);
                                if (it.data.data.user.onboarded) {
//                                    startActivity(HomeActivity.getIntent(requireActivity()))
//                                    requireActivity().finish()
                                    Util.updateUserProfileOnMixPanel(requireActivity())
                                    (requireActivity() as UserOnBoardingActivity).syncContactsIfRequired(UserUtil.getUserContactListSharingPreference())
                                } else {
                                    if (findNavController().currentDestination?.id == R.id.enterOtpFragment)
                                        findNavController().navigate(R.id.action_enterOtpFragment_to_enterUserNameFragment)

                                }

                            }
                        }
                    }
                    userOnboardingViewModel.verifyingOtp = false
                    userOnboardingViewModel._verifyOtpResponse.value = null
                }

                is Loading -> {
                    mBinding.progressBar.visibility = View.VISIBLE
                    userOnboardingViewModel.verifyingOtp = true
                }

                is Failed -> {
                    mBinding.progressBar.visibility = View.GONE
                    userOnboardingViewModel.verifyingOtp = false
                }

                else -> {
                    userOnboardingViewModel.verifyingOtp = false
                }
            }
        }

        userOnboardingViewModel.generateOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<GenerateOtpResponse>> -> {
                    val data = it.data.getContentIfNotHandled()
                    data?.let {
                        if (it.data.generated) {

                        } else {
                            when (it.data.error) {
                                OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED.errorCode -> {
                                    userOnboardingViewModel.otpErrorCount += 1

                                    OTPErrorStateDialog(requireContext()).showDialog(
                                        args.countryCode + args.phoneNumber,
                                        OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED,
                                        object :
                                            OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                            override fun onOkayButtonClicked() {
                                                gotoPhoneNumberSignupPage()
                                            }
                                        })

                                }

                                else -> {
                                    userOnboardingViewModel.otpErrorCount += 1
                                    OTPErrorStateDialog(requireContext()).showDialog(
                                        args.countryCode + args.phoneNumber,
                                        OTPErrorResponseCode.OTP_NOT_GENERATED,
                                        object :
                                            OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                            override fun onOkayButtonClicked() {
                                                gotoPhoneNumberSignupPage()
                                            }
                                        })
                                }
                            }
                        }
                    }

                }

                is Failed -> {
                }

                else -> {}
            }
        }

        userOnboardingViewModel.resendOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ResendOtpResponse>> -> {
                    val data = it.data.getContentIfNotHandled()
                    data?.let {
                        if (it.data.sent) {

                        } else {
                            when (it.data.error) {
                                OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED.errorCode -> {
                                    userOnboardingViewModel.otpErrorCount += 1

                                    OTPErrorStateDialog(requireContext()).showDialog(
                                        args.countryCode + args.phoneNumber,
                                        OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED,
                                        object :
                                            OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                            override fun onOkayButtonClicked() {
                                                gotoPhoneNumberSignupPage()
                                            }
                                        })

                                }

                                else -> {
                                    userOnboardingViewModel.otpErrorCount += 1
                                    OTPErrorStateDialog(requireContext()).showDialog(
                                        args.countryCode + args.phoneNumber,
                                        OTPErrorResponseCode.OTP_NOT_GENERATED,
                                        object :
                                            OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                            override fun onOkayButtonClicked() {
                                                gotoPhoneNumberSignupPage()
                                            }
                                        })
                                }
                            }

                        }
                    }
                }

                else -> {}
            }
        }
    }


    private fun clearOtpFields() {
        mBinding.opt4.setText("")
        mBinding.opt3.setText("")
        mBinding.opt2.setText("")
        mBinding.opt1.setText("")
        mBinding.opt4.isSelected = false
        mBinding.opt3.isSelected = false
        mBinding.opt2.isSelected = false
        mBinding.opt1.isSelected = true
        mBinding.opt1.requestFocus()

    }

    private class GenericKeyEvent(
        private val currentView: EditText,
        private val previousView: EditText?
    ) : View.OnKeyListener {
        override fun onKey(v: View?, keyCode: Int, event: KeyEvent): Boolean {
            if (event.action === KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL
                && currentView.text.toString().isEmpty()
            ) {
                previousView?.requestFocus()
                currentView?.isSelected = false
                previousView?.isSelected = true
                return true
            }
            return false
        }
    }

    fun configOtpEditText(vararg etList: EditText) {
        val afterTextChanged = { index: Int, e: Editable? ->
            val text = e.toString()
            val currentView = etList[index]

            val nextView = if (index == etList.size - 1) null else etList[index + 1]
            if (nextView != null && text.length == 1) {
                mBinding.incorrectOtpTv.visibility = View.GONE
                etList.forEachIndexed { i, view ->
                    view.isSelected = false
                }
                nextView.requestFocus()
                nextView?.isSelected = true
            }
            if (text.length == 2) {
                currentView?.setText(text[text.length - 1].toString())
                currentView?.setSelection(currentView.text.length)
            } else if (text.length > 2) {
                var currentIndex = index
                for (i in text.indices) {
                    if ((currentIndex < etList.size)) {
                        val etView = etList[currentIndex++]
//                    etList.forEachIndexed { index, etView ->
                        etView.setText(text[i].toString())
                        etView?.setSelection(etView.text.length)
                    }
                }
            }
            var isAnyTextFieldEmpty: Boolean = false
            val enteredOtpVale: StringBuilder = StringBuilder("")
            etList.forEach {
                enteredOtpVale.append(it.text)
                if (it.text.isEmpty()) {
                    mBinding.continueButton.isEnabled = false
                    isAnyTextFieldEmpty = true
                } else if (isAnyTextFieldEmpty.not()) {
                    mBinding.continueButton.isEnabled = true
                }
            }

            if (mBinding.continueButton.isEnabled) {
                try {
                    userOnboardingViewModel.setEnteredOtpValue(enteredOtpVale.toString())
                    userOnboardingViewModel.verifyOtp(
                        VerifyOtpRequest(
                            args.countryCode,
                            args.phoneNumber,
                            userOnboardingViewModel.enteredOtpValue.toInt(),
                            AppsFlyerLib.getInstance().getAppsFlyerUID(requireContext()) ?: ""
                        ), requireContext()
                    )

                } catch (exception: Exception) {
                    clearOtpFields()
                }
            }
            false
        }
        etList.forEachIndexed { index, editText ->
            editText.doAfterTextChanged { afterTextChanged(index, it) }
        }
        etList.forEach {
            it.setOnFocusChangeListener { view, b ->
                etList.forEach {
                    it.isSelected = false
                }
                view.isSelected = true
            }
        }
    }

    private fun startSMSRetrieverClient() {
        val client: SmsRetrieverClient = SmsRetriever.getClient(requireContext())
        val task: Task<Void> = client.startSmsRetriever()
        task.addOnSuccessListener { aVoid ->
            Log.d("OTPReceived", "REceiver started")

        }
        task.addOnFailureListener { e -> }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (mySMSBroadcastReceiver != null) requireContext().unregisterReceiver(
                mySMSBroadcastReceiver
            )
        } catch (exception: Exception) {
            // do nothing.
        }
    }

    private fun identifyAndSetUserPropertiesOnMixpanel(userId: String) {
        AnalyticsApiImpl.setMixpanelUserID(userId)
        val acquisitionData = Prefs.getString(Constants.APPSFLYER_ACQUISITION_DATA)
        if (acquisitionData.isEmpty().not()) {
            val userProperties = JSONObject(acquisitionData)
            TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)
                ?.setMixPanelUserObjectOnce(JSONObject().put("acquisition_data", userProperties))
            Prefs.putBoolean(Constants.HAS_SET_ACQUISITION_DATA_ON_MIXPANEL,true)
        }else{
            Prefs.putBoolean(Constants.HAS_SET_ACQUISITION_DATA_ON_MIXPANEL,false)
        }
    }

    fun gotoPhoneNumberSignupPage() {
        clickDismiss = true

        try {
            lifecycleScope.launchWhenResumed {
                findNavController().popBackStack()
            }
        } catch (exception: Exception) {
            // do nothing. let the user use back button to go back.
        }
    }

    fun trackPageViewEventWithDismissReason() {
        val dismissReason =
            if (clickDismiss) "click_dismiss" else if (clickContinue) "click_continue" else ""
        val gcdDataReceived = Prefs.getBoolean(Constants.GCD_CALL_BACK_RECEIVED, false)
        val acquisitionData = Prefs.getString(Constants.APPSFLYER_ACQUISITION_DATA)

        val extraProperties = mutableMapOf<String, Any>().apply {
            put("auto_fill", autoFillOtp.toString())
            put("otp_error_count", userOnboardingViewModel.otpErrorCount.toString())
            put("otp_resend_count", userOnboardingViewModel.getOtpResendCountClick().toString())
            put("phone_number", "${args.countryCode}${args.phoneNumber}")
            put("dismiss_trigger", dismissReason)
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
            AnalyticsConstants.TRACK_VIEW_OTP_ONBOARDING_PAGE,
            extraProperties
        )
        clickDismiss = false
        clickContinue = false
        userOnboardingViewModel.resetOtpErrorCountParams()
    }
    
    fun trackClickContinue(){
        if(clickContinue) {
            val extraProperties = mutableMapOf<String, String>().apply {
                put("auto_fill", autoFillOtp.toString())
                put("timestamp", System.currentTimeMillis().toString())
                put("phone_number", "${args.countryCode}${args.phoneNumber}")
            }
            trackClickViewEvent(AnalyticsConstants.TRACK_CLICK_CONTINUE_OTP_NUMBER_SCREEN, extraProperties)
            
        }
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
        trackPageViewEvent(AnalyticsConstants.TRACK_OTP_ONBOARDING_PAGE, extraProperties)

    }

    fun trackReceivedOtpEvent() {
        val extraProperties = mutableMapOf<String, String>().apply {
            put("timestamp", System.currentTimeMillis().toString())
            pageViewTimeStamp?.let {
                put(
                    "received_duration",
                    (((System.currentTimeMillis() - it)).toDouble() / 1000).roundToInt().toString()
                )
            }
            put("phone_number", "${args.countryCode}${args.phoneNumber}")
        }
        trackClickViewEvent(AnalyticsConstants.TRACK_RECEIVE_OTP, extraProperties)
    }
    
    private fun trackClickResendOtp(){
        val extraProperties = mutableMapOf<String, String>().apply {
            put("timestamp", (System.currentTimeMillis()/1000).toString())
            pageViewTimeStamp?.let {
                put(
                    "resend_request_time",
                    (((System.currentTimeMillis() - it)).toDouble() / 1000).roundToInt().toString()
                )
            }
            put("phone_number", "${args.countryCode}${args.phoneNumber}")
            put("otp_resend_count", userOnboardingViewModel.getOtpResendCountClick().toString())
            
        }
        trackClickViewEvent(AnalyticsConstants.TRACK_CLICK_RESEND_OTP, extraProperties)
    }
    
    
    

    companion object {
        @JvmStatic
        fun newInstance() = EnterOtpFragment()
    }
}