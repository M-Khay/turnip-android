package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.View.*
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.signature.ObjectKey
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.bottomSheet.ThumbnailChangeRemoveBottomSheet
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.bottomSheet.ThumbnailErrorBottomSheet
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.bottomSheet.ThumbnailGuidelineBottomSheet
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ImageUtil
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_streamer_setup_game_description.*
import kotlinx.android.synthetic.main.stream_setup_footer_layout.*
import okhttp3.ResponseBody
import java.io.FileNotFoundException


class StreamerSetupGameDescriptionFragment : BaseNavFragment(),
    ThumbnailErrorBottomSheet.ThumbnailErrorBottomSheetCallback,
    ThumbnailChangeRemoveBottomSheet.ThumbnailChangeRemoveBottomSheetCallback {

    private val viewModel: StreamerSetupGameDescriptionViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    lateinit var newtitle: String
    lateinit var lastUsedTitle: String
    lateinit var newdescription: String
    lateinit var lastUsedDescription: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.fetchThumbnailUploadUrl()
    }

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

        logAnalytics()

        showLoadingUI(true)//loader

        create_bt.text = resources.getString(R.string.next_stream_setting_text)
        wireListeners()
        wireObservers()

    }

    private fun logAnalytics() {
        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.STREAM_SETUP,
            Constants.PROP_STREAM_DESCRIPTION
        )
        AnalyticsApiImpl.trackOnFirebase(requireContext(),Constants.FA_STREAM_INFO,null)
        AnalyticsApiImpl.trackOnFacebook(requireContext(),Constants.FA_STREAM_INFO)
    }

    private fun wireListeners() {

        tvGuidelinesLabel.setOnClickListener {
            showGuidelines()
        }
        btnBack.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_BACK + Constants.TRACK_STREAM_DESCRIPTION
            )
            requireActivity().onBackPressed()
        }

        create_bt.setOnClickListener {

            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_NEXT + Constants.TRACK_STREAM_DESCRIPTION
            )

            if (viewModel.gameDesc.value?.data?.title != edStreamTitle.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_TITLE
            )
            if (viewModel.gameDesc.value?.data?.description != edStreamDesc.text.toString()) AnalyticsApiImpl.track(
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
                    PermissionConfirmationDialog.getInstance(
                        "Require Read External Storage permission to let you select thumbnail image from your phone",
                        it
                    ).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                    )
                }
            } else {
                if (sharedViewModel.thumbnailSet) {
                    val dialog =
                        ThumbnailChangeRemoveBottomSheet.newInstance(this@StreamerSetupGameDescriptionFragment)
                    dialog.show(requireActivity().supportFragmentManager, dialog.tag)
                } else {
                    openGalleryView()
                }
            }
        }

        checkBoxStreamDescription.setOnCheckedChangeListener { buttonView, isChecked ->
            if (this::lastUsedDescription.isInitialized && lastUsedDescription.isEmpty().not())
                if (isChecked)
                    edStreamDesc.setText(lastUsedDescription)
                else
                    edStreamDesc.setText(newdescription)
        }

        checkBoxStreamTitle.setOnCheckedChangeListener { buttonView, isChecked ->
            if (this::lastUsedTitle.isInitialized && lastUsedTitle.isEmpty().not())
                if (isChecked)
                    edStreamTitle.setText(lastUsedTitle)
                else
                    edStreamTitle.setText(newtitle)
        }

    }

    private fun wireObservers() {
        viewModel.existingThumbnailUrl.observe(viewLifecycleOwner, Observer {
            it?.let {
                thumbnailImageProgressBar.visibility = VISIBLE
                sharedViewModel.thumbnailSet = true
                setupChangeRemoveThumbnailView()
                sharedViewModel.thumbnailUrl = it
                Glide.with(requireContext()).load(it)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .signature(ObjectKey(System.currentTimeMillis()))
                    .listener(object : RequestListener<Drawable> {
                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable>?,
                            isFirstResource: Boolean
                        ): Boolean {
                            viewModel.setThumbnailDrawable(drawable = null)
                            return true
                        }

                        override fun onResourceReady(
                            resource: Drawable?,
                            model: Any?,
                            target: Target<Drawable>?,
                            dataSource: DataSource?,
                            isFirstResource: Boolean
                        ): Boolean {
                            viewModel.setThumbnailDrawable(drawable = resource)
                            return true

                        }

                    })
                    .into(ivThumbnail)
            }
        })

        sharedViewModel.streamDescParam.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                viewModel.gameDescription(it)
            }
        })

        viewModel.gameDesc.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            it?.let {
                if (it.data.lastUsedTitle.isNullOrEmpty()) {
                    hideLastUsedOptions()
                }

                it.data.lastUsedTitle?.let {

                    lastUsedTitle = it
                }
                it.data.lastUsedDescription?.let {
                    lastUsedDescription = it
                }
                newtitle = it.data.title
                newdescription = it.data.description
            }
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
                if (ImageUtil.validateThumbnailImageProperties(this, requireContext())) {
                    sharedViewModel.thumbnailSet = true
                    try {
                        viewModel.uploadThumbnail(this)
                    } catch (exception: FileNotFoundException) {
                        val dialog =
                            ThumbnailErrorBottomSheet.newInstance(this@StreamerSetupGameDescriptionFragment)
                        dialog.show(requireActivity().supportFragmentManager, dialog.tag)
                    }
                } else {
                    val dialog =
                        ThumbnailErrorBottomSheet.newInstance(this@StreamerSetupGameDescriptionFragment)
                    dialog.show(requireActivity().supportFragmentManager, dialog.tag)
                }
                viewModel._selectedImageURI.value = null
            }
        })

        viewModel.readInternalStorageGranted.observe(viewLifecycleOwner, Observer {
            it?.let {
                if (it)
                    openGalleryView()
                viewModel._readInternalStorageGranted.value = null
            }
        })

        viewModel.thumbnailDrawable.observe(viewLifecycleOwner, Observer {
            thumbnailImageProgressBar?.visibility = GONE
            it?.let {
                ivThumbnail?.setImageDrawable(it)
            }
        })

        viewModel.uploadThumbnail.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<ResponseBody>> { state ->
                when (state) {
                    is Success<ResponseBody> -> {
                        if (sharedViewModel.thumbnailSet) {
                            thumbnailImageProgressBar.visibility = VISIBLE
                            Glide.with(requireContext())
                                .load(viewModel.thumbnailUploadUrl?.split("?")?.get(0))
                                .diskCacheStrategy(DiskCacheStrategy.NONE)
                                .signature(ObjectKey(System.currentTimeMillis()))
                                .listener(object : RequestListener<Drawable> {
                                    override fun onLoadFailed(
                                        e: GlideException?,
                                        model: Any?,
                                        target: Target<Drawable>?,
                                        isFirstResource: Boolean
                                    ): Boolean {
                                        viewModel.setThumbnailDrawable(drawable = null)
                                        return true
                                    }

                                    override fun onResourceReady(
                                        resource: Drawable?,
                                        model: Any?,
                                        target: Target<Drawable>?,
                                        dataSource: DataSource?,
                                        isFirstResource: Boolean
                                    ): Boolean {

                                        viewModel.setThumbnailDrawable(drawable = resource)
                                        return true
                                    }

                                })
                                .into(ivThumbnail)
                            ivThumbnail.visibility = VISIBLE
                            sharedViewModel.thumbnailUrl = viewModel.thumbnailUploadUrl
                            setupChangeRemoveThumbnailView()
                        }
                    }
                    is Loading -> {
                        thumbnailImageProgressBar.visibility = VISIBLE
                        ivThumbnail.visibility = GONE
                        addThumbnailtitle.text = resources.getString(R.string.thumbnail_preview)
                        addThumbnailSubTitle.text =
                            resources.getString(R.string.thumbnail_uploading_label)

                    }
                    is Failed -> {
                        thumbnailImageProgressBar.visibility = GONE
                        // handle image s3 upload error state.

                    }
                }
            })


    }

    private fun hideLastUsedOptions() {
        tvStreamDescriptionPreFilled.visibility = View.GONE
        tvStreamTitlePreFilled.visibility = View.GONE
        checkBoxStreamTitle.visibility = View.GONE
        checkBoxStreamDescription.visibility = View.GONE
    }

    private fun setupChangeRemoveThumbnailView() {
        addThumbnailtitle.text = resources.getString(R.string.thumbnail_preview)
        addThumbnailSubTitle.text = resources.getString(R.string.change_thumbnail_label)
        ivThumbnail.visibility = VISIBLE

    }

    private fun setupUploadThumbnailView() {
        ivThumbnail.setImageResource(R.drawable.ic_upload_thumbnail)
        addThumbnailtitle.text = resources.getString(R.string.upload_thumbnail_title)
        addThumbnailSubTitle.text = resources.getString(R.string.upload_thumbnail_sub_title)

    }

    private fun openGalleryView() {
        val mimeTypes = arrayOf("image/jpeg", "image/png")
        val pickPhoto =
            Intent(Intent.ACTION_OPEN_DOCUMENT, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                .putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes).setType("image/*")
        requireParentFragment().requireParentFragment()
            .startActivityForResult(pickPhoto, PermissionHelper.REQUEST_CODE_SELECT_THUMBNAIL_IMAGE)
    }


    private fun showLoadingUI(isLoading: Boolean) {
        if (isLoading) {
            llProgressBar.visibility = View.VISIBLE
            nestedScrollView.visibility = View.GONE
            create_bt.visibility = View.GONE
            btnBack.visibility = View.GONE
        } else {
            llProgressBar.visibility = View.GONE
            nestedScrollView.visibility = View.VISIBLE
            create_bt.visibility = View.VISIBLE
            btnBack.visibility = View.VISIBLE

        }

    }

    override fun showGuidelines() {
        val dialog =
            ThumbnailGuidelineBottomSheet()
        dialog.show(requireActivity().supportFragmentManager, dialog.tag)
    }

    override fun removeThumbnail() {
        sharedViewModel.thumbnailSet = false
        viewModel.setThumbnailDrawable(null)
        viewModel.thumbnailUploadUrl?.split("?")?.get(0)?.let {
            viewModel.deleteThumbnail(it.replace("\"", ""))
        }
        setupUploadThumbnailView()
    }

    override fun uploadAgain() {
        openGalleryView()
    }
}
