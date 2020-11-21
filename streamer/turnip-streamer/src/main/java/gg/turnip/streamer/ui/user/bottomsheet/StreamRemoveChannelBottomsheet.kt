package gg.turnip.streamer.ui.user.bottomsheet

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.navGraphViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import kotlinx.android.synthetic.main.bottomsheet_channel_remove.*

class StreamRemoveChannelBottomsheet : BottomSheetDialogFragment() {

    private val sharedViewModel: StreamerSharedViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_channel_remove, container, false)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tvDesc.text =
            "${requireContext().resources.getString(R.string.are_you_sure_you_want_to_remove)} " + arguments?.getString(
                STREAMING_ACCOUNT
            ) + " ?"
        btnCancel.setOnClickListener { dismiss() }
        btnRemove.setOnClickListener {
            dismiss()
            sharedViewModel.removeStreamingAccount(
                arguments?.getString(STREAMING_ACCOUNT_ID)!!,
                requireActivity()
            )
        }
    }

    companion object {
        val TAG = StreamRemoveChannelBottomsheet::class.java.name

        private const val STREAMING_ACCOUNT_ID = "streamingAccountID"
        private const val STREAMING_ACCOUNT = "streamingAccount"
        fun newInstance(
            streamingAccountID: String,
            streamingAccount: String
        ): StreamRemoveChannelBottomsheet =
            StreamRemoveChannelBottomsheet().apply {
                arguments = Bundle().apply {
                    putString(STREAMING_ACCOUNT_ID, streamingAccountID)
                    putString(STREAMING_ACCOUNT, streamingAccount)
                }
            }
    }
}