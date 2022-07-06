package com.rooms.ui.settings

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.example.rooms_ui.R
import com.rooms.ui.customView.TurnipBannerView
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import com.rooms.util.RoomCommonUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.utils.ImageUtil
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.bottomsheet_create_new_room.*
import kotlinx.android.synthetic.main.fragment_club_settings.*
import kotlinx.android.synthetic.main.fragment_room_info.*
import kotlinx.android.synthetic.main.fragment_room_settings.*
import kotlinx.android.synthetic.main.fragment_room_settings.back_icon
import kotlinx.android.synthetic.main.fragment_room_settings.iv_room_cover
import kotlinx.android.synthetic.main.fragment_room_settings.loading_view
import kotlinx.android.synthetic.main.fragment_room_settings.privilegedChatNote
import kotlinx.android.synthetic.main.fragment_room_settings.privilegedChatSwitch
import kotlinx.android.synthetic.main.fragment_room_settings.remove_banner
import kotlinx.android.synthetic.main.fragment_room_settings.room_name
import kotlinx.android.synthetic.main.fragment_room_settings.tvEditBanner
import java.io.File

class RoomSettingsFragment : Fragment() {

    private val viewModel: RoomSettingsViewModel by viewModels()
    private val args: RoomSettingsFragmentArgs by navArgs()

    private var roomName : String? = null
    private var privilegedChatDisable : Boolean? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null

    private var newRoomImageUrl :String?= null

    var selectedImage: Image? = null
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
        return inflater.inflate(R.layout.fragment_room_settings, container, false)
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
                    if(room_name.text.isNullOrEmpty()){
                        Toast.makeText(requireContext(),"Room name cannot be empty", Toast.LENGTH_SHORT).show()
                        return
                    }
                    updateRoomDetails()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)

        iv_room_cover.initialize(this)
        iv_room_cover.setDataAndListener(TurnipBannerView.BannerViewData(args.roomInfo.details?.coverImageUrl),
            TurnipBannerView.UploadBannerRequestData("image/jpeg",5000,"roomCover",   args.roomId,null),turnipBannerViewCallback)
        initViews()
    }

    private fun initViews() {
        if(args.roomInfo?.details?.coverImageUrl == null){
            tvEditBanner.visibility = View.GONE
            remove_banner.visibility = View.GONE
        }
    }


    private fun initListeners() {
        back_icon.setOnClickListener {
            if(room_name.text.isNullOrEmpty()){
                Toast.makeText(requireContext(),"Room name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            updateRoomDetails()
        }


        room_image.setOnClickListener {
            onRoomIconClicked()
        }

        remove_banner.setOnClickListener{
            iv_room_cover.removeBanner()
        }

        tvEditBanner.setOnClickListener {
            iv_room_cover.onBannerImageClicked()
        }


        privilegedChatSwitch.setOnCheckedChangeListener { _, isChecked ->
            privilegedChatDisable  = isChecked
            privilegedChatNote.text =
                requireContext().getString(if (isChecked) R.string.anyone_can_post_enable_note else R.string.anyone_can_post_disbale_note)
        }

        room_name.addTextChangedListener(textWatcher)

    }

    private fun onRoomIconClicked() {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                listOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    listOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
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
                    .into(room_image as ImageView)
            }
        }

        viewModel.roomDetailsUpdateResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        loading_view.visibility = View.GONE
                        findNavController().popBackStack()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                        Log.d(TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        Log.d(TAG, "room delete api failed")
                        Toast.makeText(requireContext(), "Something went wrong, please try again", Toast.LENGTH_SHORT).show()
                        populateRoomData()
                    }
                }
            })

    }


    private fun populateRoomData() {
        room_name.text = args.roomName
        Glide.with(this).load(args.thumbnail)
            .transform(CenterCrop(), RoundedCorners(96))
            .into(room_image)

        privilegedChatSwitch.isChecked = args.privilegedMode.not()

        roomName = args.roomName
        privilegedChatDisable = args.privilegedMode.not()

    }

    companion object {
        const val TAG = "RoomSettingsFragment"
    }

    private val turnipBannerViewCallback = object : TurnipBannerView.TurnipBannerViewCallback{
        override fun onUploadSuccessful() {
            full_screen_loading_view.visibility = View.GONE
            tvEditBanner.visibility = View.VISIBLE
            remove_banner.visibility = View.VISIBLE

        }
        override fun onUploadFailed() {
            full_screen_loading_view.visibility = View.GONE

        }
        override fun onUploadingStarted() {
            full_screen_loading_view.visibility = View.VISIBLE
        }

        override fun onRemoveSuccessful() {
            full_screen_loading_view.visibility = View.GONE

            tvEditBanner.visibility = View.GONE
            remove_banner.visibility = View.GONE
        }

    }
    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        }

        override fun afterTextChanged(s: Editable?) {
            roomName =room_name.text.toString()
        }

    }

}