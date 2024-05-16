package com.example.turnip_media_creator.view.activity

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.view.children
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import com.appsflyer.AppsFlyerLib
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions.bitmapTransform
import com.esafirm.imagepicker.features.ImagePickerConfig
import com.esafirm.imagepicker.features.ImagePickerLauncher
import com.esafirm.imagepicker.features.ImagePickerMode
import com.esafirm.imagepicker.features.ReturnMode
import com.esafirm.imagepicker.features.registerImagePicker
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.AICoverZapInfo
import com.example.turnip_media_creator.data.AiProperties
import com.example.turnip_media_creator.data.CoverDetailsResponse
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.data.FaceUploadData
import com.example.turnip_media_creator.databinding.ActivityAiCoverBinding
import com.example.turnip_media_creator.network.LiveEvent
import com.example.turnip_media_creator.network.Loading
import com.example.turnip_media_creator.network.Success
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.network.data.ValidateCoverData
import com.example.turnip_media_creator.network.data.ValidateCoverResponse
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.util.MediaUtil
import com.example.turnip_media_creator.view.bitmapToFileLocal
import com.example.turnip_media_creator.view.bottomsheet.SelectRemoveOptionBottomsheet
import com.example.turnip_media_creator.view.fragment.AddOrPickFriendFragment
import com.example.turnip_media_creator.view.fragment.AddPickFriendViewModel
import com.example.turnip_media_creator.view.fragment.HEIGHT_PADDING_FACTOR_IMAGE
import com.example.turnip_media_creator.view.fragment.IdentifyUserFragment
import com.example.turnip_media_creator.view.fragment.NoFaceDetectedDialogFragment
import com.example.turnip_media_creator.view.fragment.WIDTH_PADDING_FACTOR_IMAGE
import com.example.turnip_media_creator.view.payments.GetProDialogFragment
import com.example.turnip_media_creator.view.payments.GetProViewModel
import com.example.turnip_media_creator.view.payments.PaymentStatusDialogFragment
import com.google.gson.Gson
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.turnipstyle.UiUtil.dpToPx
import gg.turnip.auth.util.AuthPrefsUtil
import jp.wasabeef.glide.transformations.BlurTransformation
import java.io.IOException

const val BLUR_RADIUS_COVER = 200
const val SKU_TYPE_AI_COVERS = "aiCovers"

class AICoverCreatorActivity : FragmentActivity() {

    lateinit var mBinding : ActivityAiCoverBinding
    var properties : AiProperties? = null
    lateinit var coverId : String
    lateinit var categoryId : String
    lateinit var coverType : String
    lateinit var coverUrl : String
    lateinit var coverThumbnail : String
    var parentZapBackId : String? = null
    val selectedFacePairs : MutableList<Pair<FaceUploadData,String>> = mutableListOf()
    val selectedUsers : MutableList<ContactList> = mutableListOf()
    val selectContactsViewModel: AddPickFriendViewModel by viewModels()
    val viewModel : GetProViewModel by viewModels()
    var validateCoverData : ValidateCoverData? = null
    var pageViewTimeStamp : Long? = null
    private var imagePickerLauncher: ImagePickerLauncher? = null
    val aiCoverCreatorViewModel: AICoverCreatorViewModel by viewModels()
    var selectedDataForImagePicker : Pair<ContactList,FaceItem>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this,R.layout.activity_ai_cover)
        setContentView(mBinding.root)
        pageViewTimeStamp = System.currentTimeMillis()
        coverId = intent.extras?.getString("coverId") ?: ""
        properties = intent.extras?.getParcelable("data")
        categoryId = intent.extras?.getString("categoryId") ?: ""
        coverType = intent.extras?.getString(MediaCreatorActivity.COVER_TYPE) ?: ""
        coverUrl = intent.extras?.getString(MediaCreatorActivity.COVER_URL) ?: ""
        coverThumbnail = intent.extras?.getString(MediaCreatorActivity.COVER_THUMBNAIL_URL)?:""
        parentZapBackId = intent.extras?.getString(MediaCreatorActivity.PARENT_ZAP_BACK_ID)
        viewModel.getSkuForType(this,SKU_TYPE_AI_COVERS)
        viewModel.validateCover(this,coverId)
        if(properties!=null) {
            setUpView(properties)
            stopLoadingEffectWithShimmer()
        }else{
            coverId = intent.extras?.getString("coverId") ?: ""
        wireObserver()
        aiCoverCreatorViewModel.getCoverDetails(coverId,baseContext)
        }
        selectContactsViewModel.getSelectContactList(this)
        logPageView()
        initImagePicker()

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

    private fun logPageView() {
        MediaCreatorEventLogger(this).trackPageViewEvent(getPageType())
    }

    private fun wireObserver() {
        aiCoverCreatorViewModel.coverDetails.observe(this) {
            when (it) {
                is Success<CoverDetailsResponse> -> {
                    stopLoadingEffectWithShimmer()
                    properties = it.data.data.aiProperties
                    coverId = intent.extras?.getString("coverId") ?: ""
                    categoryId = intent.extras?.getString("categoryId") ?: ""
                    coverType = it.data.data.coverType
                    coverUrl = it.data.data.url
                    coverThumbnail = it.data.data.thumbnailUrl
                    setUpView(properties)
                }
                is Loading->{
                    showLoadingEffectWithShimmer()
                }
                else -> {}
            }
        }
    }

    private fun setUpView(properties: AiProperties?) {
        properties?.let {
            Glide.with(baseContext).load(coverUrl).transform(RoundedCorners(dpToPx(16f,this))).into(mBinding.coverImage)
            Glide.with(baseContext).load(coverUrl).apply(bitmapTransform( BlurTransformation(BLUR_RADIUS_COVER))).into(mBinding.backgroundImage)
            addViewForCharacterSelection(it.faceList)
            mBinding.createCta.setOnClickListener {
                onCreateFantasyClicked()
            }

            if (properties.faceList.size == 1) {
                mBinding.descText.text = getString(R.string.desc_single_face)
            }
        }
        mBinding.backButton.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
            MediaCreatorEventLogger(this).trackClickEvent(getPageType(),"click_dismiss_ai_creation_page")
        }

        viewModel.validateCoverData.observe(this) {
            if (it is Success<LiveEvent<ValidateCoverResponse>>) {
                it.data.getContentIfNotHandled()?.let {
                    validateCoverData = it.data
                }
            } else if (it is Loading) {
                validateCoverData = null
            }
        }
    }

    fun onCreateFantasyClicked() {
        if (validateCoverData == null) {
            Toast.makeText(this,getString(R.string.validating_cover),Toast.LENGTH_SHORT).show()
            return
        } else if (AuthPrefsUtil.isPrimaryClubAiSubscribed().not() && validateCoverData?.requiresPayment == true) {
            GetProDialogFragment(getPageType(),analyticsProperties = mutableMapOf<String, String>().apply {
                put("cover_id", coverId)
                put("cover_category_id", categoryId)
                properties?.let {
                    put("max_face_count", it.faceList.size.toString())
                    put("min_face_count", it.minimumCount.toString())
                }
            }).show(supportFragmentManager,"GetProDialogFragment")
            return
        } else {
            MediaCreatorEventLogger(this).trackClickEvent(getPageType(),"click_ai_generate_button",
                mutableMapOf<String, String>().apply {
                    put("cover_id", coverId)
                    properties?.let {
                        put("max_face_count", it.faceList.size.toString())
                        put("min_face_count", it.minimumCount.toString())
                    }
                    put("added_face_count", selectedFacePairs.size.toString())
                })
            AppsFlyerLib.getInstance().logEvent(baseContext, "af_click_ai_generate", null);
            val eventParameters11 =  HashMap<String, Any>();
            eventParameters11["af_convert_event"] = "click_ai_generate_button"
            AppsFlyerLib.getInstance().logEvent(applicationContext, "af_click_to_convert", eventParameters11);
            startFantasyCreation()
        }
    }

    fun showProPurchaseStatus( isCancelled : Boolean) {
        PaymentStatusDialogFragment(isCancelled).show(supportFragmentManager,"PaymentStatusDialogFragment")
    }

    private fun addViewForCharacterSelection(faceList: List<FaceItem>) {
        faceList.forEach {face ->
            val view = layoutInflater.inflate( R.layout.item_face_selection,mBinding.faceSelectionContainer, false)
            if (face.name.isNullOrEmpty()) {
                view.findViewById<TextView>(R.id.reference_name).visibility = View.GONE
            } else {
                view.findViewById<TextView>(R.id.reference_name).text = face.name
            }
            Glide.with(this).load(face.faceIconUrl).transform(CircleCrop()).into(view.findViewById(R.id.reference_icon))
            view.tag = face.faceIconUrl
            mBinding.faceSelectionContainer.addView(view)
            view.setOnClickListener {_ ->
                if (selectedFacePairs.firstOrNull { it.first.index == face.index } == null) {
                    launchPickFriendFragment(face,null)
                } else {
                    showSelectionForRemoveOption(face)
                }
            }
            val removePhotoIcon = view.findViewById<ImageView>(R.id.remove_photo)
            removePhotoIcon.setOnClickListener { v ->
                showSelectionForRemoveOption(face)
            }

            face.defaultProfile?.let {defaultProfile->
                selectedFacePairs.add(Pair(FaceUploadData(face.index,defaultProfile.userUploadedImage,defaultProfile._id,defaultProfile.name,defaultProfile.phoneNumber),""))
                selectedUsers.add(ContactList(defaultProfile._id,defaultProfile.phoneNumber ?: "",defaultProfile.userId,defaultProfile.name,defaultProfile._id,defaultProfile.userUploadedImage,0))
                Glide.with(this).load(defaultProfile.userUploadedImage).transform(RoundedCorners(32)).into(view.findViewById(R.id.icon_button))
                removePhotoIcon.visibility = View.VISIBLE
                validateRequirements()
            }
        }
    }

    private fun launchPickFriendFragment(it: FaceItem, name: String?) {
        MediaCreatorEventLogger(this).trackClickEvent(pageType = getPageType(), eventName = "click_add_image", extraProperties = mutableMapOf<String, String>().apply { put("action","add_new_image")})
        AddOrPickFriendFragment(it,selectedUsers.firstOrNull { it.name == name  }?.also { it.userUploadedImage = null }, coverId = coverId).show(supportFragmentManager, "AddPickFriend")
    }

    fun launchImagePicker(selectedUser: ContactList, item: FaceItem) {
        selectedDataForImagePicker = Pair(selectedUser, item)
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
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun onCameraImageSelected(uri: Uri) {
        //mBinding.loadingView.visibility = View.VISIBLE
        Log.d(AddOrPickFriendFragment.TAG, "onCameraImageSelected: $uri")
        val bitmap = getBitmapFromUri(uri)

        val inputStream = contentResolver.openInputStream(uri)
        val exif = ExifInterface(inputStream!!)
        val rotation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val rotationInDegrees: Int = exifToDegrees(rotation)
        inputStream.close()
        Log.d(AddOrPickFriendFragment.TAG, "onActivityResult: rotation: $rotation")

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
                    contentResolver, uri
                )
                ImageDecoder.decodeBitmap(source)
            } else {
                MediaStore.Images.Media.getBitmap(contentResolver, uri)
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
                    Log.d(AddOrPickFriendFragment.TAG, "selectedImageAnalyser: face can not identified")
                }
            }
            .addOnFailureListener { Log.d(AddOrPickFriendFragment.TAG, "selectedImageAnalyser: \n\t Cause: ${it.cause} \n\t Message: ${it.message}") }
            .addOnCompleteListener {
                //mBinding.loadingView.visibility = View.GONE
            }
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
        selectedDataForImagePicker?.let {
            onPersonSelected(it.first,croppedFace,it.second, bitmap)
            selectedDataForImagePicker = null
        }
    }

    private fun showNoFaceDetected(bitmap: Bitmap) {
        NoFaceDetectedDialogFragment(bitmap).show(supportFragmentManager,"NoFaceDetectedDialog")
    }

    private fun showSelectionForRemoveOption(item: FaceItem) {
        SelectRemoveOptionBottomsheet(object : SelectRemoveOptionBottomsheet.OnRemoveOptionClickListener {
            override fun onRemoveImage() {
                removeSelection(item)
                validateRequirements()
                MediaCreatorEventLogger(this@AICoverCreatorActivity).trackClickEvent(pageType = getPageType(), eventName = "click_add_image", extraProperties = mutableMapOf<String, String>().apply { put("action","remove_image")})
            }

            override fun onSelectNewImage() {
                val name = selectedFacePairs.firstOrNull { it.first.index == item.index }?.first?.profileName
                //launchPickFriendFragment(item,name)
                selectedUsers.firstOrNull { it.name == name }?.let {
                    launchImagePicker(it, item)
                }
                MediaCreatorEventLogger(this@AICoverCreatorActivity).trackClickEvent(pageType = getPageType(), eventName = "click_add_image", extraProperties = mutableMapOf<String, String>().apply { put("action","change_image")})
            }

            override fun onChangeUser() {
                //removeSelection(item)
                launchPickFriendFragment(item,null)
                MediaCreatorEventLogger(this@AICoverCreatorActivity).trackClickEvent(pageType = getPageType(), eventName = "click_add_image", extraProperties = mutableMapOf<String, String>().apply { put("action","pick_another_friend")})
            }
        }).show(supportFragmentManager,"SelectRemoveOptionBottomsheet")
    }

    fun onPersonSelected(
        data: ContactList,
        croppedBmp: MutableList<Bitmap>,
        item: FaceItem,
        source: Bitmap
    ) {
        if (croppedBmp.size == 1) {
            onSingleFaceSelected(item, croppedBmp.get(0), data)
        } else {
            IdentifyUserFragment(data,croppedBmp,item, source).show(supportFragmentManager,"IdentifyUserFragment")
        }
    }

    fun onSingleFaceSelected(
        item: FaceItem,
        croppedBmp: Bitmap,
        data: ContactList
    ) {
        removeSelection(item)
        val croppedBmpResized = MediaUtil.getResizedBitmapWithMaxWidth(croppedBmp,210)
        val file = MediaUtil.bitmapToFileLocal(this,croppedBmpResized,"ai_${data.name}_${System.currentTimeMillis()}",80)!!
        selectedFacePairs.add(Pair(FaceUploadData(item.index,"",data.profileId,data.name,data.phoneNumber),file.toURI().path))
        selectedUsers.add(data)
        mBinding.faceSelectionContainer.children.forEach {
            if (it.tag == item.faceIconUrl) {
                Glide.with(this).load(file).transform(RoundedCorners(32)).into(it.findViewById(R.id.icon_button))
                it.findViewById<ImageView>(R.id.remove_photo).visibility = View.VISIBLE
            }
        }
        validateRequirements()
    }
    
    
    private fun removeSelectedItem(item: FaceItem) : Int {
        val index = selectedFacePairs.indexOfFirst { it.first.index == item.index }
        if (index > -1) {
            selectedFacePairs.removeAt(index)
        }
        return index

    }

    private fun removeSelection(item: FaceItem): Int {
        mBinding.faceSelectionContainer.children.forEach {
            if (it.tag == item.faceIconUrl) {
                it.findViewById<ImageView>(R.id.icon_button).setImageResource(R.drawable.add_face_placeholder)
                it.findViewById<ImageView>(R.id.remove_photo).visibility = View.GONE
            }
        }
        return removeSelectedItem(item)
    }

    fun onPreExistingMediaExist(data: ContactList, item: FaceItem) {
        removeSelection(item)
        selectedUsers.add(data)
        selectedFacePairs.add(Pair(FaceUploadData(item.index,data.userUploadedImage!!,data.profileId,data.name,data.phoneNumber),""))
        mBinding.faceSelectionContainer.children.forEach {
            if (it.tag == item.faceIconUrl) {
                Glide.with(this).load(data.userUploadedImage).transform(RoundedCorners(32)).into(it.findViewById(R.id.icon_button))
                it.findViewById<ImageView>(R.id.remove_photo).visibility = View.VISIBLE
            }
        }
        validateRequirements()
    }

    private fun validateRequirements() {
        mBinding.createCta.isEnabled = selectedFacePairs.size >= properties?.minimumCount ?: 1
    }

    fun startFantasyCreation() {
        setResult(RESULT_OK, Intent().apply {
            putExtra(
                MediaCreatorActivity.AI_COVER_INFO,
                Gson().toJson(AICoverZapInfo(properties!!,selectedFacePairs,coverId, categoryId,coverType,coverUrl, parentZapBackId))
            )
        })
        finish()
    }

   private fun showLoadingEffectWithShimmer() {
        mBinding.faceSelectionShimmer.visibility = View.VISIBLE
        mBinding.coverImageShimmer.visibility = View.VISIBLE
        mBinding.faceSelectionShimmer.startShimmer()
        mBinding.coverImageShimmer.startShimmer()
    }

    private fun stopLoadingEffectWithShimmer() {
        mBinding.faceSelectionShimmer.stopShimmer()
        mBinding.coverImageShimmer.stopShimmer()
        mBinding.faceSelectionShimmer.visibility = View.GONE
        mBinding.coverImageShimmer.visibility = View.GONE
    }



    override fun onDestroy() {
        super.onDestroy()
        pageViewTimeStamp?.let {
            MediaCreatorEventLogger(this).trackPageViewDuration("view_ai_creation_page",it,
                mutableMapOf<String, String>().apply {
                    put("cover_id", coverId)
                    properties?.let {
                        put("max_face_count", it.faceList.size.toString())
                        put("min_face_count", it.minimumCount.toString())
                    }
                    put("added_face_count", selectedFacePairs.size.toString())
                }
            )
        }
    }

    private fun getPageType() = "ai_creation_page"
}