package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CompoundButton
import android.widget.Toast
import androidx.appcompat.widget.AppCompatImageButton
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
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
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.utils.*
import kotlinx.android.synthetic.main.bottom_buttons_layout.*
import kotlinx.android.synthetic.main.fragment_stream_setup.*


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
        } else {
            switchYoutube.isChecked = true
            sharedViewModel.isYtSelected.postValue(true)
            enableNextButton(true)
        }

        if (sharedViewModel.getSelectedChannel(StreamerSharedViewModel.StreamingPlatform.FACEBOOK) == null) {
            showFbChannelView(false)
        } else {
            switchFb.isChecked = true
            sharedViewModel.isFbSelected.postValue(true)
            enableNextButton(true)
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(StreamSetupViewModel::class.java)
        val recommendedQuality = sharedViewModel.getRecommendedQuality()
        tvStreamQualityDesc.text = recommendedQuality?.let { "${it.quality}.${it.network_req}" }
        streamQualitySelector.text = recommendedQuality?.quality

        fbConnectHelper = FbConnectHelper(this, this)
        sharedViewModel.isYtSelected.postValue(false)
        sharedViewModel.isFbSelected.postValue(false)

        viewModel.googleAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Google Channel UI
             * */
            if (it != null) {
                sharedViewModel.processStreamingAccounts(it.data.streamingAccounts)
                showYoutubeChannel(requireActivity())
            }
        })

        viewModel.fbAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * FB Channel UI
             * */
            if (it != null) {
                sharedViewModel.processStreamingAccounts(it.data.streamingAccounts)
                /***/
                showFBChannel(requireActivity())
            }
        })

        sharedViewModel.isYtSelected.observe(viewLifecycleOwner, Observer {
            /**
             * show/hide next button
             * */
            if (it != null && sharedViewModel.isFbSelected.value != null) {
                if (it || sharedViewModel.isFbSelected.value!!) {
                    enableNextButton(true)
                } else {
                    enableNextButton(false)
                }
            }
        })

        sharedViewModel.isFbSelected.observe(viewLifecycleOwner, Observer {
            /**
             * show/hide next button
             * */
            if (it != null && sharedViewModel.isYtSelected.value != null) {
                if (it || sharedViewModel.isYtSelected.value!!) {
                    enableNextButton(true)
                } else {
                    enableNextButton(false)
                }
            }
        })


        sharedViewModel.selectedStreamQuality.observe(viewLifecycleOwner, Observer {
            /**
             * show/hide next button
             * */
            if (it != null) {
                streamQualitySelector.text = it.quality
                tvStreamQualityDesc.text = it.quality + " " + it.network_req
            }
        })

        view.findViewById<AppCompatImageButton>(R.id.btnBack).setOnClickListener {
            requireActivity().onBackPressed()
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

        switchYoutube.setOnClickListener {
            when (switchYoutube.isChecked) {
                true -> {
                    if (AuthUtils.isUserTokenPresent() && sharedViewModel.getAccountsForPlatform(
                            StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                        ) != null
                    ) {
                        sharedViewModel.isYtSelected.postValue(true)
                        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                        showYoutubeChannel(requireActivity())
                    } else {
                        loginWithGoogle()
                    }
                }
                false -> {
                    sharedViewModel.isYtSelected.postValue(false)
                    showYoutubeChannelView(false)
                    sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                }
            }
        }

        rlYtLaout.setOnClickListener {
            switchYoutube.performClick()
        }

        switchFb.setOnClickListener {
            when (switchFb.isChecked) {
                true -> {
                    if (AuthUtils.isUserTokenPresent() && sharedViewModel.getAccountsForPlatform(
                            StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                        ) != null
                    ) {
                        sharedViewModel.isFbSelected.postValue(true)
                        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                        showFBChannel(requireActivity())
                    } else {
                        loginWithFacebook()
                    }
                }
                false -> {
                    sharedViewModel.isFbSelected.postValue(false)
                    showFbChannelView(false)
                    sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                }
            }
        }

        rlFbLayout.setOnClickListener {
            switchFb.performClick()
        }

        llStreamLayout.setOnClickListener { streamQualitySelector.performClick() }

        streamQualitySelector.setOnClickListener {
            val dialog =
                StreamQualityDialog()
            dialog.show(requireActivity().supportFragmentManager, dialog.tag)
        }

        ivYtMore.setOnClickListener {
            showChannelSelectionDialog(
                requireActivity(),
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE
            )
        }

        ivFbMore.setOnClickListener {
            showChannelSelectionDialog(
                requireActivity(),
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
            )
        }
        rlFbLayout.setOnClickListener {
            switchFb.performClick()
        }

        wireObserver()
    }

    private fun showYoutubeChannel(activity: FragmentActivity) {
        sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
            ?.let {
                if (it.size == 1) {
                    sharedViewModel.setSelectedAccount(
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE,
                        it[0]
                    )
                    showYouTubeChannel(it[0])
                } else {
                    showChannelSelectionDialog(
                        activity,
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                    )
                }
            }
    }


    private fun enableNextButton(isEnable: Boolean) {
        if (isEnable) {
            btnNext.alpha = 1f
            btnNext.isEnabled = true
        } else {
            btnNext.alpha = 0.5f
            btnNext.isEnabled = false
        }
    }

    private fun showChannelSelectionDialog(
        activity: FragmentActivity,
        platform: StreamerSharedViewModel.StreamingPlatform
    ) {
        if (!StreamChannelDialog.newInstance(platform).isVisible) StreamChannelDialog.newInstance(
            platform
        ).run {
            show(activity.supportFragmentManager, tag)
        }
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
                    showChannelSelectionDialog(
                        activity,
                        StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                    )
                }
            }
    }

    private fun wireObserver() {
        //Delay is added to remove sudden change of screen
        sharedViewModel.permissionGranted.observe(viewLifecycleOwner, Observer {
            if (it != null && !sharedViewModel._permissionAlreadyGranted) Handler().postDelayed({
                goToNext()
            }, 300)
        })

        sharedViewModel.accountSelected.observe(viewLifecycleOwner, Observer {

            when (it) {
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> {
                    showYouTubeChannel(
                        sharedViewModel.getSelectedChannel(it)
                    )
                    enableNextButton(true)
                }
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> {
                    /***/
                    showFBChannel(
                        sharedViewModel.getSelectedChannel(it)
                    )
                    enableNextButton(true)
                }
            }
        })
    }

    private fun goToNext() {
        findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamOverlayWidgetFragment)

    }

    private fun showYouTubeChannel(data: StreamingAccount?) {
        data?.let {
            showYoutubeChannelView(true)
            tvYouTubeChannelName.text = it.title
            tvYouTubeSubscribers.text =
                it.statistics.subscriberCount.toString() + " subscribers" + " . " + it.statistics.viewCount.toString() + " views"
        } ?: showYoutubeChannelView(false)
    }

    @SuppressLint("SetTextI18n")
    private fun showFBChannel(data: StreamingAccount?) {
        data?.let {
            showFbChannelView(true)
            tvFbChannelName.text = it.title
            if (it.statistics != null) {
                tvFbSubscribers.text =
                    it.statistics.subscriberCount?.toString() + " subscribers" + " . " + it.statistics.viewCount.toString() + " views"
            }

        } ?: showFbChannelView(false)
    }

    private fun loginWithGoogle() {
        googleSingleSignInHelper = GoogleSingleSignInHelper.instance!!
        googleSingleSignInHelper.initialize(requireActivity(), this)
    }

    private fun loginWithFacebook() {
        fbConnectHelper.connect()
    }

    override fun OnFbSuccess(graphResponse: GraphResponse?, accessToken: AccessToken) {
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

    private fun showYoutubeChannelView(visible: Boolean) {
        if (visible) {
            viewYtSeparator.visibility = View.VISIBLE
            tvYtChannel.visibility = View.VISIBLE
            tvYouTubeSubscribers.visibility = View.VISIBLE

            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)?.size
                    ?: 0
            ivYtMore.visibility = if (channelsCount > 1) View.VISIBLE else View.GONE
        } else {
            tvYtChannel.visibility = View.GONE
            viewFbSeparator.visibility = View.GONE
            tvFbSubscribers.visibility = View.GONE
        }
    }

    private fun showFbChannelView(visible: Boolean) {
        if (visible) {
            viewFbSeparator.visibility = View.VISIBLE
            tvFBChannel.visibility = View.VISIBLE
            tvFbSubscribers.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)?.size
                    ?: 0
            ivFbMore.visibility = if (channelsCount > 1) View.VISIBLE else View.GONE
        } else {
            tvFBChannel.visibility = View.GONE
            viewFbSeparator.visibility = View.GONE
            tvFbSubscribers.visibility = View.GONE

        }
    }

}
