package com.rooms.ui.widget.bannerView

import android.annotation.TargetApi
import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.get
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.rooms.network.data.clubsettings.UpdateClubBannerDetails
import com.rooms.network.data.clubsettings.UpdateClubBannerRequest
import com.rooms.network.data.clubsettings.UpdateClubBannerRequestBody
import com.rooms.network.data.editClub.ClubBannerUploadUrlRequest
import com.rooms.network.data.editroom.RoomBannerUploadUrlRequest
import com.rooms.network.data.editroom.UpdateRoomBannerDetails
import com.rooms.network.data.editroom.UpdateRoomBannerRequest
import com.rooms.network.data.editroom.UpdateRoomBannerRequestBody
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.PermissionHelper
import java.io.File


class TurnipBannerView : LinearLayout {
    private var coverImageView: ImageView? = null
    var selectedImage: Image? = null
    private var uploadBannerRequestData: UploadBannerRequestData? = null
    private var bannerViewData: BannerViewData? = null
    private var turnipBannerViewCallback: TurnipBannerViewCallback? = null
    private var parentFragment: Fragment? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var view: View? = null
    private var mContext: Context? = null

    private val viewModel by lazy {
        findViewTreeViewModelStoreOwner()?.let {
            ViewModelProvider(it).get<TurnipBannerViewModel>()
        }
    }

    @JvmOverloads
    constructor(context: Context?, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        mContext = context
        init()
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    constructor(
        context: Context?,
        attrs: AttributeSet?,
        defStyleAttr: Int,
        defStyleRes: Int
    ) : super(context, attrs, defStyleAttr, defStyleRes) {
        mContext = context
        init()
    }

    private fun init() {
        view = inflate(context, R.layout.tp_view_upload_banner_component, this)
        coverImageView = view?.findViewById<ImageView>(R.id.coverIv)
        coverImageView?.setOnClickListener {
            // only if no image has been selected using this view, or when there is not cover image already present,
            // only then clicking this view should start uploading a new cover image,
            // otherwise use Edit button flow and directly call onBannerImageClicked
            if (selectedImage == null && bannerViewData?.coverImageUrl.isNullOrEmpty())
                onBannerImageClicked()
        }

    }

    fun initialize(parentFragment: Fragment) {
        this.parentFragment = parentFragment
        registerActivityResultListener()
    }


    fun setDataAndListener(
        bannerViewData: BannerViewData?,
        uploadBannerRequestData: UploadBannerRequestData?,
        turnipBannerViewCallback: TurnipBannerViewCallback?,
    ) {
        this.bannerViewData = bannerViewData
        this.uploadBannerRequestData = uploadBannerRequestData
        this.turnipBannerViewCallback = turnipBannerViewCallback
        setupView()
    }

    private fun setupView() {
        uploadBannerRequestData?.let { uploadBannerRequestData ->
            uploadBannerRequestData.clubId?.let {
                bannerViewData?.let {
                    Glide.with(this).load(bannerViewData?.coverImageUrl)
                        .error(R.drawable.club_cover_image_background)
                        .placeholder(R.drawable.club_cover_image_background)
                        .transform(CenterCrop(), RoundedCorners(36))
                        .into(coverImageView!!)
                }
            }
            uploadBannerRequestData.roomId?.let {
                bannerViewData?.let {
                    Glide.with(this).load(bannerViewData?.coverImageUrl)
                        .error(R.drawable.room_cover_image_background)
                        .placeholder(R.drawable.room_cover_image_background)
                        .transform(CenterCrop(), RoundedCorners(36))
                        .into(coverImageView!!)
                }
            }

        }
        uploadBannerRequestData?.roomId?.let {
            coverImageView?.setBackgroundResource(R.drawable.room_cover_image_background)
        }
        uploadBannerRequestData?.clubId.let {
            coverImageView?.setBackgroundResource(R.drawable.club_cover_image_background)

        }

        wireObserver()
    }

    private fun wireObserver() {
        viewModel?.uploadImageUrl?.observe(findViewTreeLifecycleOwner()!!) {
            when (it) {
                is Success<LiveEvent<GetOverlayUrlResponse>> -> {
                    val receivedData = it.data.getContentIfNotHandled()?.data
                    if (receivedData != null) {
                        Glide.with(context).load(selectedImage?.path)
                            .error(Glide.with(context).load(R.drawable.club_cover_image_background))
                            .transform(CenterCrop(), RoundedCorners(36))
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .into(coverImageView!!)

                        val selectedBannerImage = File(selectedImage?.path ?: "")
                        viewModel?.uploadBanner(receivedData?.uploadUrl, selectedBannerImage)
                    }
                }
                is Loading -> {
                }
                is Failed -> {
                    turnipBannerViewCallback?.onUploadFailed()
                }

                else -> {}
            }

        }


        viewModel?.bannerUploadResult?.observe(findViewTreeLifecycleOwner()!!) {
            Log.d("Banner Upload Result ", "result $it")
            if (it != null) {
                uploadBannerRequestData?.let { uploadBannerRequestData ->
                    uploadBannerRequestData.clubId?.let {
                        viewModel?.updateClubBanner(
                            it, context, UpdateClubBannerRequest(
                                UpdateClubBannerDetails(
                                    details =
                                    UpdateClubBannerRequestBody(
                                        coverImageUrl = (viewModel?.uploadImageUrl?.value as Success<LiveEvent<GetOverlayUrlResponse>>).data.peekContent()?.data?.uploadUrl?.split(
                                            "?"
                                        )?.get(0)
                                    )
                                )
                            )
                        )
                    }
                    uploadBannerRequestData.roomId?.let {
                        viewModel?.updateRoomBanner(
                            it,
                            context,
                            UpdateRoomBannerRequest(
                                UpdateRoomBannerDetails(
                                    details = UpdateRoomBannerRequestBody(
                                        coverImageUrl = (viewModel?.uploadImageUrl?.value as Success<LiveEvent<GetOverlayUrlResponse>>).data?.peekContent()?.data?.uploadUrl?.split(
                                            "?"
                                        )?.get(0)
                                    )
                                )
                            )
                        )
                    }
                }

                viewModel?._bannerUploadResult?.value = null
            }


        }
        viewModel?.updateRoomBannerResponse?.observe(findViewTreeLifecycleOwner()!!) {
            when (it) {
                is Success<LiveEvent<Any>>? -> {
                    val data = it.data.getContentIfNotHandled()
                    if (data != null)
                        turnipBannerViewCallback?.onUploadSuccessful()

                }
                is Loading -> {
                }
                is Failed -> {
                    turnipBannerViewCallback?.onUploadFailed()
                }

                else -> {}
            }

        }

        viewModel?.updateClubBannerResponse?.observe(findViewTreeLifecycleOwner()!!) {
            when (it) {
                is Success<LiveEvent<Any>>? -> {
                    val data = it.data.getContentIfNotHandled()
                    if (data != null)
                        turnipBannerViewCallback?.onUploadSuccessful()

                }
                is Loading -> {
                }
                is Failed -> {
                    turnipBannerViewCallback?.onUploadFailed()
                }

                else -> {}
            }
        }
        viewModel?.removeRoomBannerResponse?.observe(findViewTreeLifecycleOwner()!!) {
            when (it) {
                is Success<Any> -> {
                    coverImageView?.setImageResource(R.drawable.room_cover_image_background)
                    selectedImage = null
                    bannerViewData?.coverImageUrl = null
                    turnipBannerViewCallback?.onRemoveSuccessful()
                }
                is Loading -> {
                }
                is Failed -> {
                    turnipBannerViewCallback?.onUploadFailed()
                }

                else -> {}
            }

        }

        viewModel?.removeClubBannerResponse?.observe(findViewTreeLifecycleOwner()!!) {
            when (it) {
                is Success<Any> -> {
                    coverImageView?.setImageResource(R.drawable.club_cover_image_background)
                    selectedImage = null
                    bannerViewData?.coverImageUrl = null

                    turnipBannerViewCallback?.onRemoveSuccessful()
                }
                is Loading -> {
                }
                is Failed -> {
                    turnipBannerViewCallback?.onUploadFailed()
                }

                else -> {}
            }
        }
    }


    fun onBannerImageClicked() {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                context,
                PermissionsUtil.getStoragePermissionsNeededList()
            )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    parentFragment!!.requireParentFragment(),
                    PermissionsUtil.getStoragePermissionsNeededList(),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require Read External Storage permission to let you select thumbnail image from your phone",
                        it
                    ).show(
                        parentFragment!!.requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                    )
                }
            }
        } else {
            imagePickerLauncher?.launch(
                ImagePickerConfig {
                    theme = gg.turnip.streamer.R.style.ImageSelectorTheme
                    mode = ImagePickerMode.SINGLE
                    returnMode =
                        ReturnMode.NONE // set whether pick action or camera action should return immediate result or not. Only works in single mode for image picker
                    isFolderMode = true // set folder mode (false by default)
                    folderTitle = "Folder" // folder selection title
                    imageTitle = "Tap to select" // image selection title
                    doneButtonText = "DONE"
                    isShowCamera = false
                    isIncludeAnimation = true
                    // done button text
                }
            )
        }
    }

    fun removeBanner() {
        turnipBannerViewCallback?.onUploadingStarted()
        uploadBannerRequestData?.clubId?.let {
            viewModel?.removeClubBanner(
                it, context, UpdateClubBannerRequest(
                    UpdateClubBannerDetails(
                        details =
                        UpdateClubBannerRequestBody(coverImageUrl = "")
                    )
                )
            )
        }
        uploadBannerRequestData?.roomId?.let {
            viewModel?.removeRoomBanner(
                it,
                context,
                UpdateRoomBannerRequest(
                    UpdateRoomBannerDetails(
                        details = UpdateRoomBannerRequestBody(coverImageUrl = "")
                    )
                )
            )
        }

    }

    private fun registerActivityResultListener() {
        imagePickerLauncher = this.parentFragment?.registerImagePicker {

            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            turnipBannerViewCallback?.onUploadingStarted()
            selectedImage = firstImage
            uploadBannerRequestData?.let { uploadBannerRequestData ->
                uploadBannerRequestData.clubId?.let {
                    viewModel?.getClubBannerUploadUrl(
                        ClubBannerUploadUrlRequest(
                            uploadBannerRequestData.mimeType,
                            uploadBannerRequestData.size,
                            "clubCover",
                            uploadBannerRequestData.clubId
                        )
                    )
                }
                uploadBannerRequestData.roomId?.let {
                    viewModel?.getRoomBannerUploadUrl(
                        RoomBannerUploadUrlRequest(
                            uploadBannerRequestData.mimeType,
                            uploadBannerRequestData.size,
                            "roomCover",
                            it
                        )
                    )
                }
            }
        }
    }

    data class BannerViewData(var coverImageUrl: String?)

    data class UploadBannerRequestData(
        val mimeType: String,
        val size: Long,
        val reason: String,
        val roomId: String?,
        val clubId: String?
    )

    interface TurnipBannerViewCallback {
        fun onUploadSuccessful()
        fun onRemoveSuccessful()
        fun onUploadFailed()
        fun onUploadingStarted()
    }

}
