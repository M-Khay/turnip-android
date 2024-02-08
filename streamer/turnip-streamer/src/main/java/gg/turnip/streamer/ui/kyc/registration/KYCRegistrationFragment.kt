package gg.turnip.streamer.ui.kyc.registration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.turnipstyle.UiUtil
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.databinding.FragmentKycRegistrationFormBinding
import gg.turnip.streamer.network.data.kyc.KYCMetaData
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.kyc.KYCViewModel
import gg.turnip.streamer.utils.Log
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEventListener


class KYCRegistrationFragment : BaseNavFragment() {

    private val viewModel: KYCViewModel by viewModels()
    val mBinding : FragmentKycRegistrationFormBinding by viewBinding(FragmentKycRegistrationFormBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initListeners()
        updateStepView(false)
        wireObservers()

    }

    private fun initListeners() {
        with(mBinding) {
            backIcon.setOnClickListener {
                findNavController().popBackStack()
            }

            nextButton.setOnClickListener {

                if (validatePersonalInfo(true)) {
                    submitContainer.visibility = View.VISIBLE
                    nextButton.visibility = View.GONE
                    personalDetailsView.visibility = View.GONE
                    mBinding.personalDetailsView.visibility = View.VISIBLE
                    updateStepView(true)
                }

            }

            submitContainer.setOnClickListener { _ ->
                if (validateBankInfo(true)) {
                    registerUserForKYC(
                        KYCMetaData(
                            mBinding.root.findViewById<TextInputEditText>(R.id.pan_value).text.toString(),
                            mBinding.root.findViewById<TextInputEditText>(R.id.name_value).text.toString(),
                            mBinding.root.findViewById<TextInputEditText>(R.id.phone_value).text.toString(),
                            mBinding.root.findViewById<TextInputEditText>(R.id.dob_value).text.toString(),
                            mBinding.root.findViewById<TextInputEditText>(R.id.acc_name_value).text.toString(),
                            mBinding.root.findViewById<TextInputEditText>(R.id.account_value).text.toString(),
                            mBinding.root.findViewById<TextInputEditText>(R.id.value_ifsc).text.toString()
                        )
                    )
                }

            }

            btnBack.setOnClickListener {
                submitContainer.visibility = View.GONE
                nextButton.visibility = View.VISIBLE

                personalDetailsView.visibility = View.VISIBLE
                mBinding.personalDetailsView.visibility = View.GONE

                updateStepView(false)
            }
        }
    }

    private fun wireObservers() {
        KeyboardVisibilityEvent.setEventListener(
            requireActivity(),
            viewLifecycleOwner,
            object : KeyboardVisibilityEventListener {
                override fun onVisibilityChanged(isOpen: Boolean) {
                    if (isOpen.not()) {
                        mBinding.bottomView.visibility = View.VISIBLE
                        mBinding.nextButton.isEnabled = validatePersonalInfo(true)
                        val isBankInfoValid = validateBankInfo(true)
                        mBinding.submit.isEnabled = isBankInfoValid
                        mBinding.submit.isSelected = isBankInfoValid
                    } else {
                        mBinding.bottomView.visibility = View.GONE
                    }
                }
            })

        viewModel.registrationResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<Any> -> {
                    mBinding.progressBar.visibility = View.GONE
                    onRegistrationSuccessful()
                }
                is Error -> {
                    mBinding.progressBar.visibility = View.GONE
                    Log.d(TAG, "kyc api failed")
                }
                is Loading -> {
                    mBinding.progressBar.visibility = View.VISIBLE
                    Log.d(TAG, "api loading")
                }
                else -> {
                    mBinding.progressBar.visibility = View.GONE
                }
            }
        })

        val dobValue = mBinding.root.findViewById<TextInputEditText>(R.id.dob_value)
        dobValue.doOnTextChanged { text, _, _, count ->
            if ((text?.length == 2 || text?.length ==5 ) && count > 0) {
                val newText = "$text/"
                dobValue.setText(newText)
                dobValue.setSelection(newText.length)
            }
        }
    }

    private fun onRegistrationSuccessful() {
        mBinding.successView.visibility = View.VISIBLE
        mBinding.successView.findViewById<TextView>(R.id.ok_button).setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun registerUserForKYC(meta: KYCMetaData) {
        viewModel.registerUserForKYC(meta)
    }

    private fun validateBankInfo(showError: Boolean): Boolean {
        val accountValue = mBinding.root.findViewById<TextInputEditText>(R.id.account_value)
        val accountValueRe = mBinding.root.findViewById<TextInputEditText>(R.id.account_value_re)
        val valueIfsc = mBinding.root.findViewById<TextInputEditText>(R.id.value_ifsc)

        return UiUtil.editTextMinLengthValidation(
            mBinding.root.findViewById<TextInputEditText>(R.id.acc_name_value),
            4,
            showError,
            getString(R.string.name_pan_4_digit_error)
        ) && UiUtil.editTextMinLengthValidation(accountValue, 8, showError,getString(R.string.account_8_digit_error))
                && UiUtil.editTextEmptyValidation(
            accountValueRe,
            showError
        ) && UiUtil.editTextIFSCValidation(valueIfsc, showError,requireContext())
                && UiUtil.editTextMatchValidation(
            accountValue.text.toString(),
            accountValueRe,
            showError,
            getString(R.string.account_number_not_match)
        )
    }

    private fun validatePersonalInfo(showError: Boolean): Boolean {
        val panValue = mBinding.root.findViewById<TextInputEditText>(R.id.pan_value)
        val nameValue = mBinding.root.findViewById<TextInputEditText>(R.id.name_value)
        val phoneValue = mBinding.root.findViewById<TextInputEditText>(R.id.phone_value)
        val dobValue = mBinding.root.findViewById<TextInputEditText>(R.id.dob_value)

        return UiUtil.editTextPanCardValidation(
            panValue,
            showError,
            requireContext()
        ) && UiUtil.editTextMinLengthValidation(nameValue, 4, showError,getString(R.string.name_pan_4_digit_error))
                && UiUtil.editTextMinLengthValidation(
            phoneValue,
            10,
            showError,
            getString(R.string.phone_10_digit_error)
        ) && UiUtil.editTextMinAgeValidation(dobValue, 18, "dd/MM/yyyy", showError,getString(R.string.age_18_error))
    }

    private fun updateStepView(isAccountView: Boolean) {
        mBinding.infoStep.isActivated = !isAccountView
        mBinding.step1.isSelected = !isAccountView
        mBinding.presonalInfoText.isSelected = !isAccountView

        mBinding.iconAccountStep.isActivated = isAccountView
        mBinding.step2.isSelected = isAccountView
        mBinding.accountInfo.isSelected = isAccountView

    }


    companion object {
        const val TAG = "KYCRegistrationFragment"
    }
}