package gg.turnip.android.ui.onBoarding

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import com.google.gson.Gson
import com.rooms.ui.views.listeners.TurnipSingleClickListener
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.DefaultProfileImageList
import gg.turnip.android.network.data.onboarding.OnboardUserResponse
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.AppRemoteConfigHelper
import gg.turnip.android.util.KEY_DEFAULT_PROFILE_IMAGE_LIST
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.AuthUtils
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.user.EditUserDetailsViewModel
import gg.turnip.streamer.utils.ImageUtil
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_add_profile_picture.*
import kotlinx.android.synthetic.main.fragment_add_profile_picture.back_button
import kotlinx.android.synthetic.main.fragment_add_profile_picture.continue_button
import kotlinx.android.synthetic.main.fragment_add_profile_picture.login_flow
import java.io.File
import kotlin.random.Random

class AddProfilePictureFragment : Fragment() {
    val editUserDetailsViewModel: EditUserDetailsViewModel by viewModels()

    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private var imagePickerLauncher: ImagePickerLauncher? = null
    var selectedImage: Image? = null
    private var newProfilePicUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedImage = firstImage
            ImageUtil.getRequestBodyForUpload(requireContext(), selectedImage?.uri, "profilePic")
                ?.let {
                    userOnboardingViewModel.getProfileImageUploadUrl(requireContext(), it)
                    showImageUploadingView()
                }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_profile_picture, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        OnboardingUtils.getUserAddedProfilePicOnlyOnce()?.let {
            if (it.isNotEmpty()) {
                userOnboardingViewModel.setSelectedProfileImage(it)
                Glide.with(requireContext()).load(userOnboardingViewModel.selectedProfileImage)
                    .transform(CircleCrop())
                    .into(selected_profile_picture)
                userOnboardingViewModel.userselectedImage = true
                findNavController().navigate(R.id.action_addProfilePictureFragment_to_addBirthdayFragment)
            }else{
                Glide.with(requireContext()).asGif()
                    .load(R.drawable.random_profile_pic_gif)
                    .transform(CircleCrop())
                    .into(selected_profile_picture)
            }
        }

        if (OnboardingUtils.getUserAddedProfilePic().isNullOrEmpty().not()) {
            Glide.with(requireContext()).load(userOnboardingViewModel.selectedProfileImage)
                .transform(CircleCrop())
                .into(selected_profile_picture)
        }else{
            Glide.with(requireContext()).asGif()
                .load(R.drawable.random_profile_pic_gif)
                .transform(CircleCrop())
                .into(selected_profile_picture)
        }

        setupVieW()
        wireObservers()
        wireListener()


    }

    private fun onBackPressed() {
        findNavController().popBackStack()
    }

    private fun wireListener() {
        login_flow.setOnClickListener {
            initiateLogin(true)
        }

        continue_button.setOnClickListener(object : TurnipSingleClickListener() {
            override fun performClick(v: View?) {
                continue_button.isEnabled = false
                OnboardingUtils.saveUserAddedProfilePic(userOnboardingViewModel.getUserSelectedProfileImage())
                findNavController().navigate(R.id.action_addProfilePictureFragment_to_addBirthdayFragment)
            }
        })

        select_picture_container.setOnClickListener {
            onGalleryIconClicked()
        }
        selected_profile_picture.setOnClickListener {
            onGalleryIconClicked()
        }

        progress_bar_continer.setOnClickListener {
            // do Nothing.
        }

        back_button.setOnClickListener {
            onBackPressed()
        }
    }

    private fun wireObservers() {

        userOnboardingViewModel.uploadImageUrl.observe(viewLifecycleOwner) {
            when (it) {
                is Success<GetOverlayUrlResponse> -> {
                    selectedImage?.let { selectedImage ->
                        val selectedProfilePic = File(selectedImage?.path)
                        userOnboardingViewModel.uploadedImageUrl =
                            it.data?.data?.uploadUrl?.split("?")?.get(0)
                        editUserDetailsViewModel.uploadProfileImage(
                            it.data?.data?.uploadUrl,
                            selectedProfilePic
                        )
                    }

                }
                is Loading -> {
                }
                is Failed -> {
                    hideImageUploadingView()
                }
            }

        }

        editUserDetailsViewModel.imageUploadResult.observe(viewLifecycleOwner) {
            if (it) {
                newProfilePicUrl = userOnboardingViewModel.uploadedImageUrl
                newProfilePicUrl?.let { OnboardingUtils.saveUserAddedProfilePic(it) }
                newProfilePicUrl?.let { userOnboardingViewModel.setSelectedProfileImage(it) }
                Glide.with(requireContext()).load(userOnboardingViewModel.selectedProfileImage)
                    .transform(CircleCrop())
                    .into(selected_profile_picture)
                userOnboardingViewModel.userselectedImage = true
                continue_button.isEnabled = true
                hideImageUploadingView()
                add_profile_picture_background.setImageResource(R.drawable.added_profile_picture_background_image)
                add_profile_picture_backgorund_2.setImageResource(R.drawable.added_profile_picture_background_image_2)
                add_profile_picture_title.text = resources.getString(
                    R.string.added_profile_picture_title,
                    userOnboardingViewModel.enteredProfileName
                )
            } else {
                hideImageUploadingView()
            }
        }
    }

    private fun setupVieW() {
        try {
//            val defaultProfileImageList =
//                AppRemoteConfigHelper.getString(KEY_DEFAULT_PROFILE_IMAGE_LIST)
//            val profileImageList =
//                Gson().fromJson(defaultProfileImageList, DefaultProfileImageList::class.java)
//            val selectRandomUserImage =
//                Random.nextInt(0, profileImageList.defaultProfileImages.size)

            if (userOnboardingViewModel.userselectedImage.not()) {
                continue_button.isEnabled = false
                Glide.with(requireContext()).asGif()
                    .load(R.drawable.random_profile_pic_gif)
                    .transform(CircleCrop())
                    .into(selected_profile_picture)
//                userOnboardingViewModel.setRandomProfileImage(profileImageList.defaultProfileImages[selectRandomUserImage])
            } else {
                continue_button.isEnabled = true
//                Glide.with(requireContext()).load(userOnboardingViewModel.selectedProfileImage)
//                    .transform(CircleCrop())
//                    .into(selected_profile_picture)
            }
        } catch (exception: Exception) {
            userOnboardingViewModel.setSelectedProfileImage("https://user-profile-prod.s3.ap-south-1.amazonaws.com/default/1.jpg")
        }

        if (userOnboardingViewModel.userselectedImage) {
            add_profile_picture_background.setImageResource(R.drawable.added_profile_picture_background_image)
            add_profile_picture_backgorund_2.setImageResource(R.drawable.added_profile_picture_background_image_2)
            add_profile_picture_title.text = resources.getString(
                R.string.added_profile_picture_title,
                userOnboardingViewModel.enteredProfileName
            )
        } else {
            add_profile_picture_background.setImageResource(R.drawable.add_profile_picture_background_image)
            add_profile_picture_backgorund_2.setImageResource(R.drawable.add_profile_picture_background_image_2)
            add_profile_picture_title.text = resources.getString(R.string.add_profile_picture_title)
        }

    }

    private fun onGalleryIconClicked() {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                PermissionsUtil.getStoragePermissionsNeededList()
            )
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    this,
                    PermissionsUtil.getStoragePermissionsNeededList(),
                    PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require Read External Storage permission to let you select thumbnail image from your phone",
                        it
                    ).show(
                        this.childFragmentManager,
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

    fun showImageUploadingView() {
        progressBar.visibility = View.VISIBLE
        progress_bar_continer.visibility = View.VISIBLE
    }

    fun hideImageUploadingView() {
        progressBar.visibility = View.GONE
        progress_bar_continer.visibility = View.GONE
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE-> {
                var allPermissionGranted: Boolean = true
                for (result in grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        allPermissionGranted = false
                        break
                    }
                }
                if (allPermissionGranted) {
                    onGalleryIconClicked()
                }
            }
            else -> {
                super.onRequestPermissionsResult(requestCode, permissions, grantResults)
            }
        }

    }

    companion object {
        @JvmStatic
        fun newInstance() =
            AddProfilePictureFragment()
    }
}