package com.example.turnip_media_creator.view.activity

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.children
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions.bitmapTransform
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.AiProperties
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.databinding.ActivityAiCoverBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.view.fragment.AddOrPickFriendFragment
import com.turnipstyle.UiUtil.bitmapToByte
import jp.wasabeef.glide.transformations.BlurTransformation

class AICoverCreatorActivity : FragmentActivity(){

    lateinit var mBinding : ActivityAiCoverBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this,R.layout.activity_ai_cover)
        setContentView(mBinding.root)
        setUpView(intent.extras?.getSerializable("data") as? AiProperties)
    }

    private fun setUpView(properties: AiProperties?) {
        properties?.let {
            Glide.with(baseContext).load(it.baseImageUrl).transform(RoundedCorners(32)).into(mBinding.coverImage)
            Glide.with(baseContext).load(it.baseImageUrl).apply(bitmapTransform( BlurTransformation(95))).into(mBinding.backgroundImage)

            addViewForCharacterSelection(it.faceList)
        }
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

    fun onPersonSelected(data: ContactList, croppedBmp: MutableList<Bitmap>, item: FaceItem) {
        mBinding.faceSelectionContainer.children.forEach {
            if (it.tag == item.name) {
                Glide.with(this).asBitmap().load(bitmapToByte(croppedBmp[0])).transform(RoundedCorners(32)).into(it.findViewById(R.id.icon_button))
            }
        }
    }

}