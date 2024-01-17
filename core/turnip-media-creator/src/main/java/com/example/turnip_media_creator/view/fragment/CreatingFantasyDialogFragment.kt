package com.example.turnip_media_creator.view.fragment

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.AiProperties
import com.example.turnip_media_creator.data.FaceUploadData
import com.example.turnip_media_creator.databinding.FragmnetCreatingFantasyBinding
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.example.turnip_media_creator.view.activity.BLUR_RADIUS_COVER
import jp.wasabeef.glide.transformations.BlurTransformation
import java.io.File
import java.net.URI

class CreatingFantasyDialogFragment(
    val properties: AiProperties,
    val selectedFacePairs: MutableList<Pair<FaceUploadData, String>>
) : DialogFragment() {

    lateinit var mBinding : FragmnetCreatingFantasyBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragmnet_creating_fantasy, container, false
        )
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        initView()
    }

    private fun initView() {
            Glide.with(requireContext()).load(properties.baseImageUrl).transform(RoundedCorners(32)).into(mBinding.coverImage)
            Glide.with(requireContext()).load(properties.baseImageUrl).apply(
                RequestOptions.bitmapTransform(
                    BlurTransformation(BLUR_RADIUS_COVER)
                )
            ).into(mBinding.backgroundImage)
            addViewForCharacters()
            mBinding.doneCta.setOnClickListener {
                (requireActivity() as AICoverCreatorActivity).startFantasyCreation()
            }
        animateAiView()
    }

    private fun animateAiView() {
        mBinding.fantasyIcon.setAnimation(R.raw.loader_ai)
    }

    private fun addViewForCharacters() {
        selectedFacePairs.forEach {
            val view = layoutInflater.inflate( R.layout.item_single_face_done_fantasy,mBinding.faceSelectionContainer, false)
            if (it.first.url.isNotEmpty()) {
                Glide.with(this).load(it.first.url).transform(RoundedCorners(32)).into(view.findViewById(R.id.reference_icon))
            } else {
                Glide.with(this).load(File(it.second)).transform(RoundedCorners(32)).into(view.findViewById(R.id.reference_icon))
            }
            mBinding.faceSelectionContainer.addView(view)
        }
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

}
