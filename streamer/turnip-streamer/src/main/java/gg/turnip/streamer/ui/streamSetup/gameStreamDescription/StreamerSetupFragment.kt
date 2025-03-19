package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import com.facebook.AccessToken
import com.facebook.GraphResponse
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.auth.helper.FbConnectHelper
import gg.turnip.auth.helper.TwitchBrandSignInHelper
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.data.CustomRTMP
import gg.turnip.streamer.databinding.FragmentStreamSetupBinding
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


/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupFragment : BaseNavFragment(R.layout.fragment_stream_setup), FbConnectHelper.OnFbSignInListener,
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

    val mBinding : FragmentStreamSetupBinding by viewBinding(FragmentStreamSetupBinding::bind)

    lateinit var create_bt : TextView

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
                mBinding.registrationSwitch.isPressed = true
                mBinding.registrationSwitch.performClick()
                /*  onClickSwitchYt(switchYoutube.isChecked)
                  if (v.id != R.id.switchYoutube) switchYoutube.isChecked = !switchYoutube.isChecked*/
            }

            R.id.rlFbLayout -> {
                mBinding.switchFb.isPressed = true
                mBinding.switchFb.performClick()
                // onClickSwitchFb(switchFb.isChecked)
                // if (v.id != R.id.switchFb) switchFb.isChecked = !switchFb.isChecked
            }
            R.id.rlTwitchLayout -> {
                Prefs.putBoolean(
                    SHOW_NEW_BADGE_FOR_TWITCH,
                    false
                )
                mBinding.tvNewHighlighter.visibility = View.GONE

                mBinding.switchTwitch.isPressed = true
                mBinding.switchTwitch.performClick()
            }

            R.id.rtmpSwitch -> {
                mBinding.switchRTMP.isPressed = true
                mBinding.switchRTMP.performClick()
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
                mBinding.checkBoxPrivateStream.apply {
                    isPressed = true
                    performClick()
                }
            R.id.llWatchPartyLayout ->
                mBinding.checkBoxWatchParty.apply {
                    isPressed = true
                    performClick()
                }
            R.id.editRTMP -> {
                AddCustomRTMPBottomSheet.newInstance(
                    mBinding.rtmpUrl.text.toString(),
                    mBinding.rtmpKey.text.toString()
                ).show(childFragmentManager, "custom_rtmp_bottomSheet")
            }

            R.id.rlYtDelay -> {
                Prefs.putBoolean(SHOW_NEW_BADGE_FOR_STREAM_DELAY,false)
                mBinding.delayNewHighlighter.visibility = View.GONE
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
        create_bt = mBinding.root.findViewById(R.id.create_bt)
        recommendedQuality = sharedViewModel.getRecommendedQuality()
        recommendedQuality?.let {
            sharedViewModel.setSelectedQuality(it)
        }
        mBinding.tvStreamQualityDesc.text = recommendedQuality?.let { "Recommended · ${it.network_req}" }
        mBinding.streamQualitySelector.text = recommendedQuality?.quality

        create_bt.text = resources.getString(R.string.next_stream_preview_text)

        wireListeners()
        wireObserver(requireActivity())

        val userSessionCounter = Prefs.getInt(SESSION_COUNTER, 0)
        val showNewTwitchBadge = Prefs.getBoolean(SHOW_NEW_BADGE_FOR_TWITCH, true)
        val showNewStreamDelayBadge = Prefs.getBoolean(SHOW_NEW_BADGE_FOR_STREAM_DELAY, true)

        if(showNewTwitchBadge){
            mBinding.tvNewHighlighter.visibility = View.VISIBLE
        }
        if(showNewStreamDelayBadge){
            mBinding.delayNewHighlighter.visibility = View.VISIBLE
        }

        if (userSessionCounter >= 3) {
            mBinding.tvNewHighlighter.visibility = View.GONE
            mBinding.delayNewHighlighter.visibility = View.GONE
        }
        setUpStreamMode()
    }

    private fun setUpStreamMode() {
        updateStreamModeView()
        mBinding.portraitToggle.setOnClickListener(this)
        mBinding.landscapeToggle.setOnClickListener(this)
    }

    private fun updateStreamModeView() {
        val isLandscape = sharedViewModel.landScapeMode
        if (isLandscape) {
            mBinding.portraitToggle.isSelected = false
            mBinding.landscapeToggle.isSelected = true
            mBinding.tvStreamModeDesc.text = getString(R.string.landscape)
        } else {
            mBinding.portraitToggle.isSelected = true
            mBinding.landscapeToggle.isSelected = false
            mBinding.tvStreamModeDesc.text = getString(R.string.portrait)
        }
    }

    private fun logAnalytics() {
        AnalyticsApiImpl.setScreen(
            requireContext(), Constants.STREAM_SETUP, Constants.PROP_STREAM_SETTINGS
        )
        AnalyticsApiImpl.trackOnFirebase(requireContext(),Constants.FA_STREAM_SETTINGS,null)
        //AnalyticsApiImpl.trackOnFacebook(requireContext(),Constants.FA_STREAM_SETTINGS)
    }

    private fun wireListeners() {
        mBinding.btnBack.setOnClickListener(this)
        create_bt.setOnClickListener(this)
        mBinding.rlYtLaout.setOnClickListener(this)
        mBinding.rlFbLayout.setOnClickListener(this)
        mBinding.rlTwitchLayout.setOnClickListener(this)
        mBinding.streamQualitySelector.setOnClickListener(this)
        mBinding.llStreamLayout.setOnClickListener(this)
        mBinding.rlYtChannel.setOnClickListener(this)
        mBinding.rlYtDelay.setOnClickListener(this)
        mBinding.rlFBChannel.setOnClickListener(this)
        mBinding.rlTwitchChannel.setOnClickListener(this)
        mBinding.llPrivateStreamLayout.setOnClickListener(this)
        mBinding.editRTMP.setOnClickListener(this)



        mBinding.switchFb.setOnCheckedChangeListener { buttonView, isChecked ->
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


        mBinding.switchRTMP.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isChecked && mBinding.rtmpDetails.visibility == View.VISIBLE) {
                return@setOnCheckedChangeListener
            }
            Log.d(TAG, "setOnCheckedChangeListener: $isChecked")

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

        mBinding.registrationSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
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

        mBinding.switchTwitch.setOnCheckedChangeListener { buttonView, isChecked ->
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


        mBinding.checkBoxPrivateStream.setOnCheckedChangeListener { buttonView, isChecked ->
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
        mBinding.checkBoxWatchParty.setOnCheckedChangeListener { buttonView, isChecked ->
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
//        sharedViewModel.streamingAccounts[StreamerSharedViewModel.StreamingPlatform.CUSTOM]?.let {
//            val account = it[0]
//            mBinding.rtmpUrl.text = account.rtmpUrl
//            mBinding.rtmpKey.text = account.streamkey
//        }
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
                unSelectOtherOptions(
                    enableTwitch = false,
                    enableFB = false,
                    enableYT = true,
                    enableCustom = false
                )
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
                unSelectOtherOptions(
                    enableTwitch = false,
                    enableFB = true,
                    enableYT = false,
                    enableCustom = false
                )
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
                    Log.d(TAG, "onClickSwitchRTMP: change value")
                    mBinding.switchRTMP.isChecked = false
                } else if (mBinding.rtmpUrl.text.isNullOrEmpty() || mBinding.rtmpKey.text.isNullOrEmpty()) {
                    AddCustomRTMPBottomSheet.newInstance(null, null)
                        .show(childFragmentManager, "custom_rtmp_bottomsheet")
                    Log.d(TAG, "onClickSwitchRTMP: change value")

                    mBinding.switchRTMP.isChecked = false
                } else {
                    addRTMPtoSelectedAccount()
                }
                sharedViewModel.isCustomRtmpSelected.postValue(true)
                unSelectOtherOptions(
                    enableTwitch = false,
                    enableFB = false,
                    enableYT = false,
                    enableCustom = true
                )
            }
            false -> {
                sharedViewModel.isCustomRtmpSelected.postValue(false)
                removeRTMPasSelectedAccount()
            }
        }
        updateNextButtonState()
    }

    private fun removeRTMPasSelectedAccount() {
        mBinding.rtmpDetails.visibility = View.GONE
        sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.CUSTOM)
    }

    private fun addRTMPtoSelectedAccount() {
        val rtmpAccounts =
            sharedViewModel.streamingAccounts[StreamerSharedViewModel.StreamingPlatform.CUSTOM]
        sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.CUSTOM)
        if (rtmpAccounts?.size != 0) {
            sharedViewModel.setSelectedAccount(
                StreamerSharedViewModel.StreamingPlatform.CUSTOM,
                rtmpAccounts?.get(0)
            )
        }
        mBinding.rtmpDetails.visibility = View.VISIBLE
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

                unSelectOtherOptions(
                    enableTwitch = true,
                    enableFB = false,
                    enableYT = false,
                    enableCustom = false
                )
            }
            false -> {
                sharedViewModel.istwitchSelected.postValue(false)
                enableTwitchView(false)
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.TWITCH)
            }
        }
    }

    private fun unSelectOtherOptions(enableTwitch : Boolean, enableFB : Boolean, enableYT : Boolean, enableCustom : Boolean) {
        Log.d(TAG, "switchRTMP: ")
        if (!enableCustom && sharedViewModel.isCustomRtmpSelected.value == true) {
            mBinding.switchRTMP.isChecked = false
            onClickSwitchRTMP(false)
        }
        if (!enableTwitch && sharedViewModel.istwitchSelected.value == true) {
            mBinding.switchTwitch.isChecked = false
            onClickSwitchTwitch(false)
        }
        if (!enableFB && sharedViewModel.isFbSelected.value == true) {
            mBinding.switchFb.isChecked = false
            onClickSwitchFb(false)
        }
        if (!enableYT && sharedViewModel.isYtSelected.value == true) {
            mBinding.registrationSwitch.isChecked = false
            onClickSwitchYt(false)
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
                    if (mBinding.registrationSwitch.isChecked) showChannelSelectionDialog(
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
                    if (mBinding.switchFb.isChecked) showChannelSelectionDialog(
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
                    if (mBinding.switchTwitch.isChecked) showChannelSelectionDialog(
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

                else -> {}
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
                        mBinding.registrationSwitch.isChecked = false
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
                        mBinding.switchTwitch.isChecked = false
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
                            mBinding.switchFb.isChecked = false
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
            Log.d(TAG, "wireObserver: isCustomRtmpSelected isChecked")
            mBinding.switchRTMP.isChecked = it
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
                        mBinding.registrationSwitch.isChecked = it.second

                    }
                    StreamerSharedViewModel.StreamingPlatform.TWITCH -> {
                        mBinding.switchTwitch.isChecked = it.second

                    }

                    else -> {}
                }

        })
        sharedViewModel.selectedStreamQuality.observe(viewLifecycleOwner, Observer {
            /**
             * show/hide next button
             * */
            if (it != null) {
                // "${it.quality}.${it.network_req}"
                mBinding.streamQualitySelector.text = it.quality
                mBinding.tvStreamQualityDesc.text =
                    if (it.quality == sharedViewModel.getRecommendedQuality()?.quality) "Recommended · ${it.network_req}" else "${it.network_req}"
            }
        })

        sharedViewModel.selectedStreamDelay.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                mBinding.tvYoutubeDelayValue.text = it.delayTitle
                if(it.delayValueInSec == 0){
                    mBinding.tvYoutubeDelay.text = "Add Delay"
                }else {
                    mBinding.tvYoutubeDelay.text = "Stream delay "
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
            || sharedViewModel.isYtSelected.value == true || mBinding.switchRTMP.isChecked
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
            mBinding.tvYouTubeChannelName.text = it.title
            mBinding.tvYouTubeSubscribers.text =
                it.statistics?.subscriberCount.toString() + " subscribers" + " · " + it.statistics?.viewCount.toString() + " views"
            if (it.thumbnailUrl != null) Glide.with(requireContext()).load(it.thumbnailUrl)
                .into(mBinding.ivYTChannel)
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
            mBinding.tvFbChannelName.text = it.title
            if (it.statistics != null) {
                mBinding.tvFbSubscribers.text =
                    it.statistics.subscriberCount?.toString() + " subscribers" + " · " + it.statistics.viewCount.toString() + " views"
            }
            if (it.thumbnailUrl != null) Glide.with(requireContext()).load(it.thumbnailUrl)
                .into(mBinding.ivFBChannel)
        } ?: enableFBView(false)
    }


    @SuppressLint("SetTextI18n")
    private fun showTwitchChannel(data: StreamingAccount?) {
        data?.let {
            enableTwitchView(true)
            mBinding.tvTwitchChannelName.text = it.title
            mBinding.tvTwitchSubscribers.text =
                it.statistics?.subscriberCount.toString()
                    .trim() + " subscribers" + " · " + it.statistics?.viewCount.toString() + " views"
            if (it.thumbnailUrl != null) Glide.with(requireContext()).load(it.thumbnailUrl)
                .into(mBinding.ivTwitchChannel)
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
        mBinding.switchFb.isChecked = false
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

    private fun enableYoutubeView(visible: Boolean) {
        if (visible) {
            mBinding.rlYtChannel.visibility = View.VISIBLE
            mBinding.rlYtDelay.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)?.size
                    ?: 0
            mBinding.ivYtMore.visibility = /*if (channelsCount > 1)*/ View.VISIBLE /*else View.GONE*/
        } else {
            mBinding.rlYtChannel.visibility = View.GONE
            mBinding.rlYtDelay.visibility = View.GONE

        }
    }


    private fun enableFBView(visible: Boolean) {
        if (visible) {
            mBinding.rlFBChannel.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)?.size
                    ?: 0
            mBinding.ivFbMore.visibility =/* if (channelsCount > 1)*/ View.VISIBLE /*else View.GONE*/
        } else {
            mBinding.rlFBChannel.visibility = View.GONE
        }
    }

    private fun enableTwitchView(visible: Boolean) {
        if (visible) {
            mBinding.rlTwitchChannel.visibility = View.VISIBLE
            val channelsCount =
                sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.TWITCH)?.size
                    ?: 0
            mBinding.ivTwitchMore.visibility = /*if (channelsCount > 1)*/ View.VISIBLE /*else View.GONE*/
        } else {
            mBinding.rlTwitchChannel.visibility = View.GONE
        }
    }

    @SuppressLint("SetTextI18n")
    private fun enablePrivateStream(enablePrivateStream: Boolean, activity: FragmentActivity) {
        sharedViewModel.isStreamPrivate = enablePrivateStream
        mBinding.checkBoxPrivateStream.isChecked = enablePrivateStream
        if (enablePrivateStream) {
            mBinding.tvStreamPrivate.text =
                activity.resources.getString(R.string.private_stream) + " ON"
            mBinding.tvStreamPrivateDesc.text =
                activity.resources.getString(R.string.stream_will_only_be_visible_to) + " you"
            Glide.with(requireContext()).load(R.drawable.ic_eye_off)
                .into(mBinding.viewStreamPrivate)
        } else {
            mBinding.tvStreamPrivate.text =
                activity.resources.getString(R.string.private_stream) + " OFF"
            mBinding.tvStreamPrivateDesc.text =
                activity.resources.getString(R.string.stream_will_be_visible_to) + " everyone"
            Glide.with(requireContext()).load(R.drawable.ic_eye)
                .into(mBinding.viewStreamPrivate)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        val userSessionCounter = Prefs.getInt(SESSION_COUNTER, 0)
        Prefs.putInt(SESSION_COUNTER, userSessionCounter + 1)
    }

    fun onCustomRTMPAdded(customRTMP: CustomRTMP) {
        sharedViewModel.syncCustomRTMP(customRTMP)
    }


    private fun initiateLogin() {
        val loginDialog = SignUpDialogFragment.newInstance()
        loginDialog.show(childFragmentManager, "login_fragment")
    }

}
