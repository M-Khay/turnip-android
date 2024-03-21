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
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.FaceItem
import com.example.turnip_media_creator.databinding.FragmentIdentifyUserBinding
import com.example.turnip_media_creator.network.data.ContactList
import com.example.turnip_media_creator.util.MediaCreatorEventLogger
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.turnipstyle.UiUtil

class IdentifyUserFragment(
    val data: ContactList,
    val croppedBmp: MutableList<Bitmap>,
    val item: FaceItem,
    val source: Bitmap
) : DialogFragment() {

    lateinit var mBinding : FragmentIdentifyUserBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(
            inflater,
            R.layout.fragment_identify_user, container, false
        )
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        initView()
        MediaCreatorEventLogger(requireContext()).trackPageViewEvent("face_select_group_photos",
            extraProperties = mutableMapOf<String, String>().apply {
                put("face_count_group_photos",croppedBmp.size.toString())
            }
        )
    }

    private fun initView() {
        mBinding.hint.text = getString(R.string.who_is_x,data.name)
        Glide.with(requireActivity()).asBitmap().load(UiUtil.bitmapToByte(source)).into(mBinding.sourceImage)

        croppedBmp.forEach {
            val view = layoutInflater.inflate(R.layout.item_single_face,mBinding.allFaces,false)
            Glide.with(requireActivity()).asBitmap().load(UiUtil.bitmapToByte(it)).transform(RoundedCorners(32)).into(view.findViewById(R.id.face_view))
            view.setOnClickListener{_ ->
                (requireActivity() as AICoverCreatorActivity).onSingleFaceSelected(item, it, data)
                dismiss()
            }
            mBinding.allFaces.addView(view)
        }

        mBinding.backIcon.setOnClickListener {
            activity?.onBackPressed()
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
