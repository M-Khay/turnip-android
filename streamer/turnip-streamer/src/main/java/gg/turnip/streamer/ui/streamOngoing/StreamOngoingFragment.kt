package gg.turnip.streamer.ui.streamOngoing

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.FragmentStreamAlreadyLiveBinding
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.service.isStreaming
import gg.turnip.streamer.utils.Constants


class StreamOngoingFragment : BaseNavFragment() {
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    val mBinding : FragmentStreamAlreadyLiveBinding by viewBinding(FragmentStreamAlreadyLiveBinding::bind)
    private var alertDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //changing status bar color
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)
        if (!StreamService.streamState.isStreaming()) {
            mBinding.btnEndStream.text = "Cancel Stream"
            mBinding.tvTitle.text = "Upcoming Live Stream"
            mBinding.tvDesc.text =
                "Looks like you have an upcoming live stream. Cancel stream and try again."

        }

        mBinding.btnContinue.setOnClickListener {
            if (requireContext().packageManager.getLaunchIntentForPackage(Prefs.getString(Constants.SELECTED_PACKAGE_NAME)) != null) startActivity(
                requireContext().packageManager.getLaunchIntentForPackage(Prefs.getString(Constants.SELECTED_PACKAGE_NAME))
            )

            requireActivity().run {
                finishAndRemoveTask()
                // onBackPressed()
            }
        }

        mBinding.btnEndStream.setOnClickListener {
            stopStreamConfirmationDialog(requireContext(), StreamService.streamState.isStreaming())
        }

    }

    private fun stopStreamConfirmationDialog(context: Context, streamRunning: Boolean) {
        val title =
            context.getString(if (streamRunning) R.string.stop_streaming else R.string.cancel_streaming)
        val desc =
            context.getString( if (streamRunning) R.string.stop_streaming_desc else R.string.cancel_streaming_desc)
        if (alertDialog == null) {
            alertDialog = AlertDialog.Builder(
                context,
                android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
            )
                .setTitle(title)
                .setMessage(desc)
                .setPositiveButton(android.R.string.yes,
                    DialogInterface.OnClickListener { dialog, which ->
                        sharedViewModel.stopStreamService.postValue(true)
                        requireActivity().onBackPressed()
                    }) // A null listener allows the button to dismiss the dialog and take no further action.
                .setNegativeButton(android.R.string.no, null)
                .create()


        }
        alertDialog!!.setOnShowListener {
            alertDialog!!.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        android.R.color.transparent
                    )
                )
            alertDialog!!.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                .setBackgroundColor(
                    ContextCompat.getColor(
                        requireContext(),
                        android.R.color.transparent
                    )
                )
        }
        alertDialog!!.show()
    }
}
