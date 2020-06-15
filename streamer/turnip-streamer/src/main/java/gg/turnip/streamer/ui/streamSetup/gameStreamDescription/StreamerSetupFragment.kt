package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.facebook.AccessToken
import com.facebook.GraphResponse
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import gg.turnip.auth.helper.FbConnectHelper
import gg.turnip.auth.helper.GoogleSingleSignInHelper
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.utils.StreamQualityEvent
import kotlinx.android.synthetic.main.fragment_stream_setup.*
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupFragment : Fragment(), FbConnectHelper.OnFbSignInListener,
    GoogleSingleSignInHelper.OnGoogleSignInListener {
    private val TAG = StreamerSetupFragment::class.java.simpleName
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private lateinit var fbConnectHelper: FbConnectHelper
    private lateinit var googleSingleSignInHelper: GoogleSingleSignInHelper
    private lateinit var viewModel: StreamSetupViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_stream_setup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(StreamSetupViewModel::class.java)

        fbConnectHelper = FbConnectHelper(this, this)


        viewModel.googleAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Google Channel UI
             * */
            if (it != null) {
                showYouTubeChannel(it)
            }
        })

        viewModel.fbAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * FB Channel UI
             * */
            if (it != null) {
                showFBChannel(it)
            }
        })

        view.findViewById<AppCompatImageButton>(R.id.btnBack).setOnClickListener {
            findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamGameDescFragment)
        }

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamOverlayWidgetFragment)
//            sharedViewModel.startStream()
        }

        switchYoutube.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                loginWithGoogle(buttonView)
            } else {
                rlYoutubeDetails.visibility = View.GONE
            }
        }

        switchFb.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked) {
                loginWithFacebook(buttonView)
            } else {
                rlFbDetails.visibility = View.GONE
            }
        }

        streamQualitySelector.setOnClickListener {
            val dialog =
                StreamQualityDialog()
            dialog.show(requireActivity().supportFragmentManager, dialog.tag)
        }

    }

    private fun showYouTubeChannel(data: StreamerGoogleAuthResponse) {
        Log.e(TAG, data.toString())
        rlYoutubeDetails.visibility = View.VISIBLE
        tvYouTubeChannelName.text = data.data.socialAccounts?.get(0)?.name
        tvYouTubeSubscribers.text =
            data.data.socialAccounts?.get(0)?.subscriberCount.toString() + " subscribers"
        tvYouTubeViewers.text =
            data.data.socialAccounts?.get(0)?.viewCount.toString() + " viewers"
    }

    private fun showFBChannel(data: StreamerFBAuthResponse) {
        Log.e(TAG, data.toString())
        rlFbDetails.visibility = View.VISIBLE
        tvFbChannelName.text = data.data.socialAccounts?.get(0)?.name
        tvFbSubscribers.text =
            data.data.socialAccounts?.get(0)?.subscriberCount.toString() + " subscribers"
        tvFBViewers.text =
            data.data.socialAccounts?.get(0)?.viewCount.toString() + " viewers"
    }

    private fun loginWithGoogle(view: View?) {
        googleSingleSignInHelper = GoogleSingleSignInHelper.instance!!
        googleSingleSignInHelper.initialize(requireActivity(), this)
    }

    private fun loginWithFacebook(view: View?) {
        fbConnectHelper.connect()
    }

    override fun OnFbSuccess(graphResponse: GraphResponse?, accessToken: AccessToken) {
        if (graphResponse != null) {
            Log.e(TAG, accessToken.token)
            viewModel.fbAuthToken.postValue(accessToken.token)
            val streamerFBAuthParam =
                StreamerFBAuthParam(accessToken.token)
            viewModel.facebookAuth(streamerFBAuthParam)
            //sharing it to shared view model
            sharedViewModel.fbAuthToken.postValue(accessToken.token)
        }
    }

    override fun OnFbError(errorMessage: String?) {
        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        Log.e(TAG, "onActivityResult")
        fbConnectHelper.onActivityResult(requestCode, resultCode, data)
//        googleSingleSignInHelper.onActivityResult(requestCode, resultCode, data)

    }

    override fun OnGSignSuccess(googleSignInAccount: GoogleSignInAccount?) {
        //   Toast.makeText(requireContext(), googleSignInAccount?.email, Toast.LENGTH_LONG).show()
        viewModel.googleAuthToken.postValue(googleSignInAccount?.serverAuthCode.toString())
        val streamerGoogleAuthParam =
            StreamerGoogleAuthParam(googleSignInAccount?.serverAuthCode.toString())
        viewModel.googleAuth(streamerGoogleAuthParam)
        //saving to sharedviewmodel
        sharedViewModel.googleAuthToken.postValue(googleSignInAccount?.serverAuthCode.toString())

    }

    override fun OnGSignError(errorMessage: Exception?) {
        Log.e(TAG, errorMessage.toString())
    }

    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    fun onStreamQualityReceived(event: StreamQualityEvent) {
        val stickyEvent = EventBus.getDefault().removeStickyEvent(StreamQualityEvent::class.java)
        if (stickyEvent != null) {
            streamQualitySelector.text = event.data.quality
            Log.d("StreamQuality", event.data.quality)
        }
    }

    override fun onStart() {
        super.onStart()
        EventBus.getDefault().register(this)
    }

    override fun onStop() {
        super.onStop()
        EventBus.getDefault().unregister(this)
    }
}
