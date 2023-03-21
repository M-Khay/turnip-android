package com.example.turnip_media_creator.view.fragment

import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.view.activity.CustomPhotoEditorActivity

class AddTextDialog : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.activity_custom_photo, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupView()
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))


        val height = Resources.getSystem().displayMetrics.heightPixels - TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 280f, requireActivity().resources.displayMetrics).toInt()
        dialog?.window?.let {
            it.setGravity(Gravity.CENTER)
            val params: WindowManager.LayoutParams = it.attributes
            params.width = ViewGroup.LayoutParams.MATCH_PARENT
            params.height = height
            it.attributes = params
        }

        view.setOnClickListener {
            (requireActivity() as CustomPhotoEditorActivity).launchAddText()
            dismiss()
        }

    }

    private fun setupView() {
    }
}