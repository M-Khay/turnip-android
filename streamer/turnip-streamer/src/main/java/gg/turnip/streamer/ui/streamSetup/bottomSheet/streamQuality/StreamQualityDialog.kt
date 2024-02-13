package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.BottomsheetStreamQualityBinding
import gg.turnip.streamer.utils.Constants

class StreamQualityDialog : BottomSheetDialogFragment(R.layout.bottomsheet_stream_quality) {

    val mBinding : BottomsheetStreamQualityBinding by viewBinding(BottomsheetStreamQualityBinding::bind)

    companion object {
        const val QUALITY = "quality"
        fun getInstance(quality: StreamQualityModel?): StreamQualityDialog {
            val dialog = StreamQualityDialog()
            quality?.let {  dialog.arguments = Bundle().apply {
                putParcelable(QUALITY, it)
            }
            }
            return dialog
        }
    }

    interface StreamQualityViewModelContract {
        fun setSelectedQuality(quality: StreamQualityModel)
    }

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var recommendedQualityModel: StreamQualityModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
        recommendedQualityModel = arguments?.getParcelable<StreamQualityModel>(QUALITY)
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
        AnalyticsApiImpl.track(requireContext(), Constants.TRACK_STREAM_QUALITY_BOTTOMSHEET)

        val maxQuality = sharedViewModel.getDefaultQuality()

        if (mBinding.rvStreamQuality.adapter == null) {
            mBinding.rvStreamQuality.layoutManager = LinearLayoutManager(
                requireContext()
            )
            mBinding.rvStreamQuality.itemAnimator = null
            var positionToSelect = list.indexOf(sharedViewModel.selectedStreamQuality.value)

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
                    AnalyticsApiImpl.track(
                        requireContext(), Constants.TRACK_SELECT_STREAM_QUALITY,
                        mutableListOf(
                            Property(
                                Constants.EXISTING_QUALITY,
                                sharedViewModel.selectedStreamQuality.value?.let { value ->  value.quality } ?: recommendedQualityModel?.quality ?: ""
                            ),
                            Property(
                                Constants.RECOMMENDED_QUALITY,
                                recommendedQualityModel?.quality ?: ""
                            ),
                            Property(Constants.NEW_QUALITY, it.quality)
                        )
                    )
                    sharedViewModel.setSelectedQuality(it)
                    dismiss()
                }
            mBinding.rvStreamQuality.adapter =
                streamQualityAdapter

            mBinding.rvStreamQuality.isNestedScrollingEnabled = true

            if (list.isNotEmpty()) {
                /**
                 * show network Recommendations
                 * */
            } //else /** empty state*/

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