package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.SocialInfo
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.StreamOverlayWidgetBottomSheetViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.StreamOverlayWidgetContainerViewModel
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_streamer_overlay_payment_details.*
import kotlinx.android.synthetic.main.fragment_streamer_overlay_payment_details_item.view.*

class StreamerOverlayPaymentDetailsFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayPaymentDetailsFragment()
    }

    private val viewModel: StreamerOverlayPaymentDetailsFragmentViewModel by viewModels()
    private val sharedViewModel: StreamOverlayWidgetContainerViewModel by navGraphViewModels(R.id.streamer_widget_setup_nav_graph)
    private val bottomSheetViewModel: StreamOverlayWidgetBottomSheetViewModel by viewModels(
        ownerProducer = { requireParentFragment().requireParentFragment() })
    private val streamerSharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(
            R.layout.fragment_streamer_overlay_payment_details,
            container,
            false
        )
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        enableSave(false)

        payment_and_social_detail_list.apply {
            layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
            adapter =
                StreamerOverlayPaymentDetailsListAdapter(
                    requireContext(),
                    viewModel.infoWidgetList
                ) {
                    if(it)enableSave(true)
                }
        }

        Handler().postDelayed(
            { enableSave(checkFieldsEmpty()) }, 300
        )


        btnBack.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(),Constants.TRACK_CLICK_BACK +Constants.TRACK_INFOBAR)
            findNavController().navigate(R.id.action_StreamerOverlayPaymentDetailsFragment_to_StreamOverlayWidgetContainerFragment)
        }

        btnSave.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(),Constants.TRACK_SAVE +Constants.TRACK_INFOBAR)

            viewModel.saveData(getDataList())

            sharedViewModel.prepareInfoBarBanner(viewModel.infoWidgetDataList)

            sharedViewModel.infoBarSelected.observe(viewLifecycleOwner, Observer {
                bottomSheetViewModel.setSelectedInfoBar(it)
            })

        }
    }

    private fun enableSave(isEnable: Boolean) {
        btnSave.isEnabled = isEnable
        if (isEnable) btnSave.alpha = 1f
        else btnSave.alpha = 0.2f
    }

    private fun getDataList(): MutableList<InfoWidgetData> {
        val _list =
            (payment_and_social_detail_list.adapter as StreamerOverlayPaymentDetailsListAdapter).widgetList
        var paytmInfo: String? = null
        var upiHandle: String? = null
        var twitterHandle: String? = null
        var facebookHandle: String? = null
        var instagramHandle: String? = null

        val dataList = mutableListOf<InfoWidgetData>()
        for ((index, infoType) in _list.withIndex()) {
            payment_and_social_detail_list.getChildAt(index).infoValue.text?.let {
                if (it.isNotEmpty()) {
                    when (_list[index]) {
                        WidgetInfoType.PAYTM -> paytmInfo = it.toString()
                        WidgetInfoType.UPI_HANDLE -> upiHandle = it.toString()
                        WidgetInfoType.TWITTER_HANDLE -> twitterHandle = it.toString()
                        WidgetInfoType.FACEBOOK_HANDLE -> facebookHandle = it.toString()
                        WidgetInfoType.INSTAGRAM_HANDLER -> instagramHandle = it.toString()
                    }
                    dataList.add(
                        InfoWidgetData(
                            it.toString(),
                            infoType
                        )
                    )
                }
            }
            streamerSharedViewModel.socialInfo =
                SocialInfo(paytmInfo, upiHandle, twitterHandle, facebookHandle, instagramHandle)
        }
        return dataList
    }

    private fun checkFieldsEmpty(): Boolean {
        val _list =
            (payment_and_social_detail_list.adapter as StreamerOverlayPaymentDetailsListAdapter).widgetList

        for ((index, infoType) in _list.withIndex()) {
            payment_and_social_detail_list.getChildAt(index).infoValue.text?.let {
                //- Storing handles to shared prefs
                if (!TextUtils.isEmpty(Prefs.getString(infoType.toString(), ""))) return true
            }
        }
        return false
    }

}
