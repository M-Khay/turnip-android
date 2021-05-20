package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navGraphViewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.StreamerOverlayWidgetViewModel
import gg.turnip.streamer.utils.Constants

class StreamOverlayWidgetBottomSheetFragment : BottomSheetDialogFragment() {

    private val viewModel: StreamOverlayWidgetBottomSheetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private val sharedViewModel: StreamerOverlayWidgetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(
            R.layout.fragment_stream_overlay_widget_bottom_sheet,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // We can't inflate the NavHostFragment from XML because it will crash the 2nd time the dialog is opened
        val navHost = NavHostFragment()
        childFragmentManager.beginTransaction().replace(R.id.widgetNavHost, navHost).commitNow()

        val shouldOpenInfoBarSetting =
            arguments?.getBoolean(Constants.SHOULD_OPEN_INFOBAR_SETTINGS, false)
        //when user came to edit the content of selected infobar set already selected infobar
        if (shouldOpenInfoBarSetting != null) if (shouldOpenInfoBarSetting) viewModel.tempInfoBar =
            sharedViewModel.infoBar!!


        val bundle = bundleOf(Constants.SHOULD_OPEN_INFOBAR_SETTINGS to shouldOpenInfoBarSetting)
        navHost.navController.setGraph(
            R.navigation.streamer_widget_setup_nav_graph,
            bundle
        )
        wireObserver()
    }

    private fun wireObserver() {
        viewModel.drawInfoBar.observe(viewLifecycleOwner, Observer {
            it?.let {
                sharedViewModel.overlayUpdated = true
                sharedViewModel.drawInfoBarBanner(it)
                this@StreamOverlayWidgetBottomSheetFragment.dismiss()
                viewModel._drawInfoBar.value = null
            }
        })
        viewModel.drawCustomBanner.observe(viewLifecycleOwner, Observer {
            it?.let {
                sharedViewModel.overlayUpdated = true
                sharedViewModel.drawCustomBanner(it)
                this@StreamOverlayWidgetBottomSheetFragment.dismiss()
                viewModel._drawCustomBanner.value = null
            }
        })
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                resources.displayMetrics.run {
                    dialog.behavior.peekHeight = (this.heightPixels * .60).toInt()
                }

                this.parent.parent.requestLayout()

                val behavior = BottomSheetBehavior.from(this)
                behavior.isFitToContents = true
                 /*
                  val metrics = resources.displayMetrics
                  behavior.peekHeight = metrics.heightPixels / 2
                  behavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                  */
                behavior.halfExpandedRatio = 0.6f
//                BottomSheetBehavior.from(this).state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        return dialog
    }

    companion object {
        val TAG = StreamOverlayWidgetBottomSheetFragment::class.java.name
        fun newInstance() =
            StreamOverlayWidgetBottomSheetFragment()
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        AnalyticsApiImpl.track(requireContext(), Constants.TRACK_CLOSE + Constants.TRACK_INFOBAR +" Bottomsheet")
    }
}
