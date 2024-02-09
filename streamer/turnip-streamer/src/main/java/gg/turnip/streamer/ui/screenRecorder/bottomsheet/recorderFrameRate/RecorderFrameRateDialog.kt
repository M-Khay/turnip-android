package gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderFrameRate

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.R
import gg.turnip.streamer.RecorderSharedViewModel
import gg.turnip.streamer.databinding.BottomsheetRecordFrameRateBinding

class RecorderFrameRateDialog  : BottomSheetDialogFragment() {

    val mBinding : BottomsheetRecordFrameRateBinding by viewBinding(BottomsheetRecordFrameRateBinding::bind)
    private val recorderSharedViewModel: RecorderSharedViewModel by activityViewModels()

    interface RecorderFrameRateViewModelContract {
        fun setSelectedFrameRate(quality: FrameRateModel)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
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
        showRecordingQualities(recorderSharedViewModel.getRecorderFrameRateList())

    }

    private fun showRecordingQualities(list: List<FrameRateModel>) {

        if (mBinding.rvFrameRate.adapter == null) {
            mBinding.rvFrameRate.layoutManager = LinearLayoutManager(
                requireContext()
            )
            mBinding.rvFrameRate.itemAnimator = null
            var positionToSelect = list.indexOf(recorderSharedViewModel.selectedFrameRate.value)

            if(positionToSelect==-1){
                positionToSelect = list.indexOf(recorderSharedViewModel.defaultFrameRate)
            }

            val recorderFrameRateAdapter =
                RecorderFrameRateAdapter(
                    list,
                    requireContext(),
                    recorderSharedViewModel.getSelectedFrameRate(),
                    positionToSelect
                ) {
                    recorderSharedViewModel.setSelectedFrameRate(it)
                    dismiss()
                }
            mBinding.rvFrameRate.adapter =
                recorderFrameRateAdapter

            mBinding.rvFrameRate.isNestedScrollingEnabled = true

        }

    }

}