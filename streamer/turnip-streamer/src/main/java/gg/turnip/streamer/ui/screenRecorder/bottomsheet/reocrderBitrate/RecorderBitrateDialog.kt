package gg.turnip.streamer.ui.screenRecorder.bottomsheet.reocrderBitrate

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

class RecorderBitrateDialog  : BottomSheetDialogFragment() {

    private val recorderSharedViewModel: RecorderSharedViewModel by activityViewModels()

    interface RecorderBitrateViewModelContract {
        fun setSelectedBitrate(quality: BitrateModel)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_record_bitrate, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        /**[
         * {"quality": "240p","network_req":"afaddf" ,"recommended":false}
         * ]
         * */
        showRecordingQualities(recorderSharedViewModel.getRecorderBitrateList())

    }

    private fun showRecordingQualities(list: List<BitrateModel>) {
        val rvBitrate = view?.findViewById<RecyclerView>(R.id.rvBitrate)!!
        if (rvBitrate.adapter == null) {
            rvBitrate.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvBitrate.itemAnimator = null
            var positionToSelect = list.indexOf(recorderSharedViewModel.selectedBitrate.value)


            if(positionToSelect==-1){
                positionToSelect =   list.indexOf(recorderSharedViewModel.defaultBitrate)
            }
            val recorderQualityAdapter =
                RecorderBitrateAdapter(
                    list,
                    requireContext(),
                    recorderSharedViewModel.getSelectedBitrate(),
                    positionToSelect
                ) {
                    recorderSharedViewModel.setSelectedBitrate(it)
                    dismiss()
                }
            rvBitrate.adapter =
                recorderQualityAdapter

            rvBitrate.isNestedScrollingEnabled = true

        }

    }

}