package gg.turnip.streamer.ui.kyc.registration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.turnipstyle.UiUtil
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.kyc.KYCViewModel
import kotlinx.android.synthetic.main.fragment_kyc_registration_form.*
import kotlinx.android.synthetic.main.view_form_kyc_personal_details.*
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener


class KYCRegistrationFragment : BaseNavFragment() {

    private val viewModel: KYCViewModel by viewModels(ownerProducer = { requireParentFragment() })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kyc_registration_form, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        back_icon.setOnClickListener {
            findNavController().popBackStack()
        }

        next_button.setOnClickListener {

            if (validatePersonalInfo(true)) {

                submit_container.visibility = View.VISIBLE
                next_button.visibility = View.GONE
                personal_details_view.visibility = View.GONE
                bank_details_view.visibility = View.VISIBLE

                updateStepView(true)
            }

        }

        submit_container.setOnClickListener {

        }

        btnBack.setOnClickListener {
            submit_container.visibility = View.GONE
            next_button.visibility = View.VISIBLE

            personal_details_view.visibility = View.VISIBLE
            bank_details_view.visibility = View.GONE

            updateStepView(false)

        }
        updateStepView(false)


        KeyboardVisibilityEvent.setEventListener(
            requireActivity(),
            viewLifecycleOwner,
            object : KeyboardVisibilityEventListener {
                override fun onVisibilityChanged(isOpen: Boolean) {
                    if (isOpen.not()) {
                        next_button.isEnabled = validatePersonalInfo(false)
                    }
                }
            })

    }

    private fun validatePersonalInfo(showError: Boolean): Boolean {
        return UiUtil.editTextMinLengthValidation(
            pan_value,
            10,
            showError
        ) && UiUtil.editTextEmptyValidation(name_value, showError)
                && UiUtil.editTextMinLengthValidation(
            phone_value,
            10,
            showError
        ) && UiUtil.editTextMinAgeValidation(dob_value, 18, "dd/MM/yyyy", showError)
    }

    private fun updateStepView(isAccountView: Boolean) {
        info_step.isActivated = !isAccountView
        step_1.isSelected = !isAccountView
        presonal_info_text.isSelected = !isAccountView

        icon_account_step.isActivated = isAccountView
        step2.isSelected = isAccountView
        account_info.isSelected = isAccountView

    }

    override fun onDestroy() {
        super.onDestroy()
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }


    companion object {
        const val TAG = "KYCRegistrationFragment"
    }
}