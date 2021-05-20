package gg.turnip.streamer.ui.kyc.registration

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.kyc.KYCViewModel
import kotlinx.android.synthetic.main.fragment_kyc_registration_form.*

class KYCRegistrationFragment : BaseNavFragment() {

    private val viewModel: KYCViewModel by viewModels(ownerProducer = {requireParentFragment()})

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kyc_registration_form,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        back_icon.setOnClickListener {
            findNavController().popBackStack()
        }

        next_button.setOnClickListener {
            submit_container.visibility = View.VISIBLE
            next_button.visibility = View.GONE

            personal_details_view.visibility = View.GONE
            bank_details_view.visibility = View.VISIBLE

            updateStepView(true)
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
    }

    private fun updateStepView(isAccountView: Boolean) {
        info_step.isActivated = !isAccountView
        step_1.isSelected =  !isAccountView
        presonal_info_text.isSelected = !isAccountView

        icon_account_step.isActivated = isAccountView
        step2.isSelected = isAccountView
        account_info.isSelected = isAccountView

    }
}