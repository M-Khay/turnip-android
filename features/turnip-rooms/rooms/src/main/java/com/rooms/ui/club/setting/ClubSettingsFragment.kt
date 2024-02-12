package com.rooms.ui.club.setting

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CompoundButton
import android.widget.ImageView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentClubSettingsBinding
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.clubsettings.ClubDescription
import com.rooms.network.data.roomList.Room
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.Dialog.AllInterestListDialogFragment
import com.rooms.ui.bottomSheetDialog.createRoom.CreateNewRoomDialogFragment
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.room.bottomsheet.SwitchToPublicBottomSheet
import com.rooms.ui.settings.RoomSettingsFragment
import com.rooms.ui.widget.bannerView.TurnipBannerView
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.UserSelectedInterestListAdapter
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.util.Analytics
import com.rooms.util.RoomCommonUtil
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.auth.network.data.UserInterestObject
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.Constants.FEATURE_ZAPS
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.permission.util.PermissionsUtil.getStoragePermissionsNeededList
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.PermissionHelper
import java.io.File


class ClubSettingsFragment : BaseNavFragment(), CreateNewRoomDialogFragment.CreateNewRoomListener {

    private val viewModel: ClubDetailsViewModel by viewModels()
    private val clubSettingViewModel: ClubSettingsViewModel by viewModels()
    val homeZapSharedViewModel: HomeZapSharedViewModel by activityViewModels()
    private var clubDetails: ClubDetails? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var newClubImageUrl: String? = null
    val adapter = UserSelectedInterestListAdapter(emptyList<UserInterestObject>().toMutableList())

    var selectedImage: Image? = null

    val mBinding : FragmentClubSettingsBinding by viewBinding(
        FragmentClubSettingsBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedImage = firstImage
            RoomCommonUtil.getRequestBodyForClubImageUpload(
                requireContext(),
                selectedImage?.uri,
                "clubThumbnail",
                clubDetails?._id
            )?.let {
                clubSettingViewModel.getClubImageUploadUrl(it)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val data: StatefulResult<LiveEvent<ClubDetailsResponse>>? = viewModel.clubDetails.value

        mBinding.ivClubCover.initialize(this)
        if (data is Success) {
            clubDetails = data.data.peekContent().data
        }
        wireObservers()
        initListeners()
        if (clubDetails != null && (parentFragment?.parentFragment is ZapContainerFragment).not()) {
            initView()
            onClubDetailsFetched()
        } else {
            viewModel.getClubDetails(AuthPrefsUtil.getPrimaryClubId())
        }

    }

    private fun onClubDetailsFetched() {
        mBinding.ivClubCover.setDataAndListener(
            TurnipBannerView.BannerViewData(clubDetails?.details?.coverImageUrl),
            TurnipBannerView.UploadBannerRequestData(
                "image/jpeg",
                5000,
                "clubCover",
                null,
                clubDetails?._id
            ), turnipBannerViewCallback
        )
    }

    private fun initView() {
        if (clubDetails?.details?.coverImageUrl.isNullOrEmpty()) {
            mBinding.tvEditBanner.visibility = View.GONE
            mBinding.removeBanner.visibility = View.GONE
        }
        if (Prefs.getBoolean(FEATURE_ZAPS)) {
            mBinding.privateSwitchContainer.visibility = View.VISIBLE
        }
        mBinding.myInterestRV.adapter = adapter
        mBinding.myInterestRV.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        val userSelectedInterestList = homeZapSharedViewModel.getUserSelectedInterestList()
        if(UserUtil.hasZapFeatureFlagEnabled()) {
            mBinding.myInterestContainer.visibility = View.VISIBLE
            if (userSelectedInterestList.isNullOrEmpty().not()) {
                adapter.setUserSelectedInterestList(userSelectedInterestList!!)
                mBinding.myInterestRV.visibility = View.VISIBLE
                mBinding.editMyInterest.visibility = View.VISIBLE
                mBinding.addInterestContainer.visibility = View.GONE
            } else {
                mBinding.myInterestRV.visibility = View.GONE
                mBinding.editMyInterest.visibility = View.GONE
                mBinding.addInterestContainer.visibility = View.VISIBLE
            }
        }else{
            mBinding.myInterestContainer.visibility = View.GONE

        }
    }

    private fun initListeners() {
        mBinding.backIcon.setOnClickListener {
            findNavController().popBackStack()
        }

        mBinding.clubImage.setOnClickListener {
            onClubIconClicked()
        }

        mBinding.removeBanner.setOnClickListener {
            mBinding.ivClubCover.removeBanner()
        }

        mBinding.tvEditBanner.setOnClickListener {
            mBinding.ivClubCover.onBannerImageClicked()
        }
        mBinding.addInterestContainer.setOnClickListener {
            showAllInterestDialog()

        }

        mBinding.editMyInterest.setOnClickListener {
            showAllInterestDialog()

        }
    }

    private fun showAllInterestDialog() {
        val openTime = System.currentTimeMillis()

        val allInterestDialog = AllInterestListDialogFragment.newInstance(
            homeZapSharedViewModel.allInterestList?.data?.topics,
            null,
            true,
            true,

            object : AllInterestListDialogFragment.AllInterestDialogInterface {
                override fun onCompletedSelectingInterest(
                    allInterestSelectedByUserList: List<UserInterestObject>?,
                    newSelectedInterest: List<UserInterestObject>
                ) {
                    allInterestSelectedByUserList?.let {
                        homeZapSharedViewModel.setUserInterest(it)
                        if (allInterestSelectedByUserList.isNullOrEmpty().not()) {
                            adapter.setUserSelectedInterestList(allInterestSelectedByUserList)
                            mBinding.myInterestRV.visibility = View.VISIBLE
                            mBinding.editMyInterest.visibility = View.VISIBLE
                            mBinding.addInterestContainer.visibility = View.GONE
                        } else {
                            mBinding.myInterestRV.visibility = View.GONE
                            mBinding.editMyInterest.visibility = View.GONE
                            mBinding.addInterestContainer.visibility = View.VISIBLE
                        }
                    }
                    ZapEventTrackerHelper(context).trackInterestDetails(
                        allInterestSelectedByUserList?.toMutableList(),
                        newSelectedInterest,
                        0,
                        "profile_setting",
                        ZapType.USER_INTEREST_WIDGET.type,
                    )
                    logInterestWidgetDismissEvent(
                        0,
                        Analytics.CLICK_DONE_BUTTON,
                        allInterestSelectedByUserList?.toMutableList(),
                        openTime
                    )

                }

                override fun onCancelSelectingInterest(allInterestSelectedByUserList: List<UserInterestObject>?) {
                    logInterestWidgetDismissEvent(
                        0,
                        Analytics.CLICK_CROSS_BUTTON,
                        allInterestSelectedByUserList?.toMutableList(),
                        openTime
                    )

                }

            }
        ).apply {
            this.isCancelable = false
        }
        allInterestDialog.show(childFragmentManager, tag)

    }

    private fun logInterestWidgetDismissEvent(
        currentPosition: Int,
        dismissAction: String,
        allInterestSelectedByUserList: MutableList<UserInterestObject>?,
        time: Long?
    ) {
        ZapEventTrackerHelper(context).trackDismissWidget(
            ZapType.USER_INTEREST_WIDGET.type,
            currentPosition,
            "profile_setting",
            dismissAction,
            allInterestSelectedByUserList, time
        )
    }


    private val checkedChangeListener = CompoundButton.OnCheckedChangeListener { _, isChecked ->
        if (isChecked.not()) {
            onPublicProfileChecked()
        } else {
            updatePrivateDesc(true)
            updateClubDetails()
        }
    }

    private fun onPublicProfileChecked() {
        mBinding.privateClubSwitch.setOnCheckedChangeListener(null)
        mBinding.privateClubSwitch.isChecked = true
        mBinding.privateClubSwitch.setOnCheckedChangeListener(checkedChangeListener)
        updatePrivateDesc(true)
        SwitchToPublicBottomSheet.newInstance()
            .show(childFragmentManager, "SwitchToPublicBottomSheet")
    }

    private fun updatePrivateDesc(enabled: Boolean) {
        mBinding.privateClubDesc.text =
            getString(if (enabled) R.string.private_club_desc else R.string.public_club_desc)
    }

    private fun updateClubDetails() {
        val clubName = mBinding.clubName.text
        clubName?.let { clubName ->
            clubDetails?.let {
                clubSettingViewModel.updateClubDetails(
                    it._id,
                    requireContext(),
                    clubName.toString(),
                    newClubImageUrl?.split("?")?.get(0),
                    mBinding.privateClubSwitch.isChecked,
                    ClubDescription(mBinding.clubDesc.text.toString())
                )
            }
        }
    }

    private fun onClubIconClicked() {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                getStoragePermissionsNeededList()
            )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    getStoragePermissionsNeededList(),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require Storage permission to let you select thumbnail image from your phone",
                        it
                    ).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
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

    private fun wireObservers() {

        clubSettingViewModel.uploadImageUrl.observe(viewLifecycleOwner) {
            val selectedProfilePic = File(selectedImage?.path)
            newClubImageUrl = it.data?.uploadUrl
            clubSettingViewModel.uploadClubImage(newClubImageUrl, selectedProfilePic)
        }

        clubSettingViewModel.imageUploadResult.observe(viewLifecycleOwner) {
            if (it) {
                Glide.with(requireContext()).load(newClubImageUrl?.split("?")?.get(0))
                    .fitCenter()
                    .error(gg.turnip.streamer.R.drawable.ic_turnip_icon_rounded)
                    .transform(CenterCrop(), RoundedCorners(72))
                    .placeholder(gg.turnip.streamer.R.drawable.ic_turnip_icon_rounded)
                    .into(mBinding.clubImage as ImageView)
                updateClubDetails()
            }
        }
        viewModel.clubDetails.observe(
            /* owner = */ viewLifecycleOwner
        )
        /* observer = */ { state ->
            when (state) {
                is Success<LiveEvent<ClubDetailsResponse>> -> {
                    clubDetails = state.data.peekContent().data
                    initView()
                    onClubDetailsFetched()
                    onClubDataUpdated()
                }
                is Loading -> {
                    Log.d(RoomSettingsFragment.TAG, "room details Loading ")
                }
                is Failed -> {
                    Log.d(RoomSettingsFragment.TAG, "error api failed")
                }

                else -> {}
            }
        }

        clubSettingViewModel.clubDetailsUpdateResponse.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<ClubDetailsResponse> -> {
                    updateUserProfileOnMixPanel(state.data.data.name)
                    AuthPrefsUtil.updateClubInfo(
                        state.data.data.name,
                        state.data.data.thumbnailUrl,
                        state.data.data.clubToken
                    )
                }
                is Loading -> {
                    Log.d(RoomSettingsFragment.TAG, "club delete Loading ")
                }
                is Failed -> {
                    Log.d(RoomSettingsFragment.TAG, "club delete api failed")
                }

                else -> {}
            }
        }

    }

    private val turnipBannerViewCallback = object : TurnipBannerView.TurnipBannerViewCallback {
        override fun onUploadSuccessful() {
            mBinding.loadingView.visibility = View.GONE
            mBinding.tvEditBanner.visibility = View.VISIBLE
            mBinding.removeBanner.visibility = View.VISIBLE
        }

        override fun onRemoveSuccessful() {
            mBinding.tvEditBanner.visibility = View.GONE
            mBinding.removeBanner.visibility = View.GONE
            mBinding.loadingView.visibility = View.GONE
        }

        override fun onUploadFailed() {
            mBinding.loadingView.visibility = View.GONE

        }

        override fun onUploadingStarted() {
            mBinding.loadingView.visibility = View.VISIBLE
        }

    }

    private fun onClubDataUpdated() {
        clubDetails?.let {
            Glide.with(this).load(it.thumbnailUrl)
                .transform(CircleCrop())
                .into(mBinding.clubImage)
            mBinding.privateClubSwitch.isChecked = it.private
            updatePrivateDesc(it.private)
            mBinding.clubDesc.setText(it.details?.description)

            mBinding.clubName.onFocusChangeListener = focusChangeListener
            mBinding.clubDesc.onFocusChangeListener = focusChangeListener

            mBinding.clubName.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    s?.let {
                        mBinding.tvClubNameLength.text = "${it.length}/30"
                    }
                }

                override fun afterTextChanged(s: Editable?) {
                }

            })
            mBinding.clubName.text = it.name
            mBinding.privateClubSwitch.setOnCheckedChangeListener(checkedChangeListener)
        }
    }

    private val focusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
        if (hasFocus.not()) {
            updateClubDetails()
        }
    }

    override fun onNewRoomCreated(room: Room) {
        //  you don't have to do anything to handle this,
        // in case you need to listen to callback, use this interface method.

    }

    override fun startClubCreationFlow() {
        // Not required.
    }

    private fun updateUserProfileOnMixPanel(userName: String) {
        val userId = Prefs.getString(Constants.USER_ID)
        val userProperties = mutableMapOf<String, String?>()
        userProperties[Constants.NAME] = userName
        userProperties[Constants.USER_ID] = userId
        AnalyticsApiImpl.setMixPanelUserProperty(userProperties)
    }

    fun enablePublicConfirmed() {
        mBinding.privateClubSwitch.setOnCheckedChangeListener(null)
        mBinding.privateClubSwitch.isChecked = false
        updatePrivateDesc(false)
        mBinding.privateClubSwitch.setOnCheckedChangeListener(checkedChangeListener)
        updateClubDetails()
    }

}