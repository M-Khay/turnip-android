package com.example.turnip_media_creator.view.fragment

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.RequiresApi
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.databinding.FragmentAddPickFriendBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.network.data.ContactListResponseBody
import com.example.turnip_media_creator.network.data.SelectFriendContactList
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.io.IOException

const val HEIGHT_PADDING_FACTOR_IMAGE = 0.4
const val WIDTH_PADDING_FACTOR_IMAGE = 0.2

class AddOrPickFriendFragment(val item: FaceItem, val profile: ContactList?, val coverId : String? = null) : DialogFragment() {

    private lateinit var mBinding : FragmentAddPickFriendBinding
    private var selectContactListAdapter: SelectFriendAdapter? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    var pageViewTimeStamp : Long? = null


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(inflater,R.layout.fragment_add_pick_friend,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        pageViewTimeStamp = System.currentTimeMillis()

        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        initImagePicker()
        wireListener()
        wireObserver()
        profile?.let {
            onUserSelected(it)
        }
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(getPageType())
    }

    private fun initImagePicker() {
        imagePickerLauncher = registerImagePicker {
            if (it.isNotEmpty()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    onCameraImageSelected(
                        it[0].uri
                    )
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun onCameraImageSelected(uri: Uri) {
        mBinding.loadingView.visibility = View.VISIBLE
        Log.d(TAG, "onCameraImageSelected: $uri")
        val bitmap = getBitmapFromUri(uri)

        val inputStream = requireActivity().contentResolver.openInputStream(uri)
        val exif = ExifInterface(inputStream!!)
        val rotation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val rotationInDegrees: Int = exifToDegrees(rotation)
        inputStream.close()
        Log.d(TAG, "onActivityResult: rotation: $rotation")

        if (bitmap != null) selectedImageAnalyser(bitmap, 0)
    }

    private fun exifToDegrees(exifOrientation: Int): Int {
        return when (exifOrientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> {
                90
            }
            ExifInterface.ORIENTATION_ROTATE_180 -> {
                180
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> {
                270
            }
            else -> 0
        }
    }


    private fun getBitmapFromUri(uri: Uri): Bitmap? {
        var bitmap: Bitmap? = null
        try {
            bitmap = if (Build.VERSION.SDK_INT > Build.VERSION_CODES.O_MR1) {
                val source = ImageDecoder.createSource(
                    requireActivity().contentResolver, uri
                )
                ImageDecoder.decodeBitmap(source)
            } else {
                MediaStore.Images.Media.getBitmap(requireActivity().contentResolver, uri)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return bitmap
    }

    private fun selectedImageAnalyser(bitmap: Bitmap, rotationDegree: Int) {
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
                val allFaceBitmaps : MutableList<Bitmap> = mutableListOf()
                if (faces.isNotEmpty()){
                    faces.forEach {face ->
                        allFaceBitmaps.add(cropToBox(bitmap,face.boundingBox,0))
                    }
                    showScannedFace(allFaceBitmaps, bitmap)
                } else{
                    showNoFaceDetected(bitmap)
                    Log.d(TAG, "selectedImageAnalyser: face can not identified")
                }
            }
            .addOnFailureListener { Log.d(TAG, "selectedImageAnalyser: \n\t Cause: ${it.cause} \n\t Message: ${it.message}") }
            .addOnCompleteListener {
                mBinding.loadingView.visibility = View.GONE
            }
    }

    private fun showNoFaceDetected(bitmap: Bitmap) {
        NoFaceDetectedDialogFragment(bitmap).show(childFragmentManager,"NoFaceDetectedDialog")
    }

    private fun cropToBox(bitmap: Bitmap, boundingBox: Rect, rotation: Int): Bitmap {
        val changeWidth = (boundingBox.width() * WIDTH_PADDING_FACTOR_IMAGE).toInt()
        val changeHeight = (boundingBox.height() * HEIGHT_PADDING_FACTOR_IMAGE).toInt()
        val startingX = Math.max(boundingBox.left - changeWidth,rotation)
        val startingY = Math.max(boundingBox.top - changeHeight,rotation)
        val croppedBmp: Bitmap = Bitmap.createBitmap(
            bitmap,
            startingX,
            startingY,
            (boundingBox.width() + 2 * changeWidth).coerceAtMost(bitmap.width - startingX),
            (boundingBox.height() + 2 * changeHeight).coerceAtMost(bitmap.height - startingY),
        )
        return croppedBmp
    }

    private fun showScannedFace(croppedFace: MutableList<Bitmap>, bitmap: Bitmap) {
        (requireActivity() as AICoverCreatorActivity).onPersonSelected(selectedUser!!,croppedFace,item, bitmap)
        logViewPageEvent(false,selectedUser?.profileId != null, contactProperties = selectedUser?.toString() ?: "",
            contactType = if (AuthPrefsUtil.getPrimaryClubId() == selectedUser?.profileId) "self" else "friends")
        dismiss()
    }


    override fun onStart() {
        super.onStart()
        val dialog = dialog
        if (dialog != null) {
            val width = ViewGroup.LayoutParams.MATCH_PARENT
            val height = ViewGroup.LayoutParams.MATCH_PARENT
            dialog.window!!.setLayout(width, height)
        }
    }

    private fun setupView() {
        mBinding.inviteContactsRV.layoutManager = LinearLayoutManager(
            requireContext(),
            RecyclerView.VERTICAL, false
        )
    }

    private fun getAddPickFriendViewModel() : AddPickFriendViewModel = (requireActivity() as AICoverCreatorActivity).selectContactsViewModel

    private fun wireListener() {
        mBinding.backIcon.setOnClickListener {
            dismiss()
            logViewPageEvent(true,false, contactProperties =  "", contactType = "")
        }
        mBinding.searchTextView?.textChanges()?.debounce(400)
            ?.onEach { searchedText ->
                if (searchedText.isNullOrBlank().not()) {
                    mBinding.seperator.visibility = View.GONE
                    mBinding.searchResultHeader.visibility = View.VISIBLE
                    mBinding.clearSearch.visibility = View.VISIBLE
                    //inviteAll?.visibility = View.GONE

                    val inviteContacts = getAddPickFriendViewModel().receivedInviteContactList
                    val searchedInviteContacts: MutableList<ContactList> =
                        emptyList<ContactList>().toMutableList()
                    inviteContacts?.forEachIndexed { index, contact ->
                        if (contact.name.contains(searchedText!!,true)) {
                            searchedInviteContacts.add(contact)
                        }
                    }
                    if (searchedInviteContacts.isEmpty()) {
                        mBinding.inviteContactsRV.visibility = View.GONE
                        mBinding.emptyResultsView.visibility = View.VISIBLE
                        mBinding.internetError.visibility = View.GONE
                    } else {
                        mBinding.emptyResultsView.visibility = View.GONE
                        mBinding.inviteContactsRV.visibility = View.VISIBLE
                    }

                    selectContactListAdapter?.setSearchedInviteContactList(searchedInviteContacts)

                } else {
                    removeSearchedResultView()
                }
            }?.launchIn(lifecycleScope)

        mBinding.clearSearch.setOnClickListener {
            removeSearchedResultView()
        }
    }

    private fun removeSearchedResultView() {
        mBinding.inviteContactsRV.visibility = View.VISIBLE
        getAddPickFriendViewModel().receivedInviteContactList?.toMutableList()
            ?.let { selectContactListAdapter?.setSearchedInviteContactList(it) }
        mBinding.emptyResultsView.visibility = View.GONE
        mBinding.searchResultHeader.visibility = View.GONE
        mBinding.clearSearch.visibility = View.GONE
        //inviteAll?.visibility = View.VISIBLE
        mBinding.seperator.visibility = View.VISIBLE
        mBinding.searchTextView.text.clear()

    }

    private fun wireObserver() {
        getAddPickFriendViewModel().inviteContactList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<SelectFriendContactList>> -> {
                    mBinding.loadingView.visibility = View.GONE
                    mBinding.internetError.visibility = View.GONE
                        it.data.peekContent().let {
                        setupView()
                        val newContactList = addSelfToContacts(it.data)
                        getAddPickFriendViewModel().receivedInviteContactList = newContactList;
                        // set invite contact list to adapter.
                        selectContactListAdapter = SelectFriendAdapter(
                            newContactList.toMutableList(),
                            object : OnItemClickListener<ContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: ContactList
                                ) {
                                    onUserSelected(data)
                                }

                            },AuthPrefsUtil.getPrimaryClubId())
                        mBinding.inviteContactsRV.adapter = selectContactListAdapter

                    }
                }
                is Loading -> {
                    mBinding.loadingView.visibility = View.VISIBLE

                }

                is Failed -> {
                    mBinding.loadingView.visibility = View.GONE
                    mBinding.internetError.visibility = View.VISIBLE
                }

                else -> {}
            }
        }
    }

    private fun addSelfToContacts(it: ContactListResponseBody): List<ContactList> {
        val newList : MutableList<ContactList> = mutableListOf()
        val sorted = it.contacts.sortedByDescending { it.priority }
        newList.add(ContactList(AuthPrefsUtil.getPrimaryClubId(),AuthPrefsUtil.getPhoneNumber(),AuthPrefsUtil.getUserId(),System.currentTimeMillis().toString(),
            true,AuthPrefsUtil.getPrimaryClubName(),0,true,
            "following","following",false,true,
            AuthPrefsUtil.getPrimaryClubId(),it.userUploadedImage))
        newList.addAll(sorted)
        return newList
    }

    private var selectedUser : ContactList? = null

    private fun onUserSelected(data: ContactList) {
        selectedUser = data
        if (data.userUploadedImage.isNullOrEmpty()) {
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
                    isIncludeVideo = false
                    // done button text
                }
            )
        } else {
            (requireActivity() as AICoverCreatorActivity).onPreExistingMediaExist(selectedUser!!,item)
            logViewPageEvent(false,selectedUser?.userId != null, contactProperties = selectedUser?.toString() ?: "",
                contactType = if (AuthPrefsUtil.getUserId() == selectedUser?.userId) "self" else "friends")
            dismiss()
        }
    }

    private fun logViewPageEvent(pageDismiss : Boolean, existingUser : Boolean, contactProperties : String, contactType : String ) {
        pageViewTimeStamp?.let {
            MediaCreatorEventLogger(requireContext()).trackPageViewDuration("view_select_contact_page",it,
                mutableMapOf<String, String>().apply {
                    put("cover_id",coverId ?: "")
                    put("page_dismiss",if (pageDismiss) "true" else "false")
                    put("existing_user", if (existingUser) "true" else "false")
                    put("contact_type",contactType)
                    put("contact_properties",contactProperties)
                }
            )
        }
    }

    private fun getPageType() = "select_contacts_page"

    companion object {
        const val TAG = "AddOrPickFriend"
    }
}