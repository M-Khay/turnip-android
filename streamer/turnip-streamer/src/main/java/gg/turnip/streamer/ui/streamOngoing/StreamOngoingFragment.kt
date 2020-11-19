package gg.turnip.streamer.ui.streamOngoing

import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.navGraphViewModels
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.service.StreamService
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_stream_already_live.*


class StreamOngoingFragment : BaseNavFragment() {
    private val sharedViewModel: StreamerSharedViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private var alertDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_stream_already_live, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //changing status bar color
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)
        if (!StreamService.streamRunning) {
            btnEndStream.text = "Cancel Stream"
            tvTitle.text = "Upcoming Live Stream"
            tvDesc.text =
                "Looks like you have an upcoming live stream. Cancel stream and try again."

        }
        Prefs.putBoolean(Constants.IS_FIRST_TIME_USER, false)

        btnContinue.setOnClickListener {
            if (requireContext().packageManager.getLaunchIntentForPackage(Prefs.getString(Constants.SELECTED_PACKAGE_NAME)) != null) startActivity(
                requireContext().packageManager.getLaunchIntentForPackage(Prefs.getString(Constants.SELECTED_PACKAGE_NAME))
            )

            requireActivity().run {
                finishAndRemoveTask()
                // onBackPressed()
            }
        }

        btnEndStream.setOnClickListener {
            stopStreamConfirmationDialog(requireContext(), StreamService.streamRunning)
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
