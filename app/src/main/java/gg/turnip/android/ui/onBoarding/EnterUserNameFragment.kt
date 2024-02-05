package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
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
import kotlinx.android.synthetic.main.fragment_enter_user_name.back_button
import kotlinx.android.synthetic.main.fragment_enter_user_name.continue_button
import kotlinx.android.synthetic.main.fragment_enter_user_name.enter_username_et
import kotlinx.android.synthetic.main.fragment_enter_user_name.enter_username_tv
import kotlinx.android.synthetic.main.fragment_enter_user_name.login_flow
import kotlinx.android.synthetic.main.fragment_enter_user_name.view.login_flow
import java.lang.Float.min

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
                if (OnboardingUtils.isGenderUpdated().isNotEmpty()) {
                    findNavController().navigate(R.id.action_enterUserNameFragment_to_genderSelection)
                    findNavController().navigate(R.id.action_genderSelection_to_addProfilePictureFragment)
                } else {
                    findNavController().navigate(R.id.action_enterUserNameFragment_to_genderSelection)
                }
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
    }

    override fun onResume() {
        super.onResume()
        enter_username_et.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
        updateEditTextViewSize()
    }

    private fun updateEditTextViewSize() {
        enter_username_tv.text = enter_username_et?.text.toString()
        var size = enter_username_tv.textSize
        size /= 3
        enter_username_et.textSize = size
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
                findNavController().navigate(R.id.action_enterUserNameFragment_to_genderSelection)
        }
//
        enter_username_et.addTextChangedListener(textWatcher)

    }

    private val textWatcher: TextWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
        }
        override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
          updateEditTextViewSize()
        }

        override fun afterTextChanged(s: Editable?) {
        }
    }

    private val initialTextSize: Float by lazy {
        resources.getDimensionPixelSize(R.dimen.default_text_size).toFloat()
    }

    private fun updateTextSize(s: CharSequence) {
        // Auto resizing text
        val editWidth = enter_username_et.width
        if (editWidth > 0) { // when the screen is opened, the width is zero
            var textWidth = enter_username_et.paint.measureText(s, 0, s.length)
            if (textWidth > editWidth) {
                var fontSize = initialTextSize
                while (textWidth > editWidth && fontSize > 12) { // minFontSize=12
                    fontSize -= 1
                    enter_username_et.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                    textWidth = enter_username_et.paint.measureText(s, 0, s.length)
                }
                // As long the text grows, the font size decreases,
                // so here I'm increasing it to set the correct text s
            } else {
                var fontSize = enter_username_et.textSize
                while (textWidth <= editWidth && fontSize < initialTextSize) {
                    fontSize = min(fontSize + 1, initialTextSize)
                    enter_username_et.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                    textWidth = enter_username_et.paint.measureText(s, 0, s.length)
                }
            }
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