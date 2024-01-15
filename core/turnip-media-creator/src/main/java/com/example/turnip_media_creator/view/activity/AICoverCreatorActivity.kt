package com.example.turnip_media_creator.view.activity

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.children
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions.bitmapTransform
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.AICoverZapInfo
import com.example.turnip_media_creator.data.AiProperties
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.data.FaceUploadData
import com.example.turnip_media_creator.databinding.ActivityAiCoverBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.view.bitmapToFileLocal
import com.example.turnip_media_creator.view.fragment.AddOrPickFriendFragment
import com.example.turnip_media_creator.view.fragment.CreatingFantasyDialogFragment
import com.example.turnip_media_creator.view.fragment.IdentifyUserFragment
import com.google.gson.Gson
import jp.wasabeef.glide.transformations.BlurTransformation

class AICoverCreatorActivity : FragmentActivity(){

    lateinit var mBinding : ActivityAiCoverBinding
    lateinit var properties : AiProperties
    lateinit var coverId : String
    lateinit var coverType : String
    val selectedFacePairs : MutableList<Pair<FaceUploadData,String>> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this,R.layout.activity_ai_cover)
        setContentView(mBinding.root)
        properties = intent.extras?.getParcelable("data")!!
        coverId = intent.extras?.getString("coverId") ?: ""
        coverType = intent.extras?.getString(MediaCreatorActivity.COVER_TYPE) ?: ""
        setUpView(properties)
    }

    private fun setUpView(properties: AiProperties?) {
        properties?.let {
            Glide.with(baseContext).load(it.baseImageUrl).transform(RoundedCorners(32)).into(mBinding.coverImage)
            Glide.with(baseContext).load(it.baseImageUrl).apply(bitmapTransform( BlurTransformation(150))).into(mBinding.backgroundImage)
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
        }
    }

    private fun onCreateFantasyClicked() {
        CreatingFantasyDialogFragment(properties,selectedFacePairs).show(supportFragmentManager,"CreatingFantasyDialogFragment")
    }

    private fun addViewForCharacterSelection(faceList: List<FaceItem>) {
        faceList.forEach {
            val view = layoutInflater.inflate( R.layout.item_face_selection,mBinding.faceSelectionContainer, false)
            view.findViewById<TextView>(R.id.reference_name).text = it.name
            Glide.with(this).load(it.faceIconUrl).transform(CircleCrop()).into(view.findViewById(R.id.reference_icon))
            view.tag = it.name
            mBinding.faceSelectionContainer.addView(view)
            view.setOnClickListener {_ ->
                AddOrPickFriendFragment(it).show(supportFragmentManager,"AddPickFriend")
            }
        }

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
        val index = selectedFacePairs.indexOfFirst { it.first.index == item.index }
        if (index > -1) {
            selectedFacePairs.removeAt(index)
        }

        val file = bitmapToFileLocal(this,croppedBmp,"ai_${data.name}_${System.currentTimeMillis()}")!!
        selectedFacePairs.add(Pair(FaceUploadData(item.index,"",data.profileId,data.name,data.phoneNumber),file.toURI().path))
        mBinding.faceSelectionContainer.children.forEach {
            if (it.tag == item.name) {
                Glide.with(this).load(file).transform(RoundedCorners(32)).into(it.findViewById(R.id.icon_button))
            }
        }
        validateRequirements()
    }

    private fun validateRequirements() {
        mBinding.createCta.isEnabled = if (selectedFacePairs.size >= properties.minimumCount) true else false
    }

    fun startFantasyCreation() {
        setResult(RESULT_OK, Intent().apply {
            putExtra(
                MediaCreatorActivity.AI_COVER_INFO,
                Gson().toJson(AICoverZapInfo(properties,selectedFacePairs,coverId, coverType))
            )
        })
        finish()
    }

}