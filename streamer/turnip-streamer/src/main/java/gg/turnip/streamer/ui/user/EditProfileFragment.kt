package gg.turnip.streamer.ui.user

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.esafirm.imagepicker.features.*
import com.esafirm.imagepicker.model.Image
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.MessageStatus
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.network.data.UpdateUserRequest
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.gameSelect.MeData
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamMeDataResponse
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.bottomSheet.ThumbnailChangeRemoveBottomSheet
import gg.turnip.streamer.utils.*
import kotlinx.android.synthetic.main.fragment_edit_profile.*
import java.io.File

class EditProfileFragment : BaseNavFragment() {

    val editProfileViewModel: EditProfileViewModel by viewModels()
    private var imagePickerLauncher: ImagePickerLauncher? = null
    private var newProfilePicUrl :String?= null

    var selectedImage: Image? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        imagePickerLauncher = registerImagePicker {
            val firstImage = it.firstOrNull() ?: return@registerImagePicker
            selectedImage = firstImage
            loading_view.visibility = View.VISIBLE
            ImageUtil.getRequestBodyForUpload(requireContext(), selectedImage?.uri,"profilePic")?.let {
                editProfileViewModel.getProfileImageUploadUrl(it)
            }

        }
    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        wireObservers()
        setupInitialView()
    }

    private fun wireObservers() {

        editProfileViewModel.uploadImageUrl.observe(viewLifecycleOwner) {
            val selectedProfilePic =  File(selectedImage?.path)
            editProfileViewModel.uploadProfileImage(it.data?.uploadUrl,selectedProfilePic)

        }

        editProfileViewModel.imageUploadResult.observe(viewLifecycleOwner){
            if(it){
                newProfilePicUrl= editProfileViewModel.uploadImageUrl.value?.data?.uploadUrl
                loading_view.visibility = View.GONE

                Glide.with(requireContext()).load(newProfilePicUrl?.split("?")?.get(0))
                    .fitCenter()
                    .error(R.drawable.ic_turnip_icon_rounded)
                    .transform(CenterCrop(), RoundedCorners(72))
                    .placeholder(R.drawable.ic_turnip_icon_rounded)
                    .into(ivProfilePic as ImageView)
            }
        }
        editProfileViewModel.updatedUser.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<StreamMeDataResponse> -> {
                    updateUserDataInPrefs(it.data.data)
                    loading_view.visibility = View.GONE
                    Log.d("EditProfileFragment","User Name: " + Prefs.getString(Constants.USER_NAME))
                    findNavController().navigateUp()
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                }
                is Failed -> {
                    loading_view.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Something went wrong, Please try again later",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })
    }

    private fun updateUserDataInPrefs(userData: MeData) {
        userData.firstName?.let {
          val firstNameStored =  Prefs.putStringSynchronously(Constants.USER_NAME, userData.firstName + " " + userData.lastName)
        }
        Prefs.putString(Constants.ACCESS_TOKEN, userData.accessToken)
        Prefs.putString(Constants.PROFILE_PIC, userData.profilePicUrl?:"")

    }

    private fun wireListeners() {
        ivBack.setOnClickListener { view ->
            ivBack.hideKeyboard()
            updateUserAndGoBack()

        }

        ivProfilePic.setOnClickListener {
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
                        theme = R.style.ImageSelectorTheme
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

    }


    override fun onBackPressed() {
        updateUserAndGoBack()
    }

    private fun updateUserAndGoBack() {
        if (tvUserName.text?.trim().isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Name field Cannot be empty", Toast.LENGTH_SHORT)
                .show()
            return
        }
        val enteredUserName = tvUserName.text?.trim().toString().split(" ")
        var firstName = ""
        var lastName = ""

        if (enteredUserName.size == 1) {
            firstName = enteredUserName[0]
        } else {
            for (i in enteredUserName.indices) {
                if (i == enteredUserName.size - 1) {
                    lastName = enteredUserName[i]
                } else {
                    if (i == 0)
                        firstName += enteredUserName[i]
                    else {
                        firstName += " " + enteredUserName[i]

                    }
                }
            }
        }
        editProfileViewModel.updateUserProfile(UpdateUserRequest(firstName, lastName,newProfilePicUrl?.split("?")?.get(0)))
    }


    private fun setupInitialView() {
        val userName =
            Prefs.getString(Constants.USER_NAME, "")
        userName?.trim()
        val profilePicUrl = Prefs.getString(Constants.PROFILE_PIC)
        tvUserName.setText(userName)
        Glide.with(requireContext()).load(profilePicUrl)
            .fitCenter()
            .error(R.drawable.ic_turnip_icon_rounded)
            .transform(CenterCrop(), RoundedCorners(72))
            .placeholder(R.drawable.ic_turnip_icon_rounded)
            .into(ivProfilePic as ImageView)
    }

    companion object {
        @JvmStatic
        fun newInstance() = EditProfileFragment()
    }

    private fun ImageView.hideKeyboard(
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            context,
            Constants.Analytics.REPLY_TO_CHAT
        )
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(this.windowToken, 0)
    }
}