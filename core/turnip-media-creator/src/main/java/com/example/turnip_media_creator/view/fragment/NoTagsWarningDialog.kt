package com.example.turnip_media_creator.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.DialogNoTagsWarningBinding
import com.example.turnip_media_creator.view.activity.CustomOverlayZapActivity
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity

class NoTagsWarningDialog(val title: String, val description: String) : DialogFragment() {

    lateinit var mBinding : DialogNoTagsWarningBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(inflater,R.layout.dialog_no_tags_warning,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.title.text = title
        mBinding.description.text = description
        mBinding.okButton.setOnClickListener {
            (activity as? CustomOverlayZapActivity)?.onActionClicked()
            (activity as? MediaCreatorActivity)?.onActionClicked()
            dismiss()
        }
    }

    companion object {
        fun newInstance(title : String, description : String): NoTagsWarningDialog {
            return NoTagsWarningDialog(title,description)
        }
    }
}
