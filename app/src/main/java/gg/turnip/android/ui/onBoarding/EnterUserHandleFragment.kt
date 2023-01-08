package gg.turnip.android.ui.onBoarding

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.OnboardUserResponse
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.auth.util.AuthUtils
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_enter_user_handle.*
import kotlinx.android.synthetic.main.fragment_enter_user_name.view.*

class EnterUserHandleFragment : Fragment() {
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_enter_user_handle, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.login_flow.text = TextUtil.getUnderLineText(
            requireContext(),
            R.string.existing_user_text,
            R.string.existing_user_underline_text
        )
        wireListener()
        wireObserver()
    }

    private fun wireObserver() {
        userOnboardingViewModel.onboardUserResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<OnboardUserResponse> -> {
                    AuthUtils.saveAccessToken(it.data.data.accessToken)
                    AuthUtils.saveUserOnboardedState(it.data.data.onboarded)
                    startActivity(Intent(requireContext(), HomeActivity::class.java))
                    requireActivity().finish()
                }
            }
        }
    }

    private fun wireListener() {
        enter_handle_et.doAfterTextChanged {
            if ((it?.length ?: 0) >= 2) {
                continue_button.isEnabled = true
                userOnboardingViewModel.setEnteredProfileHandle(it.toString())
            } else {
                continue_button.isEnabled = false
                userOnboardingViewModel.setEnteredProfileHandle("")
            }
        }
        continue_button.setOnClickListener {
            userOnboardingViewModel.onboardUser(requireContext())
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            EnterUserHandleFragment()
    }
}