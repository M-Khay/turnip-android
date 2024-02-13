package gg.turnip.streamer.ui.user.bottomsheet

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import by.kirich1409.viewbindingdelegate.viewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.BottomsheetChannelRemoveBinding

class StreamRemoveChannelBottomsheet : BottomSheetDialogFragment(R.layout.bottomsheet_channel_remove) {

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private val binding : BottomsheetChannelRemoveBinding by viewBinding(BottomsheetChannelRemoveBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvDesc.text =
            "${requireContext().resources.getString(R.string.are_you_sure_you_want_to_remove)} " + arguments?.getString(
                STREAMING_ACCOUNT
            ) + " ?"
        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnRemove.setOnClickListener {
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