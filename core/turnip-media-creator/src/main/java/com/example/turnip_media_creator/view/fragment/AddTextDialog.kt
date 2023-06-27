package com.example.turnip_media_creator.view.fragment

import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.*
import android.view.ViewGroup.LayoutParams
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.activity.CustomOverlayZapActivity
import com.example.turnip_media_creator.view.activity.CustomPhotoEditorActivity
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity

class AddTextDialog : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_text, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (activity?.callingActivity?.className != MediaCreatorActivity::class.qualifiedName) {
            (activity as CustomPhotoEditorActivity).removeAddTextView()
            (activity as CustomPhotoEditorActivity).openCoverTool()
        }

        if (ImglyConfigManager.launchTextByDefault) {
            ImglyConfigManager.launchTextByDefault = false
            (activity as CustomPhotoEditorActivity).removeAddTextView()
            (activity as CustomPhotoEditorActivity).launchAddText()
        }
    }
}