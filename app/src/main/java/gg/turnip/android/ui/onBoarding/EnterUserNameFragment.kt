package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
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
        view.login_flow.text = TextUtil.getUnderLineText(
            requireContext(),
            R.string.existing_user_text,
            R.string.existing_user_underline_text
        )

        wireListener()

    }

    private fun wireListener() {
        enter_username_et.doAfterTextChanged {
            if((it?.length ?: 0) >= 2){
                continue_button.isEnabled = true
                userOnboardingViewModel.setEnteredProfileName(it.toString())
            }else{
                continue_button.isEnabled = false
                userOnboardingViewModel.setEnteredProfileName("")
            }
        }

        continue_button.setOnClickListener {
            if((enter_username_et.text?.length?:0)>=2){
                findNavController().navigate(R.id.action_enterUserNameFragment_to_enterUserHandleFragment)
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance() = EnterUserNameFragment()
    }
}