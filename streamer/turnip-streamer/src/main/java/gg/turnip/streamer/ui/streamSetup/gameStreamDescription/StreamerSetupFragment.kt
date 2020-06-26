package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.facebook.AccessToken
import com.facebook.CustomTabActivity
import com.facebook.GraphResponse
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import gg.turnip.auth.helper.FbConnectHelper
import gg.turnip.auth.helper.GoogleSingleSignInHelper
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.utils.*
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
        sharedViewModel.selectedStreamingPlatform.clear()
        return inflater.inflate(R.layout.fragment_stream_setup, container, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        showYoutubeChannelView(false)
        showFbChannelView(false)
    }

    override fun onResume() {
        super.onResume()
        if (sharedViewModel.getSelectedChannel(StreamerSharedViewModel.StreamingPlatform.YOUTUBE) == null) {
            showYoutubeChannelView(false)
        }

        if (sharedViewModel.getSelectedChannel(StreamerSharedViewModel.StreamingPlatform.FACEBOOK) == null) {
            showFbChannelView(false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(StreamSetupViewModel::class.java)
        tvStreamQualityDesc.text = requireContext().resources.getString(R.string._480p_autoselect)

        fbConnectHelper = FbConnectHelper(this, this)
        viewModel.googleAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Google Channel UI
             * */
            if (it != null) {
                sharedViewModel.processStreamingAccounts(it.data.streamingAccounts)
                showYoutubeChannel()
            }
        })

        viewModel.fbAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * FB Channel UI
             * */
            if (it != null) {
                sharedViewModel.processStreamingAccounts(it.data.streamingAccounts)
                showFBChannel(requireActivity())
            }
        })

        view.findViewById<AppCompatImageButton>(R.id.btnBack).setOnClickListener {
            findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamGameDescFragment)
        }

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                    requireContext(),
                    viewModel.permissionsToAsk
                )
            ) {
                sharedViewModel.permissionRequested.clear()
                sharedViewModel.permissionRequested.addAll(viewModel.permissionsToAsk)

                PermissionHelper.requestPermissions(requireActivity(), viewModel.permissionsToAsk) {
                    //TODO: need to handle it properly
                    PermissionConfirmationDialog("Require these permission to stream").show(
                        childFragmentManager,
                        "Permission Dialog"
                    )
                }
            } else {
                goToNext()
            }
        }

        switchYoutube.setOnCheckedChangeListener { buttonView, isChecked ->
            when (isChecked) {
                true -> {
                    if (AuthUtils.isUserTokenPresent() && sharedViewModel.getAccountsForPlatform(
                            StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                        ) != null
                    ) {
                        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                        showYoutubeChannel()
                    } else {
                        loginWithGoogle(buttonView)
                    }
                }
                false -> {
                    showYoutubeChannelView(false)
                    sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                }
            }
        }

        switchFb.setOnCheckedChangeListener { buttonView, isChecked ->
            when (isChecked) {
                true -> {
                    if (AuthUtils.isUserTokenPresent() && sharedViewModel.getAccountsForPlatform(
                            StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                        ) != null
                    ) {
                        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                        showFBChannel(requireActivity())
                    } else {
                        loginWithFacebook(buttonView)
                    }
                }
                false -> {
                    showFbChannelView(false)
                    sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                }
            }
        }

        streamQualitySelector.setOnClickListener {
            val dialog =
                StreamQualityDialog()
            dialog.show(requireActivity().supportFragmentManager, dialog.tag)
        }

        ivYtMore.setOnClickListener {
            showChannelSelectionDialog(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
        }

        ivFbMore.setOnClickListener {
            showChannelSelectionDialog(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
        }

        wireObserver()
    }

    private fun showYoutubeChannel() {
        sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
            ?.let {
                if (it.size == 1) {
                    sharedViewModel.setSelectedAccount(
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE,
                        it[0]
                    )
                    showYouTubeChannel(it[0])
                } else {
                    showChannelSelectionDialog(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                }
            }
    }

    private fun showChannelSelectionDialog(platform: StreamerSharedViewModel.StreamingPlatform) {
        StreamChannelDialog.newInstance(platform)
            .show(requireActivity().supportFragmentManager, tag)
    }

    private fun showFBChannel(activity: FragmentActivity) {
        sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
            ?.let {
                if (it.size == 1) {
                    sharedViewModel.setSelectedAccount(
                        StreamerSharedViewModel.StreamingPlatform.FACEBOOK,
                        it[0]
                    )
                    showFBChannel(it[0])
                } else {
                    showChannelSelectionDialog(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                }
            }
    }

    private fun wireObserver() {
        //Delay is added to remove sudden change of screen
        sharedViewModel.permissionGranted.observe(viewLifecycleOwner, Observer {
            Handler().postDelayed({
                goToNext()
            }, 300)

        })

        sharedViewModel.accountSelected.observe(viewLifecycleOwner, Observer {
            when (it) {
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> showYouTubeChannel(
                    sharedViewModel.getSelectedChannel(it)
                )
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> showFBChannel(
                    sharedViewModel.getSelectedChannel(it)
                )
            }
        })
    }

    private fun goToNext() =
        findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamOverlayWidgetFragment)

    private fun showYouTubeChannel(data: StreamingAccount?) {
        Log.e(TAG, data.toString())
        data?.let {
            showYoutubeChannelView(true)
            tvYouTubeChannelName.text = it.title
            tvYouTubeSubscribers.text =
                it.statistics.subscriberCount.toString() + " subscribers" + " . " + it.statistics.viewCount.toString() + " viewers"
        } ?: showYoutubeChannelView(false)
    }

    @SuppressLint("SetTextI18n")
    private fun showFBChannel(data: StreamingAccount?) {
        Log.e(TAG, data.toString())

        data?.let {
            showFbChannelView(true)
            tvFbChannelName.text = it.title
            if (it.statistics != null) {
                tvFbSubscribers.text =
                    it.statistics.subscriberCount?.toString() + " subscribers" + " . " + it.statistics.viewCount.toString() + " views"
            }

        } ?: showFbChannelView(false)
    }

    private fun loginWithGoogle(view: View?) {
        googleSingleSignInHelper = GoogleSingleSignInHelper.instance!!
        googleSingleSignInHelper.initialize(requireActivity(), this)
    }

    private fun loginWithFacebook(view: View?) {
        fbConnectHelper.connect()
    }

    override fun OnFbSuccess(graphResponse: GraphResponse?, accessToken: AccessToken) {

        Log.e(TAG, accessToken.token)
        viewModel.fbAuthToken.postValue(accessToken.token)
        val streamerFBAuthParam =
            StreamerFBAuthParam(accessToken.token)
        viewModel.facebookAuth(streamerFBAuthParam)
        //sharing it to shared view model
        sharedViewModel.fbAuthToken.postValue(accessToken.token)
        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
        Prefs.putString(Constants.FB_AUTH_TOKEN, accessToken.token)
    }

    override fun OnFbError(errorMessage: String?) {
        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()
        switchFb.isChecked = false
        Prefs.remove(Constants.FB_AUTH_TOKEN)
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        fbConnectHelper.onActivityResult(requestCode, resultCode, data)
    }

    override fun OnGSignSuccess(googleSignInAccount: GoogleSignInAccount?) {
        viewModel.googleAuthToken.postValue(googleSignInAccount?.serverAuthCode.toString())
        val streamerGoogleAuthParam =
            StreamerGoogleAuthParam(googleSignInAccount?.serverAuthCode.toString())
        viewModel.googleAuth(streamerGoogleAuthParam)
        //saving to sharedviewmodel
        sharedViewModel.googleAuthToken.postValue(googleSignInAccount?.serverAuthCode.toString())
        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
        Prefs.putString(
            Constants.YOUTUBE_AUTH_TOKEN,
            googleSignInAccount?.serverAuthCode.toString()
        )
    }

    override fun OnGSignError(errorMessage: Exception?) {
        Log.e(TAG, errorMessage.toString())
        switchYoutube.isChecked = false
        Prefs.remove(Constants.YOUTUBE_AUTH_TOKEN)
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
    }

    @Subscribe(sticky = true, threadMode = ThreadMode.MAIN)
    fun onStreamQualityReceived(event: StreamQualityEvent) {
        val stickyEvent = EventBus.getDefault().removeStickyEvent(StreamQualityEvent::class.java)
        if (stickyEvent != null) {
            streamQualitySelector.text = event.data.quality
            tvStreamQualityDesc.text = event.data.quality + " " + event.data.network_req
        }
    }

    private fun showYoutubeChannelView(visible: Boolean) {
        if (visible) {
            viewYtSeparator.visibility = View.VISIBLE
            tvYtChannel.visibility = View.VISIBLE
            ivYtMore.visibility = if(sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)?.size == 1) View.VISIBLE else View.GONE
        } else {
            tvYtChannel.visibility = View.GONE
        }
    }

    private fun showFbChannelView(visible: Boolean) {
        if (visible) {
            viewFbSeparator.visibility = View.VISIBLE
            tvFbChannelName.visibility = View.VISIBLE
            tvFbSubscribers.visibility = View.VISIBLE
            //  tvFbChannelName.visibility = View.VISIBLE
            ivFbMore.visibility = View.VISIBLE
        } else {
            viewFbSeparator.visibility = View.GONE
            tvFbChannelName.visibility = View.GONE
            tvFbSubscribers.visibility = View.GONE
            //  tvFbChannelName.visibility = View.GONE
            ivFbMore.visibility = View.GONE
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
