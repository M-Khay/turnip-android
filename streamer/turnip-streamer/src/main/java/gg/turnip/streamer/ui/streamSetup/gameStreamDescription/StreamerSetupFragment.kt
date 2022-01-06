package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.facebook.AccessToken
import com.facebook.GraphResponse
import com.facebook.appevents.AppEventsConstants
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.helper.FbConnectHelper
import gg.turnip.auth.helper.TwitchBrandSignInHelper
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.data.CustomRTMP
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.login.SignUpDialogFragment
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.customRTMP.AddCustomRTMPBottomSheet
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay.StreamDelayBottomSheet
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.utils.*
import kotlinx.android.synthetic.main.fragment_stream_setup.*
import kotlinx.android.synthetic.main.stream_setup_footer_layout.*


/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupFragment : BaseNavFragment(), FbConnectHelper.OnFbSignInListener,
    View.OnClickListener {
    private val TAG = StreamerSetupFragment::class.java.simpleName
    private val SHOW_NEW_BADGE_FOR_TWITCH: String = "show_new_badge_for_twitch"
    private val SHOW_NEW_BADGE_FOR_STREAM_DELAY: String = "stream_delay_new_badge"
    private val SESSION_COUNTER : String = "session_counter"
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private val fbConnectHelper = FbConnectHelper(this, this)
    private val youtubeBrandSignInHelper = YoutubeBrandSignInHelper.instance
    private val twitchBrandSignInHelper = TwitchBrandSignInHelper.instance

    private val viewModel: StreamSetupViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })
    private var recommendedQuality: StreamQualityModel? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_stream_setup, container, false)
    }


    override fun onResume() {
        super.onResume()
        App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()

    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnBack -> requireActivity().onBackPressed()

            R.id.create_bt -> {
                if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        viewModel.permissionsToAsk
                    )
                ) {
                    sharedViewModel.permissionRequested.clear()
                    sharedViewModel.permissionRequested.addAll(viewModel.permissionsToAsk)

                    PermissionHelper.requestPermissions(
                        requireParentFragment().requireParentFragment(),
                        viewModel.permissionsToAsk, PermissionHelper.REQUEST_CODE_PERMISSION
                    ) {
                        //TODO: need to handle it properly
                        PermissionConfirmationDialog.getInstance(
                            "Require these permission to stream",
                            it
                        ).show(
                            requireParentFragment().requireParentFragment().childFragmentManager,
                            "Permission Dialog"
                        )
                    }
                } else {
                    goToNext()
                }
            }

            R.id.rlYtLaout -> {
                registrationSwitch.isPressed = true
                registrationSwitch.performClick()
                /*  onClickSwitchYt(switchYoutube.isChecked)
                  if (v.id != R.id.switchYoutube) switchYoutube.isChecked = !switchYoutube.isChecked*/
            }

            R.id.rlFbLayout -> {
                switchFb.isPressed = true
                switchFb.performClick()
                // onClickSwitchFb(switchFb.isChecked)
                // if (v.id != R.id.switchFb) switchFb.isChecked = !switchFb.isChecked
            }
            R.id.rlTwitchLayout -> {
                Prefs.putBoolean(
                    SHOW_NEW_BADGE_FOR_TWITCH,
                    false
                ) 
                tvNewHighlighter.visibility = View.GONE

                switchTwitch.isPressed = true
                switchTwitch.performClick()
            }

            R.id.rtmpSwitch -> {
                switchRTMP.isPressed = true
                switchRTMP.performClick()
                // onClickSwitchFb(switchFb.isChecked)
                // if (v.id != R.id.switchFb) switchFb.isChecked = !switchFb.isChecked
            }

            R.id.streamQualitySelector, R.id.llStreamLayout -> {
                val dialog =
                    StreamQualityDialog.getInstance(recommendedQuality)
                dialog.show(
                    requireParentFragment().requireParentFragment().childFragmentManager,
                    dialog.tag
                )
            }

            R.id.rlYtChannel ->
                showChannelSelectionDialog(
                    StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                )

            R.id.rlFBChannel -> showChannelSelectionDialog(
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
            )

            R.id.rlTwitchChannel -> showChannelSelectionDialog(
                StreamerSharedViewModel.StreamingPlatform.TWITCH
            )

            R.id.llPrivateStreamLayout ->
                checkBoxPrivateStream.apply {
                    isPressed = true
                    performClick()
                }
            R.id.llWatchPartyLayout ->
                checkBoxWatchParty.apply {
                    isPressed = true
                    performClick()
                }
            R.id.editRTMP -> {
                AddCustomRTMPBottomSheet.newInstance(
                    rtmp_url.text.toString(),
                    rtmp_key.text.toString()
                ).show(childFragmentManager, "custom_rtmp_bottomSheet")
            }

            R.id.rlYtDelay -> {
                Prefs.putBoolean(SHOW_NEW_BADGE_FOR_STREAM_DELAY,false)
                delayNewHighlighter.visibility = View.GONE
                StreamDelayBottomSheet().show(childFragmentManager, StreamDelayBottomSheet().tag)
            }

            R.id.landscape_toggle -> {
                toggleStreamMode(true)
            }

            R.id.portrait_toggle -> {
                toggleStreamMode(false)
            }
        }
    }

    private fun toggleStreamMode(landscape : Boolean) {
        sharedViewModel.landScapeMode = landscape
        updateStreamModeView()
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        logAnalytics()

        recommendedQuality = sharedViewModel.getRecommendedQuality()
        recommendedQuality?.let {
            sharedViewModel.setSelectedQuality(it)
        }
        tvStreamQualityDesc.text = recommendedQuality?.let { "Recommended · ${it.network_req}" }
        streamQualitySelector.text = recommendedQuality?.quality

        create_bt.text = resources.getString(R.string.next_stream_preview_text)

        wireListeners()
        wireObserver(requireActivity())

        val userSessionCounter = Prefs.getInt(SESSION_COUNTER, 0)
        val showNewTwitchBadge = Prefs.getBoolean(SHOW_NEW_BADGE_FOR_TWITCH, true)
        val showNewStreamDelayBadge = Prefs.getBoolean(SHOW_NEW_BADGE_FOR_STREAM_DELAY, true)

        if(showNewTwitchBadge){
            tvNewHighlighter.visibility = View.VISIBLE
        }
        if(showNewStreamDelayBadge){
            delayNewHighlighter.visibility = View.VISIBLE
        }

        if (userSessionCounter >= 3) {
            tvNewHighlighter.visibility = View.GONE
            delayNewHighlighter.visibility = View.GONE
        }
        setUpStreamMode()
    }

    private fun setUpStreamMode() {
        updateStreamModeView()
        portrait_toggle.setOnClickListener(this)
        landscape_toggle.setOnClickListener(this)
    }

    private fun updateStreamModeView() {
        val isLandscape = sharedViewModel.landScapeMode
        if (isLandscape) {
            portrait_toggle.isSelected = false
            landscape_toggle.isSelected = true
            tvStreamModeDesc.text = getString(R.string.landscape)
        } else {
            portrait_toggle.isSelected = true
            landscape_toggle.isSelected = false
            tvStreamModeDesc.text = getString(R.string.portrait)
        }
    }

    private fun logAnalytics() {
        AnalyticsApiImpl.setScreen(
            requireContext(), Constants.STREAM_SETUP, Constants.PROP_STREAM_SETTINGS
        )
        AnalyticsApiImpl.trackOnFirebase(requireContext(),Constants.FA_STREAM_SETTINGS,null)
        AnalyticsApiImpl.trackOnFacebook(requireContext(),Constants.FA_STREAM_SETTINGS)
    }

    private fun wireListeners() {
        btnBack.setOnClickListener(this)
        create_bt.setOnClickListener(this)
        rlYtLaout.setOnClickListener(this)
        rlFbLayout.setOnClickListener(this)
        rlTwitchLayout.setOnClickListener(this)
        streamQualitySelector.setOnClickListener(this)
        llStreamLayout.setOnClickListener(this)
        rlYtChannel.setOnClickListener(this)
        rlYtDelay.setOnClickListener(this)
        rlFBChannel.setOnClickListener(this)
        rlTwitchChannel.setOnClickListener(this)
        llPrivateStreamLayout.setOnClickListener(this)
        editRTMP.setOnClickListener(this)



        switchFb.setOnCheckedChangeListener { buttonView, isChecked ->
            //doing this because while coming back from landscape switch listeners are automatically
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            AnalyticsApiImpl.track(
                requireContext(), Constants.TOGGLE + Constants.RTMP, Property(
                    Constants.TOGGLE.toLowerCase(), isChecked.toString()
                )
            )
            onClickSwitchFb(isChecked)
        }

        switchRTMP.setOnCheckedChangeListener { buttonView, isChecked ->
            //doing this because while coming back from landscape switch listeners are automatically
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            AnalyticsApiImpl.track(
                requireContext(), Constants.TOGGLE + Constants.FB, Property(
                    Constants.TOGGLE.toLowerCase(), isChecked.toString()
                )
            )
            onClickSwitchRTMP(isChecked)
        }

        registrationSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            AnalyticsApiImpl.track(
                requireContext(), Constants.TOGGLE + Constants.YT, Property(
                    Constants.TOGGLE.toLowerCase(), isChecked.toString()
                )
            )
            onClickSwitchYt(isChecked)
        }

        switchTwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            AnalyticsApiImpl.track(
                requireContext(), Constants.TOGGLE + Constants.TWITCH, Property(
                    Constants.TOGGLE.toLowerCase(), isChecked.toString()
                )
            )
            onClickSwitchTwitch(isChecked)

        }


        checkBoxPrivateStream.setOnCheckedChangeListener { buttonView, isChecked ->
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TOGGLE_PRIVATE_STREAM,
                Property(Constants.PROP_PRIVATE_STREAM, isChecked.toString())
            )
            enablePrivateStream(isChecked, requireActivity())
        }
        checkBoxWatchParty.setOnCheckedChangeListener { buttonView, isChecked ->
            if (!buttonView.isPressed) {
                return@setOnCheckedChangeListener
            }
            sharedViewModel.isWatchPartyEnabled = isChecked
        }

        if (sharedViewModel.isFbSelected.value == true) showFBChannel(
            sharedViewModel.getSelectedChannel(
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
            )
        ) else enableFBView(false)
        if (sharedViewModel.isYtSelected.value == true) showYouTubeChannel(
            sharedViewModel.getSelectedChannel(
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE
            )
        ) else enableYoutubeView(false)
        if (sharedViewModel.istwitchSelected.value == true) showTwitchChannel(
            sharedViewModel.getSelectedChannel(
                StreamerSharedViewModel.StreamingPlatform.TWITCH
            )
        ) else enableTwitchView(false)

        enablePrivateStream(sharedViewModel.isStreamPrivate, requireActivity())

        setupCustomRTMP()

    }

    private fun setupCustomRTMP() {
        sharedViewModel.streamingAccounts[StreamerSharedViewModel.StreamingPlatform.CUSTOM]?.let {
            val account = it[0]
            rtmp_url.text = account.rtmpUrl
            rtmp_key.text = account.streamkey
        }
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
                    loginWithYoutube(null)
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
                    loginWithFacebook(null)
                }
            }
            false -> {
                sharedViewModel.isFbSelected.postValue(false)
                enableFBView(false)
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
            }
        }
    }

    private fun onClickSwitchRTMP(isChecked: Boolean) {
        when (isChecked) {
            true -> {
                if (AuthUtils.isUserTokenPresent().not()) {
                    initiateLogin()
                    switchRTMP.isChecked = false
                } else if (rtmp_url.text.isNullOrEmpty() || rtmp_key.text.isNullOrEmpty()) {
                    AddCustomRTMPBottomSheet.newInstance(null, null)
                        .show(childFragmentManager, "custom_rtmp_bottomsheet")
                    switchRTMP.isChecked = false
                } else {
                    addRTMPtoSelectedAccount()
                }
            }
            false -> {
                removeRTMPasSelectedAccount()
            }
        }
        updateNextButtonState()
    }

    private fun removeRTMPasSelectedAccount() {
        rtmpDetails.visibility = View.GONE
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.CUSTOM)
    }

    private fun addRTMPtoSelectedAccount() {
        val rtmpAccounts =
            sharedViewModel.streamingAccounts[StreamerSharedViewModel.StreamingPlatform.CUSTOM]
        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.CUSTOM)
        Log.d(TAG, "onClickSwitchRTMP: rtmpAccounts $rtmpAccounts")
        if (rtmpAccounts?.size != 0) {
            sharedViewModel.setSelectedAccount(
                StreamerSharedViewModel.StreamingPlatform.CUSTOM,
                rtmpAccounts?.get(0)
            )
        }
        rtmpDetails.visibility = View.VISIBLE
    }

    private fun onClickSwitchTwitch(isChecked: Boolean) {
        when (isChecked) {
            true -> {
                if (AuthUtils.isUserTokenPresent() && sharedViewModel.getAccountsForPlatform(
                        StreamerSharedViewModel.StreamingPlatform.TWITCH
                    ) != null
                ) {
                    sharedViewModel.istwitchSelected.postValue(true)
                    sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.TWITCH)
                    showTwitchChannel(requireActivity())
                } else {
                    loginWithTwitch(null)
                }
            }
            false -> {
                sharedViewModel.istwitchSelected.postValue(false)
                enableTwitchView(false)
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.TWITCH)
            }
        }
    }

    private fun enableNextButton(isEnable: Boolean) {
        if (isEnable) {
            create_bt.alpha = 1f
            create_bt.isEnabled = true
        } else {
            create_bt.alpha = 0.5f
            create_bt.isEnabled = false
        }
    }

    private fun enableNextButton(switch: SwitchCompat, isEnable: Boolean) {
        if (isEnable) {
            switch.isChecked = true
            create_bt.alpha = 1f
            create_bt.isEnabled = true
        } else {
            create_bt.alpha = 0.5f
            create_bt.isEnabled = false
            switch.isChecked = false
        }
    }

    private fun showChannelSelectionDialog(
        platform: StreamerSharedViewModel.StreamingPlatform
    ) {
        if (!StreamChannelDialog.newInstance(platform).isVisible) StreamChannelDialog.newInstance(
            platform
        ).run {
            show(
                this@StreamerSetupFragment.requireParentFragment()
                    .requireParentFragment().childFragmentManager, tag
            )
        }
    }

    private fun showYoutubeChannel(activity: FragmentActivity) {
        sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
            ?.let {
                if (it.isNotEmpty()) if (it.size == 1) {
                    sharedViewModel.setSelectedAccount(
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE,
                        it[0]
                    )
                    showYouTubeChannel(it[0])
                } else {
                    if (registrationSwitch.isChecked) showChannelSelectionDialog(
                        StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                    )
                }
            }
    }

    private fun showFBChannel(activity: FragmentActivity) {
        sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
            ?.let {
                if (it.isNotEmpty()) if (it.size == 1) {
                    sharedViewModel.setSelectedAccount(
                        StreamerSharedViewModel.StreamingPlatform.FACEBOOK,
                        it[0]
                    )
                    showFBChannel(it[0])
                } else {
                    if (switchFb.isChecked) showChannelSelectionDialog(
                        StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                    )
                }
            }
    }

    private fun showTwitchChannel(activity: FragmentActivity) {
        sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.TWITCH)
            ?.let {
                if (it.isNotEmpty()) if (it.size == 1) {
                    sharedViewModel.setSelectedAccount(
                        StreamerSharedViewModel.StreamingPlatform.TWITCH,
                        it[0]
                    )
                    showTwitchChannel(it[0])
                } else {
                    if (switchTwitch.isChecked) showChannelSelectionDialog(
                        StreamerSharedViewModel.StreamingPlatform.TWITCH
                    )
                }
            }
    }

    private fun wireObserver(activity: FragmentActivity) {
        //Delay is added to remove sudden change of screen
        sharedViewModel.permissionGranted.observe(viewLifecycleOwner, Observer {
            if (it != null && !sharedViewModel._permissionAlreadyGranted) Handler().postDelayed({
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
                StreamerSharedViewModel.StreamingPlatform.TWITCH -> {
                    /***/
                    showTwitchChannel(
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
                    it.data.streamingAccounts?.let { it1 ->
                        sharedViewModel.processStreamingAccounts(
                            it1
                        )
                    }
                    showYoutubeChannel(requireActivity())
                    sharedViewModel.isYtSelected.postValue(true)

                } else {
                    if (!AuthUtils.isUserTokenPresent() || sharedViewModel.getAccountsForPlatform(
                            StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                        ) == null
                    ) {
                        registrationSwitch.isChecked = false
                        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                        sharedViewModel.isYtSelected.postValue(false)
                    } else {
                        showChannelSelectionDialog(
                            StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                        )
                    }

                }
            }
        })

        sharedViewModel.twitchAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Twitch Channel UI
             * */
            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            ) {
                if (it != null) {
                    it.data.streamingAccounts?.let { it1 ->
                        sharedViewModel.processStreamingAccounts(
                            it1
                        )
                    }
                    showTwitchChannel(requireActivity())
                    sharedViewModel.istwitchSelected.postValue(true)

                } else {
                    if (!AuthUtils.isUserTokenPresent() || sharedViewModel.getAccountsForPlatform(
                            StreamerSharedViewModel.StreamingPlatform.TWITCH
                        ) == null
                    ) {
                        switchTwitch.isChecked = false
                        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.TWITCH)
                        sharedViewModel.istwitchSelected.postValue(false)
                    } else {
                        showChannelSelectionDialog(
                            StreamerSharedViewModel.StreamingPlatform.TWITCH
                        )
                    }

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
                        it.data.streamingAccounts?.let { it1 ->
                            sharedViewModel.processStreamingAccounts(
                                it1
                            )
                        }
                        /***/
                        showFBChannel(requireActivity())
                        sharedViewModel.isFbSelected.postValue(true)

                    } else {
                        if (!AuthUtils.isUserTokenPresent() || sharedViewModel.getAccountsForPlatform(
                                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                            ) == null
                        ) {
                            switchFb.isChecked = false
                            sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                            sharedViewModel.isFbSelected.postValue(false)
                        } else {
                            showChannelSelectionDialog(
                                StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                            )
                        }
                    }
                }
            })

        sharedViewModel.isYtSelected.observe(viewLifecycleOwner, Observer {
            updateNextButtonState()
        })

        sharedViewModel.isFbSelected.observe(viewLifecycleOwner, Observer {
            updateNextButtonState()
        })
        sharedViewModel.istwitchSelected.observe(viewLifecycleOwner, Observer {
            updateNextButtonState()
        })

        sharedViewModel.isCustomRtmpSelected.observe(viewLifecycleOwner, Observer {
            switchRTMP.isChecked = it
            if (it) {
                addRTMPtoSelectedAccount()
                setupCustomRTMP()
            } else {
                removeRTMPasSelectedAccount()
            }
            updateNextButtonState()
        })

        sharedViewModel.isChromeCustomTabClosed.observe(viewLifecycleOwner, Observer {
            if (viewLifecycleOwner.lifecycle
                    .currentState == Lifecycle.State.RESUMED
            )
                when (it.first) {
                    StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> {
                        registrationSwitch.isChecked = it.second

                    }
                    StreamerSharedViewModel.StreamingPlatform.TWITCH -> {
                        switchTwitch.isChecked = it.second

                    }
                }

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

        sharedViewModel.selectedStreamDelay.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                tvYoutubeDelayValue.text = it.delayTitle
                if(it.delayValueInSec == 0){
                    tvYoutubeDelay.text = "Add Delay"
                }else {
                    tvYoutubeDelay.text = "Stream delay "
                }
            }
        })


        sharedViewModel.loginWithFB.observe(
            viewLifecycleOwner,
            Observer {
                if (it != null) if (it) loginWithFacebook(false)
            })

        sharedViewModel.loginWithYt.observe(
            viewLifecycleOwner,
            Observer {
                if (it != null) if (it) loginWithYoutube(false)
            })

        sharedViewModel.loginWithTwitch.observe(
            viewLifecycleOwner,
            Observer {
                if (it != null) if (it) loginWithTwitch(false)
            })

    }

    private fun updateNextButtonState() {
        if (sharedViewModel.isFbSelected.value == true || sharedViewModel.istwitchSelected.value == true
            || sharedViewModel.isYtSelected.value == true || switchRTMP.isChecked
        ) {
            enableNextButton(true)
        } else {
            enableNextButton(false)
        }
    }


    private fun goToNext() {
        if (findNavController().currentDestination?.id == R.id.StreamSetupFragment)
            findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamOverlayWidgetFragment)
    }

    @SuppressLint("SetTextI18n")
    private fun showYouTubeChannel(data: StreamingAccount?) {
        data?.let {
            enableYoutubeView(true)
            tvYouTubeChannelName.text = it.title
            tvYouTubeSubscribers.text =
                it.statistics?.subscriberCount.toString() + " subscribers" + " · " + it.statistics?.viewCount.toString() + " views"
            if (it.thumbnailUrl != null) Glide.with(requireContext()).load(it.thumbnailUrl)
                .into(ivYTChannel)
        } ?: enableYoutubeView(false)
    }

    override fun onStart() {
        super.onStart()
        if (AuthUtils.isUserTokenPresent()) {
            sharedViewModel.meData(AuthUtils.getAccessToken())
        }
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
            if (it.thumbnailUrl != null) Glide.with(requireContext()).load(it.thumbnailUrl)
                .into(ivFBChannel)
        } ?: enableFBView(false)
    }


    @SuppressLint("SetTextI18n")
    private fun showTwitchChannel(data: StreamingAccount?) {
        data?.let {
            enableTwitchView(true)
            tvTwitchChannelName.text = it.title
            tvTwitchSubscribers.text =
                it.statistics?.subscriberCount.toString()
                    .trim() + " subscribers" + " · " + it.statistics?.viewCount.toString() + " views"
            if (it.thumbnailUrl != null) Glide.with(requireContext()).load(it.thumbnailUrl)
                .into(ivTwitchChannel)
        } ?: enableTwitchView(false)
    }


    private fun loginWithYoutube(boolean: Boolean?) {
        youtubeBrandSignInHelper.initialize(
            requireParentFragment().requireParentFragment(),
            Constants.YT_LOGIN_API
        )

        sharedViewModel.loginWithYt.postValue(boolean)
    }

    private fun loginWithTwitch(boolean: Boolean?) {
        twitchBrandSignInHelper.initialize(
            requireParentFragment().requireParentFragment(),
            Constants.TWITCH_LOGIN_API
        )
        sharedViewModel.loginWithTwitch.postValue(boolean)
    }

    private fun loginWithFacebook(boolean: Boolean?) {
        fbConnectHelper.connect(true)
        sharedViewModel.loginWithFB.postValue(boolean)
    }

    override fun OnFbSuccess(graphResponse: GraphResponse?, accessToken: AccessToken) {
        accessToken.token.run {
            viewModel.fbAuthToken.postValue(this)
            sharedViewModel.facebookAuth(StreamerFBAuthParam(this), requireActivity())
            sharedViewModel.fbAuthToken.postValue(this)
            sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
            fbConnectHelper.logout()
        }
    }

    override fun OnFbError(errorMessage: String?) {
        sharedViewModel.isFbSelected.postValue(false)
        switchFb.isChecked = false
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
        Config.showErrorBottomSheet(
            ErrorParam("Facebook Error", errorMessage.toString(), "OK", null),
            requireActivity()
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        fbConnectHelper.onActivityResult(requestCode, resultCode, data)
    }

    /*   override fun OnGSignSuccess(googleSignInAccount: GoogleSignInAccount?) {
           googleSignInAccount?.serverAuthCode.toString().run {
               sharedViewModel.googleAuth(StreamerGoogleAuthParam(this), requireActivity())
               sharedViewModel.googleAuthToken.postValue(this)
               sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
           }
       }*/

    /* override fun OnGSignError(errorMessage: Exception?) {
         sharedViewModel.isYtSelected.postValue(false)
         switchYoutube.isChecked = false
         sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
         Config.showErrorBottomSheet(
             ErrorParam("Youtube Error", errorMessage.toString(), "OK"),
             requireActivity()
         )
     }*/

    private fun enableYoutubeView(visible: Boolean) {
        if (visible) {
            rlYtChannel.visibility = View.VISIBLE
            rlYtDelay.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)?.size
                    ?: 0
            ivYtMore.visibility = /*if (channelsCount > 1)*/ View.VISIBLE /*else View.GONE*/
        } else {
            rlYtChannel.visibility = View.GONE
            rlYtDelay.visibility = View.GONE

        }
    }


    private fun enableFBView(visible: Boolean) {
        if (visible) {
            rlFBChannel.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)?.size
                    ?: 0
            ivFbMore.visibility =/* if (channelsCount > 1)*/ View.VISIBLE /*else View.GONE*/
        } else {
            rlFBChannel.visibility = View.GONE
        }
    }

    private fun enableTwitchView(visible: Boolean) {
        if (visible) {
            rlTwitchChannel.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.TWITCH)?.size
                    ?: 0
            ivTwitchMore.visibility = /*if (channelsCount > 1)*/ View.VISIBLE /*else View.GONE*/
        } else {
            rlTwitchChannel.visibility = View.GONE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun enablePrivateStream(enablePrivateStream: Boolean, activity: FragmentActivity) {
        sharedViewModel.isStreamPrivate = enablePrivateStream
        checkBoxPrivateStream.isChecked = enablePrivateStream
        if (enablePrivateStream) {
            tvStreamPrivate.text =
                activity.resources.getString(R.string.private_stream) + " ON"
            tvStreamPrivateDesc.text =
                activity.resources.getString(R.string.stream_will_only_be_visible_to) + " you"
            Glide.with(requireContext()).load(R.drawable.ic_eye_off)
                .into(viewStreamPrivate)
        } else {
            tvStreamPrivate.text =
                activity.resources.getString(R.string.private_stream) + " OFF"
            tvStreamPrivateDesc.text =
                activity.resources.getString(R.string.stream_will_be_visible_to) + " everyone"
            Glide.with(requireContext()).load(R.drawable.ic_eye)
                .into(viewStreamPrivate)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val userSessionCounter = Prefs.getInt(SESSION_COUNTER, 0)
        Prefs.putInt(SESSION_COUNTER, userSessionCounter + 1)
    }

    fun onCustomRTMPAdded(customRTMP: CustomRTMP) {
        sharedViewModel.syncCustomRTMP(customRTMP)
        updateCustomRTMPLocally(customRTMP)
    }
    private fun updateCustomRTMPLocally(customRTMP: CustomRTMP) {
            rtmp_url.text = customRTMP.url
            rtmp_key.text = customRTMP.key
        }


    private fun initiateLogin() {
        val loginDialog = SignUpDialogFragment.newInstance()
        loginDialog.show(childFragmentManager, "login_fragment")
    }

}
