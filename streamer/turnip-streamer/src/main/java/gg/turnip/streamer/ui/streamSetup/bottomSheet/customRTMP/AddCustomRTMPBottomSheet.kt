package gg.turnip.streamer.ui.streamSetup.bottomSheet.customRTMP


import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.data.CustomRTMP
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerSetupFragment
import kotlinx.android.synthetic.main.bottomsheet_custom_rtmp.*

class AddCustomRTMPBottomSheet(val url : String?,val key : String?) : BottomSheetDialogFragment() {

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
            rtmp_url_value.setText(it)
        }
        key?.let {
            rtmp_key_value.setText(it)
        }

        rtmp_url_value.doOnTextChanged { text, start, before, count ->
            updateButtonState()
        }

        rtmp_key_value.doOnTextChanged { text, start, before, count ->
            updateButtonState()
        }

        add_link_button.setOnClickListener {
            (parentFragment as? StreamerSetupFragment)?.onCustomRTMPAdded(CustomRTMP(rtmp_url_value.text.toString(),rtmp_key_value.text.toString()))
            dismiss()
        }
    }

    private fun updateButtonState() {
        add_link_button.isEnabled = (rtmp_key_value.text.isNullOrEmpty() || rtmp_url_value.text.isNullOrEmpty()).not()
    }

    companion object {
        fun newInstance(url : String?,key : String?) : AddCustomRTMPBottomSheet {
            return AddCustomRTMPBottomSheet(url, key)
        }
    }

}