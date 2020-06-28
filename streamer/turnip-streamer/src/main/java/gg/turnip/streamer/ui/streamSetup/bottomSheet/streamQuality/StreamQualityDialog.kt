package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import kotlinx.android.synthetic.main.bottomsheet_stream_quality.*

class StreamQualityDialog : BottomSheetDialogFragment() {

    interface StreamQualityViewModelContract {
        fun setSelectedQuality(quality: StreamQualityModel)
    }

    private val viewModel: StreamQualityViewModel by viewModels()
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_stream_quality, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        /**[
         * {"quality": "240p","network_req":"afaddf" ,"recommended":false}
         * ]
         * */

        showStreamQualities(sharedViewModel.getSystemStreamQualityList())

    }

    private fun showStreamQualities(list: List<StreamQualityModel>) {
        val maxQuality = sharedViewModel.getMaxQuality()
        val recommendedQualityModel = sharedViewModel.getSystemStreamQualityList().let { quality ->
            sharedViewModel.getRecommendedQuality(
                quality,
                sharedViewModel.uploadSpeedInKbps,
                maxQuality
            )
        }

        if (rvStreamQuality.adapter == null) {
            this.rvStreamQuality.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvStreamQuality.itemAnimator = null
            var positionToSelect = list.indexOf(sharedViewModel.selectedStreamQuality.value)
            if (positionToSelect == -1) {
                //-1 nothing found
                positionToSelect = 2
            }
            list.forEach { streamQuality ->
                recommendedQualityModel?.let {
                    streamQuality.recommended = streamQuality.value == it.value
                    streamQuality.enabled = it.value <= maxQuality
                }
            }
            val streamQualityAdapter =
                StreamQualityAdapter(
                    list,
                    requireContext(),
                    sharedViewModel.getQuality(),
                    positionToSelect
                ) {
                    sharedViewModel.setSelectedQuality(it)
                    dismiss()
                }
            rvStreamQuality.adapter =
                streamQualityAdapter

            streamQualityAdapter.setListener(object : StreamQualityAdapter.StreamQualityListener {
                override fun onClick(streamQualityModel: StreamQualityModel) {
                    sharedViewModel.setSelectedQuality(streamQualityModel)
                }
            })
            rvStreamQuality.isNestedScrollingEnabled = true

            if (list.isNotEmpty()) {
                /**
                 * show network Recommendations
                 * */
            } //else /** empty state*/

        }

    }

}