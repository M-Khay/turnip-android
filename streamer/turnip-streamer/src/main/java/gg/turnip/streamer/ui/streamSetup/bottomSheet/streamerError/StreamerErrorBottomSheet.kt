package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.navGraphViewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import kotlinx.android.synthetic.main.bottomsheet_error.*

class StreamerErrorBottomSheet : BottomSheetDialogFragment() {
    var actionButtonClickListener: (() -> Unit)? = null

    //private val viewModel: StreamQualityViewModel by viewModels()
    private val sharedViewModel: StreamerSharedViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
            inflater: LayoutInflater, container: ViewGroup?,
            savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_error, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvErrorTitle.text = arguments?.getString(TITLE)
        tvErrorDesc.text = arguments?.getString(DESC)
        btnAction.text = arguments?.getString(ACTION_TEXT)

        btnAction.setOnClickListener {
            actionButtonClickListener?.let {
                it.invoke()
                dismiss()
            } ?: dismiss()
        }
//show content
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                resources.displayMetrics.run {
                    dialog.behavior.peekHeight = (this.heightPixels * 0.9).toInt()
                }

                this.parent.parent.requestLayout()

                val behavior = BottomSheetBehavior.from(this)
                behavior.isFitToContents = true
            }
        }
        return dialog
    }

    companion object {
        val TAG = StreamerErrorBottomSheet::class.java.name

        private const val TITLE = "title"
        private const val DESC = "desc"
        private const val ACTION_TEXT = "actionText"

        fun newInstance(error: ErrorParam): StreamerErrorBottomSheet =
                StreamerErrorBottomSheet().apply {
                    arguments = Bundle().apply {
                        putString(TITLE, error.title)
                        putString(DESC, error.desc)
                        putString(ACTION_TEXT, error.actionText)
                    }
                }

        fun newInstanceWithCallback(error: ErrorParam, actionButtonClickListener: () -> Unit): StreamerErrorBottomSheet =
                StreamerErrorBottomSheet().apply {
                    arguments = Bundle().apply {
                        putString(TITLE, error.title)
                        putString(DESC, error.desc)
                        putString(ACTION_TEXT, error.actionText)
                    }
                    this.actionButtonClickListener = actionButtonClickListener
                }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        sharedViewModel.loginWithFB
    }

    override fun show(manager: FragmentManager, tag: String?) {
        val ft = manager.beginTransaction()
        ft.add(this, tag)
        ft.commitAllowingStateLoss()
    }

}