package com.example.turnip_media_creator.view.fragment

import android.graphics.Bitmap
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
import com.bumptech.glide.request.RequestOptions
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.FragmentDialogNoFaceDetectedBinding
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.BLUR_RADIUS_COVER
import com.turnipstyle.UiUtil
import jp.wasabeef.glide.transformations.BlurTransformation

class NoFaceDetectedDialogFragment(val imageUrl: Bitmap) : DialogFragment() {

    lateinit var mBinding : FragmentDialogNoFaceDetectedBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_dialog_no_face_detected, container, false
        )
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        initView()
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent(pageType = "no_face_found")
    }

    private fun initView() {
        val imageStream = UiUtil.bitmapToByte(imageUrl)
        Glide.with(requireContext()).asBitmap().load(imageStream).into(mBinding.originalPic)
        mBinding.uploadAnother.setOnClickListener {
            dismiss()
        }
        mBinding.backIcon.setOnClickListener { dismiss() }
        Glide.with(requireContext()).asBitmap().load(imageStream).apply(
            RequestOptions.bitmapTransform(
                BlurTransformation(BLUR_RADIUS_COVER)
            )
        ).into(mBinding.backgroundImage)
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
