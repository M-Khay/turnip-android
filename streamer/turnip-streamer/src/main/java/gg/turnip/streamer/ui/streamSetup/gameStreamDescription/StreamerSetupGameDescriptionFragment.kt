package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.View.*
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_streamer_setup_game_description.*
import kotlinx.android.synthetic.main.stream_setup_footer_layout.*


/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupGameDescriptionFragment : BaseNavFragment() {

    private val viewModel: StreamerSetupGameDescriptionViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })

    private val sharedViewModel: StreamerSharedViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_streamer_setup_game_description, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.STREAM_SETUP,
            Constants.PROP_STREAM_DESCRIPTION
        )

        showLoadingUI(true)//loader

        btnNext.text = resources.getString(R.string.next_stream_setting_text)
        wireListeners()
        wireObservers()



    }

    private fun wireListeners() {

        btnBack.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_BACK + Constants.TRACK_STREAM_DESCRIPTION
            )
            requireActivity().onBackPressed()
        }

        btnNext.setOnClickListener {

            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_NEXT + Constants.TRACK_STREAM_DESCRIPTION
            )

            if (viewModel.gameDesc.value!!.data.title != edStreamTitle.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_TITLE
            )
            if (viewModel.gameDesc.value!!.data.description != edStreamDesc.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_DESCRIPTION
            )

            sharedViewModel.clearSelectedStreamAccount()
            sharedViewModel.streamTitle = edStreamTitle.text.toString()
            sharedViewModel.streamDescription = edStreamDesc.text.toString()
            sharedViewModel.isYtSelected.postValue(false)
            sharedViewModel.isFbSelected.postValue(false)
            sharedViewModel.isStreamPrivate = false
            sharedViewModel.selectedStreamingPlatform.clear()
            if (findNavController().currentDestination?.id == R.id.StreamGameDescFragment)
                findNavController().navigate(R.id.action_StreamGameDescFragment_to_StreamSetupFragment)
        }


        //scrollable editext
        edStreamDesc.setOnTouchListener(OnTouchListener { v, event ->
            if (v.id == R.id.edStreamDesc) {
                v.parent.requestDisallowInterceptTouchEvent(true)
                when (event.action and MotionEvent.ACTION_MASK) {
                    MotionEvent.ACTION_UP -> v.parent
                        .requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        })

        addThumbnailLayout.setOnClickListener {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                )
            ) {
                PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    listOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
                ) {
                    PermissionConfirmationDialog.getInstance("Require Read External Storage permission to let you select thumbnail image from your phone",it).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                    )
                }
            }else{
                openGalleryView()
            }
        }


    }

    private fun wireObservers() {
        sharedViewModel.streamDescParam.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                viewModel.gameDescription(it)
            }
        })

        viewModel.gameDesc.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            when {
                it != null -> when {
                    sharedViewModel.streamTitle != null -> {
                        edStreamTitle.setText(sharedViewModel.streamTitle)
                        edStreamDesc.setText(sharedViewModel.streamDescription)
                    }
                    else -> {
                        edStreamTitle.setText(it.data.title)
                        edStreamDesc.setText(it.data.description)
                    }
                }
            }
        })

        viewModel.selectedImageURI.observe(viewLifecycleOwner, Observer {
            it?.run {
                viewModel.uploadThumbnail(this)
            }
        })

        viewModel.readInternalStorageGranted.observe(viewLifecycleOwner, Observer {
            openGalleryView()
        })

        viewModel.uploadThumbnail.observe(viewLifecycleOwner, Observer<StatefulResult<Any>> {state ->
            when(state){
                is Success<Any> ->{
                    viewModel.selectedImageURI.value?.let {
                        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            ImageDecoder.decodeBitmap(
                                    ImageDecoder.createSource(
                                            requireContext().contentResolver, it
                                    )
                            )
                        } else {
                            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, it)
                        }
                        ivThumbnail.setImageBitmap(bitmap)
                    }
                    ivThumbnail.visibility = VISIBLE
                    thumbnailImageProgressBar.visibility = GONE

                }
                is Loading->{
                    thumbnailImageProgressBar.visibility = VISIBLE
                    ivThumbnail.visibility = GONE

                }
                is Failed -> {


                }
            }
        })
    }

    private fun openGalleryView() {
        val mimeTypes = arrayOf("image/jpeg", "image/png")
        val pickPhoto = Intent(Intent.ACTION_OPEN_DOCUMENT, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            .putExtra(Intent.EXTRA_MIME_TYPES,mimeTypes)
        requireParentFragment().requireParentFragment().requireParentFragment().requireParentFragment()?.startActivityForResult(pickPhoto, PermissionHelper.REQUEST_CODE_SELECT_THUMBNAIL_IMAGE)
    }


    private fun showLoadingUI(isLoading: Boolean) {
        if (isLoading) {
            llProgressBar.visibility = View.VISIBLE
            nestedScrollView.visibility = View.GONE
            btnNext.visibility = View.GONE
            btnBack.visibility = View.GONE
        } else {
            llProgressBar.visibility = View.GONE
            nestedScrollView.visibility = View.VISIBLE
            btnNext.visibility = View.VISIBLE
            btnBack.visibility = View.VISIBLE

        }

    }
}
