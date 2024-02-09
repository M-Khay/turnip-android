package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.FragmentStreamerOverlayPaymentDetailsBinding
import gg.turnip.streamer.ui.streamSetup.gameSelect.SocialInfo
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.StreamOverlayWidgetBottomSheetViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.StreamAddOverlayWidgetContainerViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.InfoBarBanner
import gg.turnip.streamer.utils.Constants

class StreamerOverlayPaymentDetailsFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayPaymentDetailsFragment()
    }

    private val viewModel: StreamerOverlayPaymentDetailsFragmentViewModel by viewModels()
    private val sharedViewModelAdd: StreamAddOverlayWidgetContainerViewModel by navGraphViewModels(R.id.streamer_widget_setup_nav_graph)
    private val bottomSheetViewModel: StreamOverlayWidgetBottomSheetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment().requireParentFragment().requireParentFragment() })
    private val streamerSharedViewModel: StreamerSharedViewModel by activityViewModels()

    val binding : FragmentStreamerOverlayPaymentDetailsBinding by viewBinding(FragmentStreamerOverlayPaymentDetailsBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        enableSave(false)

        binding.paymentAndSocialDetailList.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            adapter =
                StreamerOverlayPaymentDetailsListAdapter(
                    requireContext(),
                    viewModel.infoWidgetList
                ) {
                    if(it)enableSave(true)
                }
        }

        if (sharedViewModelAdd.selectedInfoBarBanner == null) {
            bottomSheetViewModel.tempInfoBar?.let { infoBar ->
                sharedViewModelAdd.selectedInfoBarBanner =
                    InfoBarBanner(0, infoBar)
            }
        }

        binding.btnBack.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(),Constants.TRACK_CLICK_BACK +Constants.TRACK_INFOBAR)
            findNavController().navigate(R.id.action_StreamerOverlayPaymentDetailsFragment_to_StreamAddOverlayWidgetContainerFragment)
        }

        binding.btnSave.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(),Constants.TRACK_SAVE +Constants.TRACK_INFOBAR)

            viewModel.saveData(getDataList())

            sharedViewModelAdd.prepareInfoBarBanner(viewModel.infoWidgetDataList)

            sharedViewModelAdd.infoBarSelected.observe(viewLifecycleOwner, Observer {
                bottomSheetViewModel.setSelectedInfoBar(it)
            })

        }
    }

    private fun enableSave(isEnable: Boolean) {
        binding.btnSave.isEnabled = isEnable
        if (isEnable) binding.btnSave.alpha = 1f
        else binding.btnSave.alpha = 0.2f
    }

    private fun getDataList(): MutableList<InfoWidgetData> {
        val _list =
            (binding.paymentAndSocialDetailList.adapter as StreamerOverlayPaymentDetailsListAdapter).widgetList
        var paytmInfo: String? = null
        var upiHandle: String? = null
        var twitterHandle: String? = null
        var facebookHandle: String? = null
        var instagramHandle: String? = null

        val dataList = mutableListOf<InfoWidgetData>()
        for ((index, infoType) in _list.withIndex()) {
            binding.paymentAndSocialDetailList.getChildAt(index)?.findViewById<TextView>(R.id.infoValue)?.text?.let {
                when (_list[index]) {
                    WidgetInfoType.PAYTM -> paytmInfo = it.takeIf { it.isNotBlank() }?.toString()
                    WidgetInfoType.UPI_HANDLE -> upiHandle = it.takeIf { it.isNotBlank() }?.toString()
                    WidgetInfoType.TWITTER_HANDLE -> twitterHandle = it.takeIf { it.isNotBlank() }?.toString()
                    WidgetInfoType.FACEBOOK_HANDLE -> facebookHandle = it.takeIf { it.isNotBlank() }?.toString()
                    WidgetInfoType.INSTAGRAM_HANDLER -> instagramHandle = it.takeIf { it.isNotBlank() }?.toString()
                }
                dataList.add(
                    InfoWidgetData(
                        it.toString(),
                        infoType
                    )
                )
            }
            streamerSharedViewModel.socialInfo =
                SocialInfo(paytmInfo, upiHandle, twitterHandle, facebookHandle, instagramHandle)
        }
        return dataList
    }



}
