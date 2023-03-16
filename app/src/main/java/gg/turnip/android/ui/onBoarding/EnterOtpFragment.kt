package gg.turnip.android.ui.onBoarding

import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels

import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.auth.api.phone.SmsRetrieverClient
import com.google.android.gms.tasks.Task
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.broadcastReceiver.MySMSBroadcastReceiver
import gg.turnip.android.broadcastReceiver.MySMSBroadcastReceiver.OTPReceiveListener
import gg.turnip.android.network.data.onboarding.*
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.dialogbox.OTPErrorStateDialog
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_enter_otp.*
import kotlinx.android.synthetic.main.fragment_enter_otp.view.*


class EnterOtpFragment : Fragment() {

    val args: EnterOtpFragmentArgs by navArgs()
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private var countDownTimer: CountDownTimer? = null
    val mySMSBroadcastReceiver = MySMSBroadcastReceiver();

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_enter_otp, container, false)
    }

    fun wireListener() {
        back_button.setOnClickListener {
            gotoPhoneNumberSignupPage()
        }
        continue_button.setOnClickListener {
            userOnboardingViewModel.verifyOtp(
                VerifyOtpRequest(

                    args.countryCode,
                    args.phoneNumber,
                    userOnboardingViewModel.enteredOtpValue.toInt()
                ), requireContext()
            )

//            OTPErrorStateDialogFragment().show(childFragmentManager,"OtpErrorStateDialogFragment")
//            OTPErrorStateDialog(requireContext()).showDialog("",OTPErrorResponseCode.OTP_EXPIRED)
        }

        resend_otp.setOnClickListener {
            resend_otp.isEnabled = false
            userOnboardingViewModel.resentOptRequest(
                OtpRequest(args.phoneNumber, args.countryCode),
                requireContext()
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.opt_2.setOnKeyListener(GenericKeyEvent(view.opt_2, view.opt_1))
        view.opt_3.setOnKeyListener(GenericKeyEvent(view.opt_3, view.opt_2))
        view.opt_4.setOnKeyListener(GenericKeyEvent(view.opt_4, view.opt_3))
        wireListener()
        wireObserver()

        configOtpEditText(
            view.opt_1,
            view.opt_2,
            view.opt_3,
            view.opt_4
        )
        enter_otp_number.text = "+${args.countryCode}${args.phoneNumber}"
        incorrect_otp_tv.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        view?.opt_1?.requestFocus()
        view?.opt_1?.isSelected = true
        startSMSRetrieverClient() // Already implemented above.
        requireContext().registerReceiver(
            mySMSBroadcastReceiver,
            IntentFilter(SmsRetriever.SMS_RETRIEVED_ACTION)
        )
        mySMSBroadcastReceiver.init(object : OTPReceiveListener {
            override fun onOTPReceived(otp: String?) {
                view?.opt_1?.setText(otp)
            }

            override fun onOTPTimeOut() {}
        })
        userOnboardingViewModel.requestOtp(
            OtpRequest(args.phoneNumber, args.countryCode),
            requireContext()
        )

    }

    private fun wireObserver() {
        userOnboardingViewModel.verifyOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<VerifyOtpResponse> -> {
                    incorrect_otp_tv.visibility = View.GONE
                    if (it.data != null) {
                        when (it.data.data.error) {
                            OTPErrorResponseCode.INCORRECT_OTP.errorCode -> {
                                incorrect_otp_tv.visibility = View.VISIBLE
                                clearOtpFields()
                            }
                            OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED.errorCode -> {
                                OTPErrorStateDialog(requireContext()).showDialog(

                                    args.countryCode+args.phoneNumber,
                                    OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED,
                                    object : OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                        override fun onOkayButtonClicked() {
                                                        gotoPhoneNumberSignupPage()
                                        }
                                    })
                            }
                            else -> {
                                if (it.data.data.verified) {
                                    AuthUtils.saveAccessToken(it.data.data.accessToken)
                                    OnboardingUtils.saveHasVerifiedPhoneNumber()
                                    if (it.data.data.user.onboarded) {
                                        OnboardingUtils.saveUserOnboardedState(it.data.data.user.onboarded)
                                        startActivity(HomeActivity.getIntent(requireActivity()))
                                        requireActivity().finish()
                                    } else {
                                        OnboardingUtils.saveUserOnboardedState(it.data.data.user.onboarded)
                                        findNavController().navigate(R.id.action_enterOtpFragment_to_enterUserNameFragment)
                                    }
                                }
                            }
                        }
                        userOnboardingViewModel._verifyOtpResponse.value = null
                    }
                    userOnboardingViewModel.verifyingOtp = false
                }
                is Loading -> {
                    userOnboardingViewModel.verifyingOtp = true
                }
                is Failed -> {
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
                            countDownTimer = object :
                                CountDownTimer(
                                    30000,
                                    1000
                                ) {
                                override fun onTick(duration: Long) {
                                    resend_otp?.isEnabled = false
                                    val Ssec = duration / 1000 % 60
                                    resend_otp?.text = requireContext().getString(
                                        R.string.didnt_receive_otp_timer,
                                        Ssec.toString()
                                    )
                                }

                                override fun onFinish() {
                                    resend_otp?.isEnabled = true
                                    resend_otp?.text = TextUtil.getUnderLinedText(
                                        requireContext(),
                                        R.string.didnt_receive_otp,
                                        R.string.didnt_receive_otp_send_again
                                    )
                                }
                            }.start()
                        } else {
                            when (it.data.error) {
                                OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED.errorCode -> {
                                    OTPErrorStateDialog(requireContext()).showDialog(

                                        args.countryCode+args.phoneNumber,
                                        OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED,
                                        object : OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                            override fun onOkayButtonClicked() {
                                                            gotoPhoneNumberSignupPage()
                                            }
                                        })

                                }
                                else -> {
                                    OTPErrorStateDialog(requireContext()).showDialog(

                                        args.countryCode+args.phoneNumber,
                                        OTPErrorResponseCode.OTP_NOT_GENERATED,
                                        object : OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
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

                    OTPErrorStateDialog(requireContext()).showDialog(
                        args.countryCode+args.phoneNumber,
                        OTPErrorResponseCode.OTP_NOT_GENERATED, object : OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                        override fun onOkayButtonClicked() {
                                        gotoPhoneNumberSignupPage()
                        }
                    })
                }
            }

        }
        userOnboardingViewModel.resendOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<ResendOtpResponse>> -> {
                    val data = it.data.getContentIfNotHandled()
                    data?.let {
                        if (it.data.sent) {
                            countDownTimer = object :
                                CountDownTimer(
                                    30000,
                                    1000
                                ) {
                                override fun onTick(duration: Long) {
                                    resend_otp?.isEnabled = false
                                    val Ssec = duration / 1000 % 60
                                    resend_otp?.text = requireContext().getString(
                                        R.string.didnt_receive_otp_timer,
                                        Ssec.toString()
                                    )
                                }

                                override fun onFinish() {
                                    resend_otp?.isEnabled = true
                                    resend_otp?.text = TextUtil.getUnderLinedText(
                                        requireContext(),
                                        R.string.didnt_receive_otp,
                                        R.string.didnt_receive_otp_send_again
                                    )
                                }
                            }.start()
                        } else {

                            OTPErrorStateDialog(requireContext()).showDialog(
                                args.countryCode+args.phoneNumber,
                                OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED, object : OTPErrorStateDialog.OTPErrorBoxPositiveButtonListener {
                                override fun onOkayButtonClicked() {
                                                gotoPhoneNumberSignupPage()
                                }
                            })
                        }
                    }
                }
            }
        }
    }

    private fun clearOtpFields() {
        view?.opt_4?.setText("")
        view?.opt_3?.setText("")
        view?.opt_2?.setText("")
        view?.opt_1?.setText("")
         view?.opt_4?.isSelected = false
        view?.opt_3?.isSelected = false
        view?.opt_2?.isSelected = false
        view?.opt_1?.isSelected = true
        view?.opt_1?.requestFocus()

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
                incorrect_otp_tv.visibility = View.GONE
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
                    continue_button.isEnabled = false
                    isAnyTextFieldEmpty = true
                } else if (isAnyTextFieldEmpty.not()) {
                    continue_button.isEnabled = true
                }
            }

            if (continue_button.isEnabled) {

                try {
                    userOnboardingViewModel.setEnteredOtpValue(enteredOtpVale.toString())
                    userOnboardingViewModel.verifyOtp(
                        VerifyOtpRequest(
                            args.countryCode,
                            args.phoneNumber,
                            userOnboardingViewModel.enteredOtpValue.toInt()
                        ), requireContext()
                    )

                }catch (exception : Exception ){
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
        }catch (exception:Exception){
            // do nothing.
        }
    }
    fun gotoPhoneNumberSignupPage(){
        try {
            lifecycleScope.launchWhenResumed {
                findNavController().popBackStack()
            }
        }catch (exception:Exception){
            // do nothing. let the user use back button to go back.
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() = EnterOtpFragment()
    }
}