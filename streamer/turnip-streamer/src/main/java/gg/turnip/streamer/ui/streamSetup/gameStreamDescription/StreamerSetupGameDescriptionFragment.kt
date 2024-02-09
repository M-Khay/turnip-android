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
import android.widget.TextView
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
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.FragmentStreamSetupBinding
import gg.turnip.streamer.databinding.FragmentStreamerSetupGameDescriptionBinding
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

    val mBinding : FragmentStreamerSetupGameDescriptionBinding by viewBinding(FragmentStreamerSetupGameDescriptionBinding::bind)

    lateinit var create_bt : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.fetchThumbnailUploadUrl()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        create_bt = view.findViewById(R.id.create_bt)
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

        mBinding.tvGuidelinesLabel.setOnClickListener {
            showGuidelines()
        }
        mBinding.btnBack.setOnClickListener {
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

            if (viewModel.gameDesc.value?.data?.title != mBinding.edStreamTitle.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_TITLE
            )
            if (viewModel.gameDesc.value?.data?.description != mBinding.edStreamDesc.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_DESCRIPTION
            )

            sharedViewModel.clearSelectedStreamAccount()
            sharedViewModel.streamTitle = mBinding.edStreamTitle.text.toString()
            sharedViewModel.streamDescription = mBinding.edStreamDesc.text.toString()
            sharedViewModel.isYtSelected.postValue(false)
            sharedViewModel.isFbSelected.postValue(false)
            sharedViewModel.isStreamPrivate = false
            sharedViewModel.selectedStreamingPlatform.clear()
            if (findNavController().currentDestination?.id == R.id.StreamGameDescFragment)
                findNavController().navigate(R.id.action_StreamGameDescFragment_to_StreamSetupFragment)
        }


        //scrollable editext
        mBinding.edStreamDesc.setOnTouchListener(OnTouchListener { v, event ->
            if (v.id == R.id.edStreamDesc) {
                v.parent.requestDisallowInterceptTouchEvent(true)
                when (event.action and MotionEvent.ACTION_MASK) {
                    MotionEvent.ACTION_UP -> v.parent
                        .requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        })

        mBinding.addThumbnailLayout.setOnClickListener {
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

        mBinding.checkBoxStreamDescription.setOnCheckedChangeListener { buttonView, isChecked ->
            if (this::lastUsedDescription.isInitialized && lastUsedDescription.isEmpty().not())
                if (isChecked)
                    mBinding.edStreamDesc.setText(lastUsedDescription)
                else
                    mBinding.edStreamDesc.setText(newdescription)
        }

        mBinding.checkBoxStreamTitle.setOnCheckedChangeListener { buttonView, isChecked ->
            if (this::lastUsedTitle.isInitialized && lastUsedTitle.isEmpty().not())
                if (isChecked)
                    mBinding.edStreamTitle.setText(lastUsedTitle)
                else
                    mBinding.edStreamTitle.setText(newtitle)
        }

    }

    private fun wireObservers() {
        viewModel.existingThumbnailUrl.observe(viewLifecycleOwner, Observer {
            it?.let {
                mBinding.thumbnailImageProgressBar.visibility = VISIBLE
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
                    .into(mBinding.ivThumbnail)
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
                        mBinding.edStreamTitle.setText(sharedViewModel.streamTitle)
                        mBinding.edStreamDesc.setText(sharedViewModel.streamDescription)
                    }
                    else -> {
                        mBinding.edStreamTitle.setText(it.data.title)
                        mBinding.edStreamDesc.setText(it.data.description)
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
            mBinding.thumbnailImageProgressBar?.visibility = GONE
            it?.let {
                mBinding.ivThumbnail?.setImageDrawable(it)
            }
        })

        viewModel.uploadThumbnail.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<ResponseBody>> { state ->
                when (state) {
                    is Success<ResponseBody> -> {
                        if (sharedViewModel.thumbnailSet) {
                            mBinding.thumbnailImageProgressBar.visibility = VISIBLE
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
                                .into(mBinding.ivThumbnail)
                            mBinding.ivThumbnail.visibility = VISIBLE
                            sharedViewModel.thumbnailUrl = viewModel.thumbnailUploadUrl
                            setupChangeRemoveThumbnailView()
                        }
                    }
                    is Loading -> {
                        mBinding.thumbnailImageProgressBar.visibility = VISIBLE
                        mBinding.ivThumbnail.visibility = GONE
                        mBinding.addThumbnailtitle.text = resources.getString(R.string.thumbnail_preview)
                        mBinding.addThumbnailSubTitle.text =
                            resources.getString(R.string.thumbnail_uploading_label)

                    }
                    is Failed -> {
                        mBinding.thumbnailImageProgressBar.visibility = GONE
                        // handle image s3 upload error state.

                    }

                    else -> {}
                }
            })


    }

    private fun hideLastUsedOptions() {
        mBinding.tvStreamDescriptionPreFilled.visibility = View.GONE
        mBinding.tvStreamTitlePreFilled.visibility = View.GONE
        mBinding.checkBoxStreamTitle.visibility = View.GONE
        mBinding.checkBoxStreamDescription.visibility = View.GONE
    }

    private fun setupChangeRemoveThumbnailView() {
        mBinding.addThumbnailtitle.text = resources.getString(R.string.thumbnail_preview)
        mBinding.addThumbnailSubTitle.text = resources.getString(R.string.change_thumbnail_label)
        mBinding.ivThumbnail.visibility = VISIBLE

    }

    private fun setupUploadThumbnailView() {
        mBinding.ivThumbnail.setImageResource(R.drawable.ic_upload_thumbnail)
        mBinding.addThumbnailtitle.text = resources.getString(R.string.upload_thumbnail_title)
        mBinding.addThumbnailSubTitle.text = resources.getString(R.string.upload_thumbnail_sub_title)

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
            mBinding.llProgressBar.visibility = View.VISIBLE
            mBinding.nestedScrollView.visibility = View.GONE
            create_bt.visibility = View.GONE
            mBinding.btnBack.visibility = View.GONE
        } else {
            mBinding.llProgressBar.visibility = View.GONE
            mBinding.nestedScrollView.visibility = View.VISIBLE
            create_bt.visibility = View.VISIBLE
            mBinding.btnBack.visibility = View.VISIBLE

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
