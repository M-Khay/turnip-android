package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.skydoves.balloon.balloon
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.FragmentStreamerOverlayPaymentWidgetBinding
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.StreamOverlayWidgetBottomSheetViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.StreamAddOverlayWidgetContainerViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.StreamerOverlayWidgetListAdapter.*
import gg.turnip.streamer.utils.*
import gg.turnip.streamer.utils.ui.BannerSelectionTooltipHelper


class StreamerAddOverlayWidgetFragment : Fragment(),
        StreamerOverlayWidgetSelectionListener {

    companion object {
        fun newInstance() = StreamerAddOverlayWidgetFragment()
    }

    private val viewModel: StreamerAddOverlayWidgetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment().requireParentFragment().requireParentFragment().requireParentFragment() })
    private val bottomSheetViewModel: StreamOverlayWidgetBottomSheetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment().requireParentFragment().requireParentFragment().requireParentFragment() })
    private val sharedViewModelAdd: StreamAddOverlayWidgetContainerViewModel by navGraphViewModels(R.id.streamer_widget_setup_nav_graph)
    private val streamerSharedViewModel: StreamerSharedViewModel by activityViewModels()

    val binding : FragmentStreamerOverlayPaymentWidgetBinding by viewBinding(FragmentStreamerOverlayPaymentWidgetBinding:: bind)

    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding.widgetList.layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.widgetList.adapter = StreamerOverlayWidgetListAdapter(
                requireContext(),
                viewModel.listOfOverlay,
                this
        )
        wireObserver()
    }

    private fun wireObserver() {
        streamerSharedViewModel.selectedImageURI.observe(viewLifecycleOwner, Observer {
            it?.run {
                if (ImageUtil.validateOverlayImageProperties(this, requireContext())) {
                    onValidOverlayUrl(this)
                } else {
                    Config.showErrorBottomSheetWithCallback(
                            ErrorParam("Error while uploading", "Image resolution is not as per guidelines, Please try uploading again with a resolution of 1920*96 px", "Upload Again", null),
                            requireActivity()
                    ){
                        openGalleryView()
                    }
                }
                streamerSharedViewModel._selectedImageURI.value = null
            }
        })

    }

    private fun onValidOverlayUrl(uri: Uri) {
        viewModel.saveCustomBanner(uri,requireContext())
        bottomSheetViewModel.setSelectedCustomBanner(CustomBanner(uri.toString()))
    }


    override fun paymentWidgetSelected(widget: InfoBarBanner) {
        //TODO: add widget to bottom of the screen
        //TODO: prepare bitmap of the same and keep it
        //TODO: Open payment details screen
        sharedViewModelAdd.selectedInfoBarBanner = widget.copy()
        streamerSharedViewModel.infoBarId = widget.infoBar.type.toString()
        view?.let {
            it.findNavController().navigate(R.id.action_StreamAddOverlayWidgetContainerFragment_to_StreamerOverlayPaymentDetailsFragment)
        }
    }

    override fun addNewOverlaySelected() {
        val permissionsNeeded = PermissionsUtil.getStoragePermissionsNeededList()
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        permissionsNeeded
                )
        ) {
            PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    permissionsNeeded,
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
            ) {
                PermissionConfirmationDialog.getInstance("Please allow Turnip to access photos and media on yor device, to let you select any photo for custom overlay over your stream.", it).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                )
            }
        } else {
            openGalleryView()
        }
    }

    override fun customBannerSelected(uri: Uri, itemView: View) {
        val bannerSelectionTooltip by balloon(BannerSelectionTooltipHelper::class)

        val customBannerReplace: TextView =
                bannerSelectionTooltip?.getContentView()!!.findViewById(R.id.tvReplace)
        val customBannerChange: TextView =
                bannerSelectionTooltip?.getContentView()!!.findViewById(R.id.tvSelect)
        val displayMetrics = requireContext().resources.displayMetrics

        bannerSelectionTooltip?.show(itemView, (displayMetrics.widthPixels - 100), 100)

        customBannerReplace.setOnClickListener {
            bannerSelectionTooltip?.dismiss()
            addNewOverlaySelected()

        }
        customBannerChange.setOnClickListener {
            bannerSelectionTooltip?.dismiss()
            streamerSharedViewModel._selectedImageURI.value = uri
        }
    }

    private fun openGalleryView() {
        if (isAdded) {
            val mimeTypes = arrayOf("image/jpeg", "image/png","image/gif")
            val pickPhoto =
                Intent(Intent.ACTION_OPEN_DOCUMENT, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    .putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes)
            requireParentFragment().requireParentFragment().requireParentFragment()
                .requireParentFragment().requireParentFragment()
                .startActivityForResult(pickPhoto, PermissionHelper.REQUEST_CODE_SELECT_OVERLAY_IMAGE)
        }
    }


}
