package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import gg.turnip.android.R
import gg.turnip.android.ui.BaseLoginActivity
import gg.turnip.android.util.OnboardingUtils
import java.io.File

class ZapIntroductionFragment : Fragment() {
    private var videoPlayer: SimpleExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_zap_introduction, container, false)
    }

    private fun getDownloadedFile(): File {
        return (requireActivity() as BaseLoginActivity).viewModel.getDownloadedFile()
    }

    override fun onResume() {
        super.onResume()
        initializePlayer()
        if (getDownloadedFile().exists()) {
            videoPlayer?.playWhenReady = true
            OnboardingUtils.setHasShownZapIntroductionFragment(true)
        } else {
            OnboardingUtils.setHasShownZapIntroductionFragment(false)
            (activity as UserOnBoardingActivity).finishAdditionalOnboardingAndRestartApp()
        }
    }


    private fun initializePlayer() {
        videoPlayer = SimpleExoPlayer.Builder(requireContext()).build()
        val video_player_view = requireView().findViewById<PlayerView>(R.id.video_player_view)
            video_player_view?.player = videoPlayer
        buildMediaSource()?.let {
            videoPlayer?.prepare(it)
        }
        video_player_view.hideController();
        videoPlayer?.addListener(playerEventListener)
    }

    private fun buildMediaSource(): MediaSource? {
        val dataSourceFactory = DefaultDataSourceFactory(requireContext(), "turnip")
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(getDownloadedFile().toUri())
    }

    override fun onStop() {
        super.onStop()
        releasePlayer()
        videoPlayer?.playWhenReady = false
    }

    private fun releasePlayer() {
        videoPlayer?.removeListener(playerEventListener)
        videoPlayer?.release()
    }

     val playerEventListener = object : Player.EventListener {
         override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
             when (playbackState) {
                 Player.STATE_ENDED -> {
                     OnboardingUtils.setHasShownZapIntroductionFragment(true)
                     (activity as UserOnBoardingActivity).finishAdditionalOnboardingAndRestartApp()
                 }
             }
         }
     }

    companion object {
        @JvmStatic
        fun newInstance() =
            ZapIntroductionFragment()

        val TAG = ZapIntroductionFragment::class.java.name

    }

    interface ZapIntroductionFragmentListener {
        fun finishAdditionalOnboardingAndRestartApp()
    }
}