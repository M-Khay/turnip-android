package gg.turnip.streamer.ui.streamSetup.gameStreamDescription.bottomSheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.bottomsheet_thumbnail_change_remove.*

class ThumbnailChangeRemoveBottomSheet : BottomSheetDialogFragment() {
    lateinit var listener: ThumbnailChangeRemoveBottomSheetCallback

    interface ThumbnailChangeRemoveBottomSheetCallback : ThumbnailBottomSheetCallback {
        fun removeThumbnail()
    }

    companion object {
        fun newInstance(thumbnailChangeRemoveBottomSheetCallback: ThumbnailChangeRemoveBottomSheetCallback): ThumbnailChangeRemoveBottomSheet =
            ThumbnailChangeRemoveBottomSheet().apply {
                listener = thumbnailChangeRemoveBottomSheetCallback
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_thumbnail_change_remove, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        remove.setOnClickListener {
            listener.removeThumbnail()
            dismiss()
        }
        change.setOnClickListener {
            listener.uploadAgain()
            dismiss()

        }
    }


}