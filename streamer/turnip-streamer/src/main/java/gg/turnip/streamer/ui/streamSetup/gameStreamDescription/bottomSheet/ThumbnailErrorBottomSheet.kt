package gg.turnip.streamer.ui.streamSetup.gameStreamDescription.bottomSheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.bottomsheet_thumbnail_error.*

class ThumbnailErrorBottomSheet : BottomSheetDialogFragment() {
    lateinit var listener: ThumbnailErrorBottomSheetCallback

    interface ThumbnailErrorBottomSheetCallback :ThumbnailBottomSheetCallback{
        fun showGuidelines()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_thumbnail_error, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvGuidelinesLabel.setOnClickListener {
            listener.showGuidelines()
            dismiss()
        }
        btnUploadAgain.setOnClickListener {
            listener.uploadAgain()
            dismiss()

        }
    }

    companion object {
        fun newInstance(thumbnailErrorBottomSheetCallback: ThumbnailErrorBottomSheetCallback): ThumbnailErrorBottomSheet =
            ThumbnailErrorBottomSheet().apply {
                listener = thumbnailErrorBottomSheetCallback
            }
    }
}