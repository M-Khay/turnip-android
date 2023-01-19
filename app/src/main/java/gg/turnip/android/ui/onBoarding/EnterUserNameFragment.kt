package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.util.OnboardingUtils
import kotlinx.android.synthetic.main.fragment_enter_user_name.*
import kotlinx.android.synthetic.main.fragment_enter_user_name.view.*

class EnterUserNameFragment : Fragment() {
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_enter_user_name, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListener()
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    OnboardingUtils.clearOnboardingUtils()
                    findNavController().navigate(R.id.action_enterUserNameFragment_to_phoneNumberSignupFragment)
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        OnboardingUtils.getUserOnboardedNameOnlyOnce()?.let {
            if (it.isNotEmpty()) {
                enter_username_et.setText(it)
                userOnboardingViewModel.setEnteredProfileName(it)
                findNavController().navigate(R.id.action_enterUserNameFragment_to_enterUserHandleFragment)
            }
        }
        OnboardingUtils.getUserOnboardedName()?.let {
            enter_username_et.setText(it)
        }
        view.login_flow.text = TextUtil.getUnderLinedText(
            requireContext(),
            R.string.existing_user_text,
            R.string.existing_user_underline_text
        )
        enter_username_et.setInputType(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
    }

    private fun wireListener() {
        login_flow.setOnClickListener {
            initiateLogin(true)
        }
        back_button.setOnClickListener {
            OnboardingUtils.clearOnboardingUtils()
            findNavController().navigate(R.id.action_enterUserNameFragment_to_phoneNumberSignupFragment)
        }
        enter_username_et.doAfterTextChanged {
            if ((it?.length ?: 0) >= 2) {
                continue_button.isEnabled = true
                userOnboardingViewModel.setEnteredProfileName(it.toString())
            } else {
                continue_button.isEnabled = false
                userOnboardingViewModel.setEnteredProfileName("")
            }
        }
        continue_button.setOnClickListener {
                OnboardingUtils.saveUserOnboardedName(enter_username_et.text.toString())
                findNavController().navigate(R.id.action_enterUserNameFragment_to_enterUserHandleFragment)
        }
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }
    companion object {
        @JvmStatic
        fun newInstance() = EnterUserNameFragment()
    }
}