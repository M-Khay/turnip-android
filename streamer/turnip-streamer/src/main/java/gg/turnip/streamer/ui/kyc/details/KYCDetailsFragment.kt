package gg.turnip.streamer.ui.kyc.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.network.data.kyc.KYCData
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.kyc.KYCViewModel
import kotlinx.android.synthetic.main.fragment_kyc_details.*
import kotlinx.android.synthetic.main.fragment_kyc_details.back_icon
import kotlinx.android.synthetic.main.fragment_kyc_registration_form.*

class KYCDetailsFragment : BaseNavFragment() {

    private val viewModel: KYCViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kyc_details,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        back_icon.setOnClickListener {
            findNavController().popBackStack()
        }

        wireObservers()
        viewModel.fetchKYCDetails()
    }

    private fun wireObservers() {
        viewModel.fetchKYCDetails.observe(viewLifecycleOwner, Observer {
            when(it) {
                is Success -> {
                    populateResponse(it.data.data)
                }
                else -> {
                    //do nothing
                }
            }
        })
    }

    private fun populateResponse(data: KYCData) {
        value_dob.text = data.dob
        value_bank.text = data.bankAccount
        value_ifsc.text = data.ifsc
        value_name.text = data.accountName
        value_phone.text = data.phone
        value_pan.text = data.pan
    }
}