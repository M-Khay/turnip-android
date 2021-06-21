package gg.turnip.streamer.ui.kyc.registration

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.doOnTextChanged
import androidx.databinding.adapters.TextViewBindingAdapter
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.turnipstyle.UiUtil
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.network.data.kyc.KYCMetaData
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.kyc.KYCViewModel
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_kyc_registration_form.*
import kotlinx.android.synthetic.main.view_form_kyc_bank_details.*
import kotlinx.android.synthetic.main.view_form_kyc_personal_details.*
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener


class KYCRegistrationFragment : BaseNavFragment() {

    private val viewModel: KYCViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kyc_registration_form, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initListeners()
        updateStepView(false)
        wireObservers()

    }

    private fun initListeners() {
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
            if (validateBankInfo(true)) {
                registerUserForKYC(
                    KYCMetaData(
                        pan_value.text.toString(),
                        name_value.text.toString(),
                        phone_value.text.toString(),
                        dob_value.text.toString(),
                        acc_name_value.text.toString(),
                        account_value.text.toString(),
                        value_ifsc.text.toString()
                    )
                )
            }

        }

        btnBack.setOnClickListener {
            submit_container.visibility = View.GONE
            next_button.visibility = View.VISIBLE

            personal_details_view.visibility = View.VISIBLE
            bank_details_view.visibility = View.GONE

            updateStepView(false)

        }
    }

    private fun wireObservers() {
        KeyboardVisibilityEvent.setEventListener(
            requireActivity(),
            viewLifecycleOwner,
            object : KeyboardVisibilityEventListener {
                override fun onVisibilityChanged(isOpen: Boolean) {
                    if (isOpen.not()) {
                        bottom_view.visibility = View.VISIBLE
                        next_button.isEnabled = validatePersonalInfo(true)
                        val isBankInfoValid = validateBankInfo(true)
                        submit.isEnabled = isBankInfoValid
                        submit.isSelected = isBankInfoValid
                    } else {
                        bottom_view.visibility = View.GONE
                    }
                }
            })

        viewModel.registrationResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<Any> -> {
                    progress_bar.visibility = View.GONE
                    onRegistrationSuccessful()
                }
                is Error -> {
                    progress_bar.visibility = View.GONE
                    Log.d(TAG, "kyc api failed")
                }
                is Loading -> {
                    progress_bar.visibility = View.VISIBLE
                    Log.d(TAG, "api loading")
                }
                else -> {
                    progress_bar.visibility = View.GONE
                }
            }
        })

        dob_value.doOnTextChanged { text, _, _, count ->
            if ((text?.length == 2 || text?.length ==5 ) && count > 0) {
                val newText = "$text/"
                dob_value.setText(newText)
                dob_value.setSelection(newText.length)
            }
        }
    }

    private fun onRegistrationSuccessful() {
        success_view.visibility = View.VISIBLE
        success_view.findViewById<TextView>(R.id.ok_button).setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun registerUserForKYC(meta: KYCMetaData) {
        viewModel.registerUserForKYC(meta)
    }

    private fun validateBankInfo(showError: Boolean): Boolean {
        return UiUtil.editTextMinLengthValidation(
            acc_name_value,
            4,
            showError,
            getString(R.string.name_pan_4_digit_error)
        ) && UiUtil.editTextMinLengthValidation(account_value, 8, showError,getString(R.string.account_8_digit_error))
                && UiUtil.editTextEmptyValidation(
            account_value_re,
            showError
        ) && UiUtil.editTextIFSCValidation(value_ifsc, showError,requireContext())
                && UiUtil.editTextMatchValidation(
            account_value.text.toString(),
            account_value_re,
            showError,
            getString(R.string.account_number_not_match)
        )
    }

    private fun validatePersonalInfo(showError: Boolean): Boolean {
        return UiUtil.editTextPanCardValidation(
            pan_value,
            showError,
            requireContext()
        ) && UiUtil.editTextMinLengthValidation(name_value, 4, showError,getString(R.string.name_pan_4_digit_error))
                && UiUtil.editTextMinLengthValidation(
            phone_value,
            10,
            showError,
            getString(R.string.phone_10_digit_error)
        ) && UiUtil.editTextMinAgeValidation(dob_value, 18, "dd/MM/yyyy", showError,getString(R.string.age_18_error))
    }

    private fun updateStepView(isAccountView: Boolean) {
        info_step.isActivated = !isAccountView
        step_1.isSelected = !isAccountView
        presonal_info_text.isSelected = !isAccountView

        icon_account_step.isActivated = isAccountView
        step2.isSelected = isAccountView
        account_info.isSelected = isAccountView

    }


    companion object {
        const val TAG = "KYCRegistrationFragment"
    }
}