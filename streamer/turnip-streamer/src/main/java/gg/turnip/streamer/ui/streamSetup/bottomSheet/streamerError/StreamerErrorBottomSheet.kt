package gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError

import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.activityViewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.ErrorCTA
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import gg.turnip.streamer.utils.RandomUtils
import kotlinx.android.synthetic.main.bottomsheet_error.*
import java.lang.Exception

class StreamerErrorBottomSheet : BottomSheetDialogFragment() {
    var actionButtonClickListener: (() -> Unit)? = null

    //private val viewModel: StreamQualityViewModel by viewModels()
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var externalCTA : ErrorCTA? = null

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
        val cta = arguments?.getString(CTA)
        if (cta.isNullOrEmpty().not()) {
            try {
                externalCTA = Gson().fromJson(cta,ErrorCTA::class.java)
            } catch (e : Exception) {
                Log.e(TAG, "onViewCreated: ${e.localizedMessage}", e)
            }
        }
        if (externalCTA != null) {
            btnAction.text = externalCTA?.text
        } else {
            btnAction.text = arguments?.getString(ACTION_TEXT)
        }

        btnAction.setOnClickListener {
            externalCTA?.let {
                RandomUtils.launchURLinChrome(it.link,requireContext())
            }
            dismissSheet()
        }
//show content
    }

    private fun dismissSheet() {
        actionButtonClickListener?.let {
            it.invoke()
            dismiss()
        } ?: dismiss()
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
        private const val CTA = "cta"

        fun newInstance(error: ErrorParam): StreamerErrorBottomSheet =
                StreamerErrorBottomSheet().apply {
                    arguments = Bundle().apply {
                        putString(TITLE, error.title)
                        putString(DESC, error.desc)
                        putString(ACTION_TEXT, error.actionText)
                        putString(CTA, if (error.ctas.isNullOrEmpty()) "" else error.ctas[0].toString())
                    }
                }

        fun newInstanceWithCallback(error: ErrorParam, actionButtonClickListener: () -> Unit): StreamerErrorBottomSheet =
                StreamerErrorBottomSheet().apply {
                    arguments = Bundle().apply {
                        putString(TITLE, error.title)
                        putString(DESC, error.desc)
                        putString(ACTION_TEXT, error.actionText)
                        putString(CTA, if (error.ctas.isNullOrEmpty()) "" else error.ctas[0].toString())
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