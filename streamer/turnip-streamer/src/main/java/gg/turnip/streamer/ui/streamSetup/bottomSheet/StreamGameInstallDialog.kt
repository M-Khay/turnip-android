package gg.turnip.streamer.ui.streamSetup.bottomSheet

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.bottomsheet_game_install.view.*


class StreamGameInstallDialog : BottomSheetDialogFragment() {
    private val sharedViewModel: StreamerSharedViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private lateinit var packageName: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_game_install, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedViewModel.selectedGamePackageName.observe(
            viewLifecycleOwner,
            androidx.lifecycle.Observer {
                packageName = it
            })

        view.findViewById<LinearLayout>(R.id.bottom)?.run {
            btnInstallGame.setOnClickListener {
                try {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=$packageName")
                        )
                    )
                } catch (anfe: ActivityNotFoundException) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
                        )
                    )
                }
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.TRACK_INSTALL_GAME
                )
                dismiss()
            }

            btnContinueAnyway.setOnClickListener {
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.TRACK_CLICK_CONTINUE_ANYWAY
                )
                sharedViewModel.streamTitle = null
                sharedViewModel.streamDescription = null
                findNavController().navigate(R.id.action_StreamGameInstallDialog_to_StreamDescFragment)
                dismiss()
            }
        }

    }


}
