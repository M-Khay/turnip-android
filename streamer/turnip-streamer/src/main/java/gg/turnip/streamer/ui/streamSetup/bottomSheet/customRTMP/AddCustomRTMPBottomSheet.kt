package gg.turnip.streamer.ui.streamSetup.bottomSheet.customRTMP


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.R
import gg.turnip.streamer.data.CustomRTMP
import gg.turnip.streamer.databinding.BottomsheetCustomRtmpBinding
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerSetupFragment

class AddCustomRTMPBottomSheet(val url : String?,val key : String?) : BottomSheetDialogFragment() {

    val mBinding : BottomsheetCustomRtmpBinding by viewBinding(BottomsheetCustomRtmpBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetAboveKeyboard)
    }

    constructor() : this(null,null)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_custom_rtmp,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        url?.let {
            mBinding.rtmpUrlValue.setText(it)
        }
        key?.let {
            mBinding.rtmpKeyValue.setText(it)
        }

        mBinding.rtmpUrlValue.doOnTextChanged { text, start, before, count ->
            updateButtonState()
        }

        mBinding.rtmpKeyValue.doOnTextChanged { text, start, before, count ->
            updateButtonState()
        }

        mBinding.addLinkButton.setOnClickListener {
            (parentFragment as? StreamerSetupFragment)?.onCustomRTMPAdded(CustomRTMP(mBinding.rtmpUrlValue.text.toString(),mBinding.rtmpKeyValue.text.toString()))
            dismiss()
        }
    }

    private fun updateButtonState() {
        mBinding.addLinkButton.isEnabled = (mBinding.rtmpKeyValue.text.isNullOrEmpty() || mBinding.rtmpUrlValue.text.isNullOrEmpty()).not()
    }

    companion object {
        fun newInstance(url : String?,key : String?) : AddCustomRTMPBottomSheet {
            return AddCustomRTMPBottomSheet(url, key)
        }
    }

}