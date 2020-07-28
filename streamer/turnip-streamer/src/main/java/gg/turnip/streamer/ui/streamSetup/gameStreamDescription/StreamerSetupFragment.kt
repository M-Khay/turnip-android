package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import `in`.tradelab.android.util.Config
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.facebook.AccessToken
import com.facebook.GraphResponse
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import gg.turnip.auth.helper.FbConnectHelper
import gg.turnip.auth.helper.GoogleSingleSignInHelper
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.bottom_buttons_layout.*
import kotlinx.android.synthetic.main.fragment_stream_setup.*


/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupFragment : Fragment(), FbConnectHelper.OnFbSignInListener, View.OnClickListener,
    GoogleSingleSignInHelper.OnGoogleSignInListener {
    private val TAG = StreamerSetupFragment::class.java.simpleName
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private lateinit var fbConnectHelper: FbConnectHelper
    private lateinit var youtubeBrandSignInHelper: YoutubeBrandSignInHelper
    private lateinit var viewModel: StreamSetupViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_stream_setup, container, false)
    }


    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnBack -> requireActivity().onBackPressed()

            R.id.btnNext -> {
                if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        viewModel.permissionsToAsk
                    )
                ) {
                    sharedViewModel.permissionRequested.clear()
                    sharedViewModel.permissionRequested.addAll(viewModel.permissionsToAsk)

                    PermissionHelper.requestPermissions(
                        requireActivity(),
                        viewModel.permissionsToAsk
                    ) {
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

            R.id.rlYtLaout -> {
                switchYoutube.isPressed = true
                switchYoutube.performClick()
                /*  onClickSwitchYt(switchYoutube.isChecked)
                  if (v.id != R.id.switchYoutube) switchYoutube.isChecked = !switchYoutube.isChecked*/
            }

            R.id.rlFbLayout -> {
                switchFb.isPressed = true
                switchFb.performClick()
                // onClickSwitchFb(switchFb.isChecked)
                // if (v.id != R.id.switchFb) switchFb.isChecked = !switchFb.isChecked
            }

            R.id.streamQualitySelector, R.id.llStreamLayout -> {
                val dialog =
                    StreamQualityDialog()
                dialog.show(requireActivity().supportFragmentManager, dialog.tag)
            }

            R.id.rlYtChannel ->
                showChannelSelectionDialog(
                    requireActivity(),
                    StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                )

            R.id.rlFBChannel -> showChannelSelectionDialog(
                requireActivity(),
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
            )


        }
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(requireActivity()).get(StreamSetupViewModel::class.java)
        val recommendedQuality = sharedViewModel.getRecommendedQuality()
        tvStreamQualityDesc.text = recommendedQuality?.let { "Recommended · ${it.network_req}" }
        streamQualitySelector.text = recommendedQuality?.quality


        fbConnectHelper = FbConnectHelper(this, this)

        wireListeners()
        wireObserver()


    }

    private fun wireListeners() {
        btnBack.setOnClickListener(this)
        btnNext.setOnClickListener(this)
        btnNext.setOnClickListener(this)
        rlYtLaout.setOnClickListener(this)
        rlFbLayout.setOnClickListener(this)
        streamQualitySelector.setOnClickListener(this)
        llStreamLayout.setOnClickListener(this)
        rlYtChannel.setOnClickListener(this)
        rlFBChannel.setOnClickListener(this)


        switchFb.setOnCheckedChangeListener { buttonView, isChecked ->
            //doing this because while coming back from landscape switch listeners are automatically
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            onClickSwitchFb(isChecked)
        }

        switchYoutube.setOnCheckedChangeListener { buttonView, isChecked ->
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            onClickSwitchYt(isChecked)
        }


        if (sharedViewModel.isFbSelected.value!!) showFBChannel(
            sharedViewModel.getSelectedChannel(
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
            )
        ) else enableFBView(false)
        if (sharedViewModel.isYtSelected.value!!) showYouTubeChannel(
            sharedViewModel.getSelectedChannel(
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE
            )
        ) else enableYoutubeView(false)
    }


    private fun onClickSwitchYt(isChecked: Boolean) {
        when (isChecked) {
            true -> {
                //  switchYoutube.isChecked = false
                if (AuthUtils.isUserTokenPresent() && sharedViewModel.getAccountsForPlatform(
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                    ) != null
                ) {
                    sharedViewModel.isYtSelected.postValue(true)
                    sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                    showYoutubeChannel(requireActivity())
                } else {
                    loginWithYoutube()
                }
            }
            false -> {
                sharedViewModel.isYtSelected.postValue(false)
                enableYoutubeView(false)
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
            }
        }
    }

    private fun onClickSwitchFb(isChecked: Boolean) {
        when (isChecked) {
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
                enableFBView(false)
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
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

    private fun enableNextButton(switch: SwitchCompat, isEnable: Boolean) {
        if (isEnable) {
            switch.isChecked = true
            btnNext.alpha = 1f
            btnNext.isEnabled = true
        } else {
            btnNext.alpha = 0.5f
            btnNext.isEnabled = false
            switch.isChecked = false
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
                    if (switchYoutube.isChecked) showChannelSelectionDialog(
                        activity,
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                    )
                }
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
                    if (switchFb.isChecked) showChannelSelectionDialog(
                        activity,
                        StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                    )
                }
            }
    }

    private fun wireObserver() {
        //Delay is added to remove sudden change of screen
        sharedViewModel.permissionGranted.observe(viewLifecycleOwner, Observer {
            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) if (it != null) Handler().postDelayed({
                goToNext()
            }, 300)
        })

        sharedViewModel.accountSelected.observe(viewLifecycleOwner, Observer {

            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) when (it) {
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> {
                    showYouTubeChannel(
                        sharedViewModel.getSelectedChannel(it)
                    )
                }
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> {
                    /***/
                    showFBChannel(
                        sharedViewModel.getSelectedChannel(it)
                    )
                }
            }
        })



        sharedViewModel.googleAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Google Channel UI
             * */
            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) {
                if (it != null) {
                    sharedViewModel.processStreamingAccounts(it.data.streamingAccounts)
                    showYoutubeChannel(requireActivity())
                    sharedViewModel.isYtSelected.postValue(true)

                } else {
                    switchYoutube.isChecked = false
                    sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                    sharedViewModel.isYtSelected.postValue(false)
                }
            }
        })

        sharedViewModel.fbAuthResponse.observe(
            viewLifecycleOwner,
            Observer {
                if (viewLifecycleOwner.lifecycle
                        .currentState == Lifecycle.State.RESUMED
                ) {
                    /**
                     * FB Channel UI
                     * */
                    if (it != null) {
                        sharedViewModel.processStreamingAccounts(it.data.streamingAccounts)
                        /***/
                        showFBChannel(requireActivity())
                        sharedViewModel.isFbSelected.postValue(true)

                    } else {
                        switchFb.isChecked = false
                        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                        sharedViewModel.isFbSelected.postValue(false)
                    }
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

        sharedViewModel.isChromeCustomTabClosed.observe(viewLifecycleOwner, Observer {
            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) switchYoutube.isChecked = it

        })
        sharedViewModel.selectedStreamQuality.observe(viewLifecycleOwner, Observer {
            /**
             * show/hide next button
             * */
            if (it != null) {
                // "${it.quality}.${it.network_req}"
                streamQualitySelector.text = it.quality
                tvStreamQualityDesc.text =
                    if (it.quality == sharedViewModel.getRecommendedQuality()?.quality) "Recommended · ${it.network_req}" else "${it.network_req}"
            }
        })
    }

    private fun goToNext() {
        findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamOverlayWidgetFragment)

    }

    @SuppressLint("SetTextI18n")
    private fun showYouTubeChannel(data: StreamingAccount?) {
        data?.let {
            enableYoutubeView(true)
            tvYouTubeChannelName.text = it.title
            tvYouTubeSubscribers.text =
                it.statistics.subscriberCount.toString() + " subscribers" + " · " + it.statistics.viewCount.toString() + " views"
        } ?: enableYoutubeView(false)
    }

    @SuppressLint("SetTextI18n")
    private fun showFBChannel(data: StreamingAccount?) {
        data?.let {
            enableFBView(true)
            tvFbChannelName.text = it.title
            if (it.statistics != null) {
                tvFbSubscribers.text =
                    it.statistics.subscriberCount?.toString() + " subscribers" + " · " + it.statistics.viewCount.toString() + " views"
            }

        } ?: enableFBView(false)
    }


    private fun loginWithYoutube() {
        youtubeBrandSignInHelper = YoutubeBrandSignInHelper.instance!!
        youtubeBrandSignInHelper.initialize(
            requireActivity(),
            "https://accounts.google.com/o/oauth2/v2/auth?access_type=offline&scope=https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fyoutube%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.email%20https%3A%2F%2Fwww.googleapis.com%2Fauth%2Fuserinfo.profile&response_type=code&client_id=980128397010-p88ejh3u65bv4qs7gcqelp04024ve1p9.apps.googleusercontent.com&redirect_uri=https%3A%2F%2Fasphalt.turnip.gg%2Fapi%2Fv1%2Foauth%2Fredirect%2Fgoogle"
        )
    }

    private fun loginWithFacebook() {
        fbConnectHelper.connect()
    }

    override fun OnFbSuccess(graphResponse: GraphResponse?, accessToken: AccessToken) {
        accessToken.token.run {
            viewModel.fbAuthToken.postValue(this)
            sharedViewModel.facebookAuth(StreamerFBAuthParam(this), requireActivity())
            sharedViewModel.fbAuthToken.postValue(this)
            sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
        }
    }

    override fun OnFbError(errorMessage: String?) {
        //  Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()
        Config.showErrorBottomSheet(
            ErrorParam("Facebook Error", errorMessage.toString(), "OK"),
            requireActivity()
        )
        sharedViewModel.isFbSelected.postValue(false)
        switchFb.isChecked = false
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        fbConnectHelper.onActivityResult(requestCode, resultCode, data)
    }

    override fun OnGSignSuccess(googleSignInAccount: GoogleSignInAccount?) {
        googleSignInAccount?.serverAuthCode.toString().run {
            sharedViewModel.googleAuth(StreamerGoogleAuthParam(this), requireActivity())
            sharedViewModel.googleAuthToken.postValue(this)
            sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
        }
    }

    override fun OnGSignError(errorMessage: Exception?) {
        // Toast.makeText(requireContext(), errorMessage.toString(), Toast.LENGTH_LONG).show()
        Config.showErrorBottomSheet(
            ErrorParam("Youtube Error", errorMessage.toString(), "OK"),
            requireActivity()
        )
        sharedViewModel.isYtSelected.postValue(false)
        switchYoutube.isChecked = false
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
    }

    private fun enableYoutubeView(visible: Boolean) {
        if (visible) {
            rlYtChannel.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)?.size
                    ?: 0
            ivYtMore.visibility = if (channelsCount > 1) View.VISIBLE else View.GONE
        } else {
            rlYtChannel.visibility = View.GONE
        }
    }

    private fun enableFBView(visible: Boolean) {
        if (visible) {
            rlFBChannel.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)?.size
                    ?: 0
            ivFbMore.visibility = if (channelsCount > 1) View.VISIBLE else View.GONE
        } else {
            rlFBChannel.visibility = View.GONE
        }
    }

}
