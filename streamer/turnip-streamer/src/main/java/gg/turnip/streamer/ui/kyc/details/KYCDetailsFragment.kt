package gg.turnip.streamer.ui.kyc.details

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import com.google.gson.Gson
import com.turnipstyle.UiUtil
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.databinding.FragmentKycDetailsBinding
import gg.turnip.streamer.ui.streamSetup.gameSelect.KYCInfo
import gg.turnip.streamer.utils.Constants

class KYCDetailsFragment : BaseNavFragment(R.layout.fragment_kyc_details) {

    val mBinding : FragmentKycDetailsBinding by viewBinding(FragmentKycDetailsBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_kyc_details,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.backIcon.setOnClickListener {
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
            with(mBinding) {
                val data: KYCInfo = Gson().fromJson(kycData, KYCInfo::class.java)
                valueDob.text =
                    UiUtil.changeDateFormat(data.dob.substring(0, 10), "yyyy-MM-dd", "dd/MM/yyyy")
                valueBank.text = data.bankAccount
                valueIfsc.text = data.ifsc
                valueName.text = data.name
                valuePhone.text = data.phone
                valuePan.text = data.pan
            }
        } catch (e : Exception) {
            Log.e(TAG, "populateResponse: ",e)
        }
    }

    companion object {
        const val TAG = "KYCDetailsFragment"
    }

}