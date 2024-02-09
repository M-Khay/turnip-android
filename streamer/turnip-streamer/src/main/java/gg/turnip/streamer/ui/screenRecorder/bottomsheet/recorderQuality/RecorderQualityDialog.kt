package gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderQuality

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.RecorderSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel

class RecorderQualityDialog  : BottomSheetDialogFragment() {

    private val recorderSharedViewModel: RecorderSharedViewModel by activityViewModels()

    interface RecorderQualityViewModelContract {
        fun setSelectedQuality(quality: StreamQualityModel)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_record_quality, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        /**[
         * {"quality": "240p","network_req":"afaddf" ,"recommended":false}
         * ]
         * */
        showRecordingQualities(recorderSharedViewModel.getRecorderQualityList())

    }

    private fun showRecordingQualities(list: List<StreamQualityModel>) {
        val rvRecordingQuality = view?.findViewById<RecyclerView>(R.id.rvRecordingQuality)!!

        if (rvRecordingQuality.adapter == null) {
            rvRecordingQuality.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvRecordingQuality.itemAnimator = null
            var positionToSelect = list.indexOf(recorderSharedViewModel.selectedRecordQuality.value)

            if(positionToSelect==-1){
                positionToSelect =    list.indexOf(recorderSharedViewModel.defaultRecorderQuality)
            }

            val recorderQualityAdapter =
                RecorderQualityAdapter(
                    list,
                    requireContext(),
                    recorderSharedViewModel.getSelectedQuality(),
                    positionToSelect
                ) {
                    recorderSharedViewModel.setSelectedQuality(it)
                    dismiss()
                }
            rvRecordingQuality.adapter =
                recorderQualityAdapter

            rvRecordingQuality.isNestedScrollingEnabled = true

        }

    }

}