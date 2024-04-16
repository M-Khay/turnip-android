package gg.turnip.android.ui.onBoarding

import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.esafirm.imagepicker.model.Image
import com.example.turnip_media_creator.view.fragment.AddOrPickFriendFragment
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.rooms.ui.views.listeners.TurnipSingleClickListener
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentAddProfilePictureBinding
import gg.turnip.android.ui.onBoarding.dialogbox.FaceDetectionErrorStateDialog
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.permission.util.PermissionsUtil
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.user.EditUserDetailsViewModel
import gg.turnip.streamer.utils.ImageUtil
import gg.turnip.streamer.utils.ImageUtil.getBitmapFromUri
import gg.turnip.streamer.utils.PermissionHelper
import java.io.File

class AddProfilePictureFragment : BaseOnboardingFragment(R.layout.fragment_add_profile_picture) {
    val editUserDetailsViewModel: EditUserDetailsViewModel by viewModels()
    
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    private var imagePickerLauncher: ImagePickerLauncher? = null
    var selectedImage: Image? = null
    private var newProfilePicUrl: String? = null
    var isSelectingProfilePicture = false
    val mBinding: FragmentAddProfilePictureBinding by viewBinding(
        FragmentAddProfilePictureBinding::bind
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            isSelectingProfilePicture = false
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            onImageSelectedForUpload(firstImage)
        }
    }
    
    private fun onImageSelectedForUpload(firstImage: Image) {
        selectedImage = firstImage
        onCameraImageSelected(selectedImage!!.uri)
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
                    .into(mBinding.selectedProfilePicture)
                userOnboardingViewModel.userselectedImage = true
                findNavController().navigate(R.id.action_addProfilePictureFragment_to_addBirthdayFragment)
            } else {
                Glide.with(requireContext()).asGif()
                    .load(R.drawable.random_profile_pic_gif)
                    .transform(CircleCrop())
                    .into(mBinding.selectedProfilePicture)
            }
        }
        
        if (OnboardingUtils.getUserAddedProfilePic().isNullOrEmpty().not()) {
            Glide.with(requireContext()).load(userOnboardingViewModel.selectedProfileImage)
                .transform(CircleCrop())
                .into(mBinding.selectedProfilePicture)
        } else {
            Glide.with(requireContext()).asGif()
                .load(R.drawable.random_profile_pic_gif)
                .transform(CircleCrop())
                .into(mBinding.selectedProfilePicture)
        }
        
        setupVieW()
        wireObservers()
        wireListener()
        trackPageViewEvent(AnalyticsConstants.TRACK_PROFILE_PICTURE_ONBOARDING_PAGE)
        
        
    }
    
    private fun onBackPressed() {
        findNavController().popBackStack()
    }
    
    override fun onStop() {
        super.onStop()
        if (isSelectingProfilePicture.not()) {
            val extraProperties = mutableMapOf<String, String>().apply {
                put(
                    "error_count",
                    userOnboardingViewModel.profilePictureUploadErrorCount.toString()
                )
            }
            trackPageViewEventDuration(
                AnalyticsConstants.TRACK_VIEW_PROFILE_PICTURE_ONBOARDING_PAGE,
                extraProperties
            )
        }
        
    }
    
    private fun wireListener() {
        mBinding.continueButton.setOnClickListener(object : TurnipSingleClickListener() {
            
            override fun performClick(v: View?) {
                
                mBinding.continueButton.isEnabled = false
                OnboardingUtils.saveUserAddedProfilePic(userOnboardingViewModel.getUserSelectedProfileImage())
                findNavController().navigate(R.id.action_addProfilePictureFragment_to_addBirthdayFragment)
            }
        })
        
        mBinding.selectPictureContainer.setOnClickListener {
            onGalleryIconClicked()
        }
        mBinding.selectedProfilePicture.setOnClickListener {
            onGalleryIconClicked()
        }
        
        mBinding.progressBarContiner.setOnClickListener {
            // do Nothing.
        }
        
        mBinding.backButton.setOnClickListener {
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
                
                else -> {}
            }
            
        }
        
        editUserDetailsViewModel.imageUploadResult.observe(viewLifecycleOwner) {
            if (it) {
                newProfilePicUrl = userOnboardingViewModel.uploadedImageUrl
                newProfilePicUrl?.let { OnboardingUtils.saveUserAddedProfilePic(it) }
                newProfilePicUrl?.let { userOnboardingViewModel.setSelectedProfileImage(it) }
                Glide.with(requireContext()).load(userOnboardingViewModel.selectedProfileImage)
                    .transform(CircleCrop())
                    .into(mBinding.selectedProfilePicture)
                userOnboardingViewModel.userselectedImage = true
                mBinding.continueButton.isEnabled = true
                hideImageUploadingView()
                mBinding.addProfilePictureBackground.setImageResource(R.drawable.added_profile_picture_background_image)
                mBinding.addProfilePictureBackgorund2.setImageResource(R.drawable.added_profile_picture_background_image_2)
                mBinding.addProfilePictureTitle.text = resources.getString(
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
            if (userOnboardingViewModel.userselectedImage.not()) {
                mBinding.continueButton.isEnabled = false
                Glide.with(requireContext()).asGif()
                    .load(R.drawable.random_profile_pic_gif)
                    .transform(CircleCrop())
                    .into(mBinding.selectedProfilePicture)
            } else {
                mBinding.continueButton.isEnabled = true
            }
        } catch (exception: Exception) {
            userOnboardingViewModel.setSelectedProfileImage("https://user-profile-prod.s3.ap-south-1.amazonaws.com/default/1.jpg")
        }
        
        if (userOnboardingViewModel.userselectedImage) {
            mBinding.addProfilePictureBackground.setImageResource(R.drawable.added_profile_picture_background_image)
            mBinding.addProfilePictureBackgorund2.setImageResource(R.drawable.added_profile_picture_background_image_2)
            mBinding.addProfilePictureTitle.text = resources.getString(
                R.string.added_profile_picture_title,
                userOnboardingViewModel.enteredProfileName
            )
        } else {
            mBinding.addProfilePictureBackground.setImageResource(R.drawable.add_profile_picture_background_image)
            mBinding.addProfilePictureBackgorund2.setImageResource(R.drawable.add_profile_picture_background_image_2)
            mBinding.addProfilePictureTitle.text =
                resources.getString(R.string.add_profile_picture_title)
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
            isSelectingProfilePicture = true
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
        mBinding.progressBar.visibility = View.VISIBLE
        mBinding.progressBarContiner.visibility = View.VISIBLE
    }
    
    fun hideImageUploadingView() {
        mBinding.progressBar.visibility = View.GONE
        mBinding.progressBarContiner.visibility = View.GONE
    }
    
    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }
    
    private fun onCameraImageSelected(uri: Uri) {
        Log.d(AddOrPickFriendFragment.TAG, "onCameraImageSelected: $uri")
        val bitmap = getBitmapFromUri(requireContext(), uri)
        if (bitmap != null) selectedImageAnalyser(bitmap, 0, uri)
    }
    
    private fun selectedImageAnalyser(bitmap: Bitmap, rotationDegree: Int, uri: Uri) {
        val mBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false)
        val inputImage = InputImage.fromBitmap(mBitmap, rotationDegree)
        val rotation = inputImage.rotationDegrees
        
        
        val highAccuracyOpts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .build()
        
        val faceDetector = FaceDetection.getClient(highAccuracyOpts)
        
        faceDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                if (faces.size == 1) {
                    initializeUpload()
                } else if (faces.size == 0) {
                    userOnboardingViewModel.profilePictureUploadErrorCount += 1
                    FaceDetectionErrorStateDialog(requireActivity()).showDialog(
                        false,
                        ::onGalleryIconClicked
                    )
                } else {
                    userOnboardingViewModel.profilePictureUploadErrorCount += 1
                    FaceDetectionErrorStateDialog(requireActivity()).showDialog(
                        true,
                        ::onGalleryIconClicked
                    )
                }
            }
            .addOnFailureListener {
                Log.d(
                    AddOrPickFriendFragment.TAG,
                    "selectedImageAnalyser: \n\t Cause: ${it.cause} \n\t Message: ${it.message}"
                )
            }
            .addOnCompleteListener {
                //mBinding.loadingView.visibility = View.GONE
            }
    }
    
    private fun initializeUpload() {
        ImageUtil.getRequestBodyForUpload(requireContext(), selectedImage?.uri, "profilePic")
            ?.let {
                userOnboardingViewModel.getProfileImageUploadUrl(requireActivity(), it)
                showImageUploadingView()
            }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            PermissionHelper.REQUEST_CODE_PERMISSION_READ_EXTERNAL_STORAGE -> {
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