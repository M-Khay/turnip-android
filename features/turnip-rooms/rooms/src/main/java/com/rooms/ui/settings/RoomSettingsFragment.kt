package com.rooms.ui.settings

import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomSettingsBinding
import com.rooms.ui.widget.bannerView.TurnipBannerView
import com.rooms.util.RoomCommonUtil
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.PermissionHelper
import java.io.File

class RoomSettingsFragment : Fragment(R.layout.fragment_room_settings) {

    private val viewModel: RoomSettingsViewModel by viewModels()
    private val args: RoomSettingsFragmentArgs by navArgs()

    private var roomName : String? = null
    private var privilegedChatDisable : Boolean? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null

    private var newRoomImageUrl :String?= null

    var selectedImage: Image? = null

    private val binding : FragmentRoomSettingsBinding by viewBinding(FragmentRoomSettingsBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedImage = firstImage
            RoomCommonUtil.getRequestBodyForRoomImageUpload(requireContext(), selectedImage?.uri,"roomThumbnail",  args.roomId)?.let {
                viewModel.getRoomImageUploadUrl(it)
            }

        }
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        populateRoomData()
        wireObservers()
        initListeners()

        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    if(binding.roomName.text.isNullOrEmpty()){
                        Toast.makeText(requireContext(),"Room name cannot be empty", Toast.LENGTH_SHORT).show()
                        return
                    }
                    updateRoomDetails()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)

        binding.ivRoomCover.initialize(this)
        binding.ivRoomCover.setDataAndListener(
            TurnipBannerView.BannerViewData(args.roomInfo.details?.coverImageUrl),
            TurnipBannerView.UploadBannerRequestData("image/jpeg",5000,"roomCover",   args.roomId,null),turnipBannerViewCallback)
        initViews()
    }

    private fun initViews() {
        if(args.roomInfo.details?.coverImageUrl.isNullOrEmpty()){
            binding.tvEditBanner.visibility = View.GONE
            binding.removeBanner.visibility = View.GONE
        }
    }


    private fun initListeners() {
        binding.backIcon.setOnClickListener {
            if(binding.roomName.text.isNullOrEmpty()){
                Toast.makeText(requireContext(),"Room name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            updateRoomDetails()
        }


        binding.roomImage.setOnClickListener {
            onRoomIconClicked()
        }

        binding.removeBanner.setOnClickListener{
            binding.ivRoomCover.removeBanner()
        }

        binding.tvEditBanner.setOnClickListener {
            binding.ivRoomCover.onBannerImageClicked()
        }


        binding.privilegedChatSwitch.setOnCheckedChangeListener { _, isChecked ->
            privilegedChatDisable  = isChecked
            binding.privilegedChatNote.text =
                requireContext().getString(if (isChecked) R.string.anyone_can_post_enable_note else R.string.anyone_can_post_disbale_note)
        }

        binding.roomName.addTextChangedListener(textWatcher)

    }

    private fun onRoomIconClicked() {

        val permissionsNeeded = PermissionsUtil.getStoragePermissionsNeededList()
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                permissionsNeeded
            )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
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

    private fun updateRoomDetails() {

            viewModel.updateRoomDetails(
                args.roomId,
                requireContext(),
               roomName?:"",
                newRoomImageUrl?.split("?")?.get(0),
                privilegedChatDisable?.not()?:false,

            )
    }


    private fun wireObservers() {

        viewModel.uploadImageUrl.observe(viewLifecycleOwner) {
            val selectedProfilePic =  File(selectedImage?.path)
            viewModel.uploadRoomImage(it.data?.uploadUrl,selectedProfilePic)

        }

        viewModel.imageUploadResult.observe(viewLifecycleOwner){
            if(it){
                newRoomImageUrl= viewModel.uploadImageUrl.value?.data?.uploadUrl
                Glide.with(requireContext()).load(newRoomImageUrl?.split("?")?.get(0))
                    .fitCenter()
                    .error(gg.turnip.streamer.R.drawable.ic_turnip_icon_rounded)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .transform(CenterCrop(), RoundedCorners(72))
                    .placeholder(gg.turnip.streamer.R.drawable.ic_turnip_icon_rounded)
                    .into(binding.roomImage)
            }
        }

        viewModel.roomDetailsUpdateResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        binding.loadingView.visibility = View.GONE
                        findNavController().popBackStack()
                    }
                    is Loading -> {
                        binding.loadingView.visibility = View.VISIBLE
                        Log.d(TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        binding.loadingView.visibility = View.GONE
                        Log.d(TAG, "room delete api failed")
                        Toast.makeText(requireContext(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show()
                        populateRoomData()
                    }

                    else -> {}
                }
            })

    }


    private fun populateRoomData() {
        binding.roomName.text = args.roomName
        Glide.with(this).load(args.thumbnail)
            .transform(CenterCrop(), RoundedCorners(96))
            .into(binding.roomImage)

        binding.privilegedChatSwitch.isChecked = args.privilegedMode.not()

        roomName = args.roomName
        privilegedChatDisable = args.privilegedMode.not()

    }

    companion object {
        const val TAG = "RoomSettingsFragment"
    }

    private val turnipBannerViewCallback = object : TurnipBannerView.TurnipBannerViewCallback{
        override fun onUploadSuccessful() {
            binding.fullScreenLoadingView.visibility = View.GONE
            binding.tvEditBanner.visibility = View.VISIBLE
            binding.removeBanner.visibility = View.VISIBLE

        }
        override fun onUploadFailed() {
            binding.fullScreenLoadingView.visibility = View.GONE

        }
        override fun onUploadingStarted() {
            binding.fullScreenLoadingView.visibility = View.VISIBLE
        }

        override fun onRemoveSuccessful() {
            binding.fullScreenLoadingView.visibility = View.GONE

            binding.tvEditBanner.visibility = View.GONE
            binding.removeBanner.visibility = View.GONE
        }

    }
    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        }

        override fun afterTextChanged(s: Editable?) {
            roomName =binding.roomName.text.toString()
        }

    }

}