package gg.turnip.android.ui.onBoarding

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
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.*
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_enter_otp.*
import kotlinx.android.synthetic.main.fragment_enter_otp.view.*

class EnterOtpFragment : Fragment() {

    val args: EnterOtpFragmentArgs by navArgs()
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private var countDownTimer: CountDownTimer? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_enter_otp, container, false)
    }

    fun wireListener() {
        continue_button.setOnClickListener {
            userOnboardingViewModel.verifyOtp(
                VerifyOtpRequest(
                    args.phoneNumber,
                    userOnboardingViewModel.enteredOtpValue.toInt()
                ), requireContext()
            )
        }

        resend_otp.setOnClickListener {
            resend_otp.isEnabled  = false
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
        userOnboardingViewModel.requestOtp(
            OtpRequest(args.phoneNumber, args.countryCode),
            requireContext()
        )

        configOtpEditText(
            view.opt_1,
            view.opt_2,
            view.opt_3,
            view.opt_4
        )
        enter_otp_sub_title.text =
            requireContext().getString(R.string.enter_otp_sub_title, args.phoneNumber)
        resend_otp.text = requireContext().getString(R.string.enter_otp_sub_title, 30.toString())
    }

    private fun wireObserver() {
        userOnboardingViewModel.verifyOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<VerifyOtpResponse> -> {
                    if(it.data!=null) {
                        when (it.data.data.error) {
                            OTPResponseCode.INCORRECT_OTP.errorCode -> {
                                incorrect_otp_tv.visibility = View.VISIBLE
                            }
                            else -> {
                                AuthUtils.saveAccessToken(it.data.data.accessToken)
                                userOnboardingViewModel._verifyOtpResponse.value = null
                                findNavController().navigate(R.id.action_enterOtpFragment_to_enterUserNameFragment)

                            }
                        }
                    }

                }

            }

        }

        userOnboardingViewModel.generateOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<GenerateOtpResponse> -> {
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
                            resend_otp?.text = TextUtil.getUnderLineText(
                                requireContext(),
                                R.string.didnt_receive_otp,
                                R.string.didnt_receive_otp_send_again
                            )
                        }
                    }.start()
                }
            }

        }
        userOnboardingViewModel.resendOtpResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResendOtpResponse> -> {
                    countDownTimer = object :
                        CountDownTimer(
                            30000,
                            1000
                        ) {
                        override fun onTick(duration: Long) {
                            resend_otp.isEnabled = false
                            val Ssec = duration / 1000 % 60
                            resend_otp.text = requireContext().getString(
                                R.string.didnt_receive_otp_timer,
                                Ssec.toString()
                            )
                        }

                        override fun onFinish() {
                            resend_otp.isEnabled = true
                            resend_otp.text = TextUtil.getUnderLineText(
                                requireContext(),
                                R.string.didnt_receive_otp,
                                R.string.didnt_receive_otp_send_again
                            )
                        }
                    }.start()
                }
            }

        }

    }

    private class GenericKeyEvent(
        private val currentView: EditText,
        private val previousView: EditText?
    ) : View.OnKeyListener {
        override fun onKey(v: View?, keyCode: Int, event: KeyEvent): Boolean {
            if (event.action === KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DEL && currentView.text.toString()
                    .isEmpty()
            ) {
                previousView?.requestFocus()
                return true
            }
            return false
        }
    }

    fun configOtpEditText(vararg etList: EditText) {
        val afterTextChanged = { index: Int, e: Editable? ->
            incorrect_otp_tv.visibility = View.GONE

            val text = e.toString()
            val currentView = etList[index]
            val nextView = if (index == etList.size - 1) null else etList[index + 1]

            if (nextView != null && text.length == 1) {
                nextView.requestFocus()
            }
            if (text.length > 1) {
                currentView?.setText(text[text.length - 1].toString())
                currentView?.setSelection(1)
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
                userOnboardingViewModel.setEnteredOtpValue(enteredOtpVale.toString())
            }
            false
        }
        etList.forEachIndexed { index, editText ->
            editText.doAfterTextChanged { afterTextChanged(index, it) }
        }
    }


    companion object {
        @JvmStatic
        fun newInstance() = EnterOtpFragment()
    }
}