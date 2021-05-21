package gg.turnip.streamer.ui.kyc.details

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.google.gson.Gson
import com.turnipstyle.UiUtil
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.network.data.kyc.KYCData
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.ui.kyc.KYCViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.KYCInfo
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_kyc_details.*
import kotlinx.android.synthetic.main.fragment_kyc_details.back_icon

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

        val details = Prefs.getString(Constants.KYC_DETAILS,"")
        if (details.isNullOrEmpty()) {
            Toast.makeText(context,getString(com.example.turnip_app_style.R.string.something_went_wrong),Toast.LENGTH_SHORT).show()
        } else {
            populateResponse(details)
        }


    }


    private fun populateResponse(kycData: String) {
        try {
            val data : KYCInfo = Gson().fromJson(kycData,KYCInfo::class.java)
            value_dob.text = UiUtil.changeDateFormat(data.dob.substring(0,10),"yyyy-dd-MM","dd/MM/yyyy")
            value_bank.text = data.bankAccount
            value_ifsc.text = data.ifsc
            value_name.text = data.name
            value_phone.text = data.phone
            value_pan.text = data.pan
        } catch (e : Exception) {
            Log.e(TAG, "populateResponse: ",e)
        }
    }

    companion object {
        const val TAG = "KYCDetailsFragment"
    }

}