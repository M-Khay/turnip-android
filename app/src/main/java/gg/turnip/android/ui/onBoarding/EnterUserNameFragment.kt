package gg.turnip.android.ui.onBoarding

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.autofill.HintConstants
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentEnterUserNameBinding
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.OnboardingUtils
import java.lang.Float.min

class EnterUserNameFragment: BaseOnboardingFragment(R.layout.fragment_enter_user_name) {

    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    val mBinding : FragmentEnterUserNameBinding by viewBinding(
        FragmentEnterUserNameBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListener()
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
//                    OnboardingUtils.clearOnboardingUtils()
//                    findNavController().navigate(R.id.action_enterUserNameFragment_to_phoneNumberSignupFragment)
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        OnboardingUtils.getUserOnboardedNameOnlyOnce()?.let {
            if (it.isNotEmpty()) {
                mBinding.enterUsernameEt.setText(it)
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
            mBinding.enterUsernameEt.setText(it)
        }
        trackPageViewEvent(AnalyticsConstants.TRACK_PROFILE_NAME_ONBOARDING_PAGE)
    }


    override fun onResume() {
        super.onResume()
        mBinding.enterUsernameEt.setInputType(InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_VARIATION_PERSON_NAME)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mBinding.enterUsernameEt.setAutofillHints( HintConstants.AUTOFILL_HINT_PERSON_NAME_GIVEN)
        }
        updateEditTextViewSize()
    }

    override fun onStop() {
        super.onStop()
        val extraProperties = mutableMapOf<String,String>().apply {
            put("dismiss_trigger",getDismissTrigger())
        }
        trackPageViewEventDuration(AnalyticsConstants.TRACK_VIEW_PROFILE_NAME_ONBOARDING_PAGE, extraProperties = extraProperties)

    }

    private fun getDismissTrigger(): String {
        return dismissReason ?: if (requireActivity().lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED)) "hardware_back" else "dismiss_app"
    }

    private fun updateEditTextViewSize() {
        mBinding.enterUsernameTv.text = mBinding.enterUsernameEt.text.toString()
        var size = mBinding.enterUsernameTv.textSize
        size /= 3
        mBinding.enterUsernameEt.textSize = size
    }

    var dismissReason : String? =  null

    private fun wireListener() {
        mBinding.backButton.setOnClickListener {
            dismissReason = "dismiss_page"
            OnboardingUtils.clearOnboardingUtils()
            findNavController().navigate(R.id.action_enterUserNameFragment_to_phoneNumberSignupFragment)
        }
        mBinding.enterUsernameEt.doAfterTextChanged {
            if ((it?.length ?: 0) >= 2) {
                mBinding.continueButton.isEnabled = true
                userOnboardingViewModel.setEnteredProfileName(it.toString())
            } else {
                mBinding.continueButton.isEnabled = false
                userOnboardingViewModel.setEnteredProfileName("")
            }
        }
        mBinding.continueButton.setOnClickListener {
            dismissReason = "click_continue"
            OnboardingUtils.saveUserOnboardedName(mBinding.enterUsernameEt.text.toString())
            findNavController().navigate(R.id.action_enterUserNameFragment_to_genderSelection)
        }
        mBinding.enterUsernameEt.addTextChangedListener(textWatcher)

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
        val editWidth = mBinding.enterUsernameEt.width
        if (editWidth > 0) { // when the screen is opened, the width is zero
            var textWidth = mBinding.enterUsernameEt.paint.measureText(s, 0, s.length)
            if (textWidth > editWidth) {
                var fontSize = initialTextSize
                while (textWidth > editWidth && fontSize > 12) { // minFontSize=12
                    fontSize -= 1
                    mBinding.enterUsernameEt.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                    textWidth = mBinding.enterUsernameEt.paint.measureText(s, 0, s.length)
                }
                // As long the text grows, the font size decreases,
                // so here I'm increasing it to set the correct text s
            } else {
                var fontSize = mBinding.enterUsernameEt.textSize
                while (textWidth <= editWidth && fontSize < initialTextSize) {
                    fontSize = min(fontSize + 1, initialTextSize)
                    mBinding.enterUsernameEt.setTextSize(TypedValue.COMPLEX_UNIT_PX, fontSize)
                    textWidth = mBinding.enterUsernameEt.paint.measureText(s, 0, s.length)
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