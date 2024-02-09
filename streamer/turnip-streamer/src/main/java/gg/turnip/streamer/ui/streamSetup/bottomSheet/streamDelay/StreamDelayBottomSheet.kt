package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.BottomsheetStreamDelayBinding
import gg.turnip.streamer.utils.Constants

class StreamDelayBottomSheet: BottomSheetDialogFragment() {

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    val mBinding : BottomsheetStreamDelayBinding by viewBinding(BottomsheetStreamDelayBinding::bind)


    interface StreamDelayViewModelContract {
        fun setSelectedStreamDelay(quality: StreamDelayModel)
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetAboveKeyboard)
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        /**[
         * {"quality": "240p","network_req":"afaddf" ,"recommended":false}
         * ]
         * */
        showStreamDelayOptions(sharedViewModel.getStreamDelayListOptions())

    }

    private fun showStreamDelayOptions(list: List<StreamDelayModel>) {

        with(mBinding) {
            if (rvStreamDelay.adapter == null) {
                rvStreamDelay.layoutManager = LinearLayoutManager(
                    requireContext()
                )
                rvStreamDelay.itemAnimator = null
                var positionToSelect = list.indexOf(sharedViewModel.selectedStreamDelay.value)

                val streamDelayAdapter =
                    StreamDelayAdapter(
                        list,
                        requireContext(),
                        sharedViewModel.getSelectedStreamDelay(),
                        positionToSelect
                    ) {
                        sharedViewModel.setSelectedStreamDelay(it)
                        dismiss()
                    }
                rvStreamDelay.adapter =
                    streamDelayAdapter

                rvStreamDelay.isNestedScrollingEnabled = true

            }
        }

    }


    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        AnalyticsApiImpl.track(
            requireContext(),
            Constants.TRACK_CLOSE_STREAM_QUALITY_BOTTOMSHEET
        )
    }
}