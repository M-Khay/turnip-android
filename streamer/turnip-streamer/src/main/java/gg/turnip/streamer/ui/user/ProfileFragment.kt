package gg.turnip.streamer.ui.user

import android.content.Intent
import android.graphics.LinearGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.facebook.AccessToken
import com.facebook.GraphResponse
import com.turnipstyle.adapter.TurnipWrapContentViewPager
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.AppApi
import gg.turnip.auth.helper.FbConnectHelper
import gg.turnip.auth.helper.TwitchBrandSignInHelper
import gg.turnip.auth.helper.YoutubeBrandSignInHelper
import gg.turnip.auth.helper.bottomsheet.SignInDialogFragment
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.auth.util.UserUtil
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.appState.AppEventListener
import gg.turnip.streamer.appState.UserStateManager
import gg.turnip.streamer.databinding.FragmentProfileBinding
import gg.turnip.streamer.network.data.kyc.EarningsResponse
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamerError.ErrorParam
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerFBAuthParam
import gg.turnip.streamer.ui.user.adapter.ProfileContentAdapter
import gg.turnip.streamer.ui.user.bottomsheet.DeleteAccountConfirmationBottomSheet
import gg.turnip.streamer.ui.user.bottomsheet.StreamRemoveChannelBottomsheet
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.KEY_PAYMENT_CHARGE_TEXT
import gg.turnip.streamer.utils.PermissionHelper
import gg.turnip.streamer.utils.StreamerRemoteConfig
import okhttp3.ResponseBody

class ProfileFragment : BaseNavFragment(), FbConnectHelper.OnFbSignInListener,
    View.OnClickListener {

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private val profileViewModel: ProfileViewModel by viewModels()
    private var fbConnectHelper = FbConnectHelper(this, this)

    private val streamerSharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var deleteAccountConfirmationBottomSheet: DeleteAccountConfirmationBottomSheet? = null

    val mBinding : FragmentProfileBinding by viewBinding(FragmentProfileBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserStateManager.registerAppStateListener(appEventListener)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.PROFILE,
            Constants.PROP_PROFILE
        )
        onMeDataUpdated(view)
        wireClickListeners(view)
        wireObserver(view)

        with(mBinding) {
            tvSignupButton.setOnClickListener(this@ProfileFragment)
            btnLogout.setOnClickListener(this@ProfileFragment)
            tvWriteToUs.setOnClickListener(this@ProfileFragment)
            tvFeedback.setOnClickListener(this@ProfileFragment)
            tvTermsConditions.setOnClickListener(this@ProfileFragment)
            tvPrivacy.setOnClickListener(this@ProfileFragment)
            ivBack.setOnClickListener(this@ProfileFragment)
            tvFAQ.setOnClickListener(this@ProfileFragment)
            tvConnectToDiscord.setOnClickListener(this@ProfileFragment)
            tvVersion.text = Config.getVersion(requireActivity())
            tvFAQ.visibility = if (isStreamModule()) View.VISIBLE else View.GONE
            tvEditName.setOnClickListener(this@ProfileFragment)
            tvDeleteAccount.setOnClickListener(this@ProfileFragment)
            loadingView.visibility = View.GONE
        }
        setUpTabsView()
        onTabSelected(true)
        if (AuthUtils.isUserTokenPresent()) {
            sharedViewModel.meData(AuthUtils.getAccessToken())
        }
    }

    private fun wireClickListeners(view: View) {

        view.findViewById<AppCompatButton>(R.id.btnGotoRecordings).setOnClickListener {
            openRecordingsFolder()
        }

    }

    private fun openRecordingsFolder(): Boolean {
        if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                requireContext(),
                PermissionHelper.RECORDER_PERMISSIONS
            )
        ) {
            streamerSharedViewModel.permissionRequested.clear()
            streamerSharedViewModel.permissionRequested.addAll(PermissionHelper.RECORDER_PERMISSIONS)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                PermissionHelper.requestPermissions(
                    requireParentFragment().requireParentFragment(),
                    PermissionHelper.RECORDER_PERMISSIONS, PermissionHelper.REQUEST_CODE_PERMISSION
                ) {
                    PermissionConfirmationDialog.getInstance(
                        "Require these permission to stream",
                        it
                    ).show(
                        requireParentFragment().requireParentFragment().childFragmentManager,
                        "Permission Dialog"
                    )
                }
            }
        } else {
            gotoRecordingsList()
        }
        return true
    }


    private fun gotoRecordingsList() {
        findNavController().navigate(R.id.recordingListFragment)
    }

    private fun showLoggedInView() {
        val userProfileImage = AuthPrefsUtil.getPrimaryClubIcon()
        val userProfileName = AuthPrefsUtil.getPrimaryClubName()

        with(mBinding) {
            Glide.with(requireContext()).load(userProfileImage)
                .fitCenter()
                .error(R.drawable.ic_turnip_icon_rounded)
                .transform(CenterCrop(), RoundedCorners(72))
                .placeholder(R.drawable.ic_turnip_icon_rounded)
                .into(ivProfilePic as ImageView)

            tvUserName.text = userProfileName

            if (AuthUtils.isUserTokenPresent()) {
                tvEditName.visibility = View.VISIBLE
                tvUserName.visibility = View.VISIBLE
                tvSignupHeading.visibility = View.GONE
                tvSignupButton.visibility = View.GONE

            } else {
                tvEditName.visibility = View.GONE
                tvUserName.visibility = View.GONE
                tvSignupHeading.visibility = View.VISIBLE
                tvSignupButton.visibility = View.VISIBLE
            }
        }
    }

    override fun onStart() {
        super.onStart()
        /**
         * request for medata and save it to shared viewmodel
         * */
        if (AuthUtils.isUserTokenPresent() && parentFragment is StreamerNavHostFragment) {
            sharedViewModel.meData(AuthUtils.getAccessToken())
            showLogoutButton()
        }
    }

    private fun setUpTabsView() {
        with(mBinding) {
            root.findViewById<View>(R.id.stream_info).setOnClickListener {
                onTabSelected(true)
            }

            root.findViewById<View>(R.id.payment_info).setOnClickListener {
                onTabSelected(false)
            }


            root.findViewById<TurnipWrapContentViewPager>(R.id.profile_tab_switcher)?.let {
                it.adapter = ProfileContentAdapter()
                it.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {

                    override fun onPageScrolled(
                        position: Int,
                        positionOffset: Float,
                        positionOffsetPixels: Int
                    ) {
                        //
                    }

                    override fun onPageSelected(position: Int) {
                        onTabSelected(position == 0)
                    }

                    override fun onPageScrollStateChanged(state: Int) {
                        //
                    }

                })
            }
        }
    }

    private fun updateKYCView() {
        val status = Prefs.getString(Constants.KYC_STATUS, "")
        val no_payments_view =mBinding.root.findViewById<View>(R.id.no_payments_view)
        val updateKYC = mBinding.root.findViewById<View>(R.id.updateKYC)
        val no_login_payments = mBinding.root.findViewById<View>(R.id.no_login_payments)
        val payments_coming_soon =mBinding.root.findViewById<View>(R.id.payments_coming_soon)
        when {
            UserUtil.getUserCountry(requireContext())
                .toLowerCase() != "in" && UserUtil.getUserCountry(requireContext())
                .toLowerCase() != "" -> {
                no_payments_view.visibility = View.INVISIBLE
                updateKYC.visibility = View.INVISIBLE
                no_login_payments.visibility = View.INVISIBLE
                payments_coming_soon.visibility = View.VISIBLE
            }
            AuthUtils.isUserTokenPresent().not() -> {
                no_payments_view.visibility = View.INVISIBLE
                updateKYC.visibility = View.INVISIBLE
                no_login_payments.visibility = View.VISIBLE
                view?.findViewById<RelativeLayout>(R.id.google_sign_in)?.setOnClickListener {
                    loginWithYoutube()
                }
                view?.findViewById<RelativeLayout>(R.id.fb_sign_in)?.setOnClickListener {
                    loginWithFacebook()
                }

            }
            status == "completed" -> {
                sharedViewModel.fetchEarningDetails()
                no_login_payments.visibility = View.INVISIBLE
                updateKYC.visibility = View.INVISIBLE
                view?.findViewById<TextView>(R.id.launch_kyc_details)?.setOnClickListener {
                    launchKYCDetails()
                }
            }
            else -> {
                no_payments_view.visibility = View.INVISIBLE
                updateKYC.visibility = View.VISIBLE
                no_login_payments.visibility = View.INVISIBLE

                view?.findViewById<TextView>(R.id.launch_kyc)?.setOnClickListener {
                    findNavController().navigate(R.id.KYCRegistrationFragment)
                }
            }
        }
    }

    private fun launchKYCDetails() {
        findNavController().navigate(R.id.KYCDetailsFragment)
    }


    private fun onTabSelected(isAccounts: Boolean) {
        with(mBinding.root) {
            if (isAccounts) {
                findViewById<TextView>(R.id.stream_account_text).isSelected = true
                findViewById<ImageView>(R.id.account_highlighter).isEnabled = true
                findViewById<TextView>(R.id.payment_text).isSelected = false
                findViewById<ImageView>(R.id.payment_highlighter).isEnabled = false
                findViewById<TurnipWrapContentViewPager>(R.id.profile_tab_switcher).currentItem = 0

            } else {
                findViewById<TextView>(R.id.stream_account_text).isSelected = false
                findViewById<ImageView>(R.id.account_highlighter).isEnabled = false
                findViewById<TextView>(R.id.payment_text).isSelected = true
                findViewById<ImageView>(R.id.payment_highlighter).isEnabled = true
                findViewById<TurnipWrapContentViewPager>(R.id.profile_tab_switcher).currentItem = 1
            }
        }
    }

    private fun wireObserver(view: View) {
        profileViewModel.deleteProfileResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ResponseBody> -> {
                    profileViewModel.logoutUser()
                }
                is Failed -> {
                    deleteAccountConfirmationBottomSheet?.dismiss()

                }

                else -> {}
            }
        }
        sharedViewModel.googleAuthToken.observe(viewLifecycleOwner, Observer {
            mBinding.loadingView.visibility = View.VISIBLE

        })
        sharedViewModel.googleAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Google Channel UI
             * */

            if (it != null) {
                it.data.streamingAccounts?.let { it1 -> sharedViewModel.processStreamingAccounts(it1) }
                onMeDataUpdated(view)
            } else {
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
            }
            mBinding.loadingView.visibility = View.GONE
        })





        sharedViewModel.fbAuthResponse.observe(
            viewLifecycleOwner,
            Observer {

                /**
                 * FB Channel UI
                 * */
                if (it != null) {
                    it.data.streamingAccounts?.let { it1 ->
                        sharedViewModel.processStreamingAccounts(
                            it1
                        )
                    }
                    onMeDataUpdated(view)
                } else {
                    sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                }
                mBinding.loadingView.visibility = View.GONE

            })

        sharedViewModel.twitchAuthResponse.observe(viewLifecycleOwner, Observer {
            /**
             * Twitch Channel UI
             * */

            if (it != null) {
                it.data.streamingAccounts?.let { it1 -> sharedViewModel.processStreamingAccounts(it1) }
            } else {
                sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.TWITCH)
            }
            mBinding.loadingView.visibility = View.GONE
        })




        sharedViewModel.meDataResponse.observe(
            viewLifecycleOwner,
            Observer {
                if (it != null) {
                    onMeDataUpdated(view)
                }

            })

        sharedViewModel.earningResponse.observe(viewLifecycleOwner, Observer {
            val view_kyc_payments = mBinding.root.findViewById<View>(R.id.view_kyc_payments)
            if (it is Success<EarningsResponse>) {
                view_kyc_payments.visibility = View.VISIBLE
                val paymentChargeText = StreamerRemoteConfig.getString(KEY_PAYMENT_CHARGE_TEXT)
                val paymentChargeTV =
                    view_kyc_payments.findViewById<TextView>(R.id.payment_charge_tv)
                paymentChargeTV.text = paymentChargeText

                val earningTextView = view_kyc_payments.findViewById<TextView>(R.id.earning_amount)
                val paidEventPriceTv =
                    view_kyc_payments.findViewById<TextView>(R.id.paid_event_price_tv)
                val donationPriceTv =
                    view_kyc_payments.findViewById<TextView>(R.id.donation_price_tv)

                val values = it.data.data.total.total.toString().split(".")
                val earningText = values[0]
                earningTextView.text = earningText

                if (values.size == 2) {
                    val decimalTextView =
                        view_kyc_payments.findViewById<TextView>(R.id.earning_amount_decimal)
                    decimalTextView.text = ".".plus(values[1])
                    decimalTextView.visibility = View.VISIBLE
                }

                val width = earningTextView.paint.measureText(earningText)
                val height = earningTextView.lineHeight.toFloat()
                earningTextView.paint.shader = LinearGradient(
                    0f, 0f, width, height,
                    intArrayOf(
                        ContextCompat.getColor(requireContext(), R.color.gradient_start_yellow),
                        ContextCompat.getColor(requireContext(), R.color.gradient_end_blue)
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                view_kyc_payments.findViewById<TextView>(R.id.settlement_amount).text =
                    it.data.data.settled.total.toString()
                view_kyc_payments.findViewById<View>(R.id.launch_kyc_details).setOnClickListener {
                    launchKYCDetails()
                }

                view_kyc_payments.findViewById<ConstraintLayout>(R.id.view_breakup)
                    .setOnClickListener {
                        toggelEarningsBreakupView()
                    }

//                val paidEventPriceValue = it.data.data.total.roomEntry.toString().split(".")
                val paidEventEarningText = it.data.data.total.roomEntry.toString()
                paidEventPriceTv.text = paidEventEarningText


//                val donationEventPriceValue = it.data.data.total.donation.toString().split(".")
                val donationEventEarningText = it.data.data.total.donation.toString()
                donationPriceTv.text = donationEventEarningText

            } else {
                mBinding.root.findViewById<View>(R.id.no_payments_view).visibility = View.VISIBLE
            }
        })

        profileViewModel.logoutResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<ResponseBody> -> {
                    mBinding.loadingView.visibility = View.GONE
                    // clear everything from prefs except. IS_FIRST_TIME_USER
                    Prefs.clear()
                    gg.turnip.auth.util.Prefs.clear()
                    Prefs.putBoolean(Constants.NEW_FEATURE_NUMBER, false)
                    // sharedViewModel.clearSelectedStreamAccount()
                    sharedViewModel.clearStreamerDatabase()
                    sharedViewModel.clearStreamingAccounts()
                    sharedViewModel.fbAuthResponse.postValue(null)
                    sharedViewModel.googleAuthResponse.postValue(null)
                    App.getAPI(AppApi::class.java)?.onUserLogoutSuccess(requireActivity())
//                    findNavController().popBackStack()
                }
                is Loading -> {
                    mBinding.loadingView.visibility = View.VISIBLE
                }
                is Failed -> {
                    deleteAccountConfirmationBottomSheet?.dismiss()
                    mBinding.loadingView.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Something went wrong, please try again",
                        Toast.LENGTH_LONG
                    ).show()
                }

                else -> {}
            }
        })

    }


    private fun toggelEarningsBreakupView() {
        val breakupContainerView = mBinding.root.findViewById<View>(R.id.view_breakup_container)
        if (breakupContainerView.isVisible) {
            breakupContainerView.visibility = View.GONE
        } else {
            breakupContainerView.visibility = View.VISIBLE
        }
    }

    private fun onMeDataUpdated(
        view: View
    ) {
        configureYTLayout(requireActivity(), view)
        configureFBLayout(requireActivity(), view)
        configureTwitchLayout(requireActivity(), view)
        showLogoutButton()
        showLoggedInView()
        updateKYCView()
        mBinding.root.findViewById<TurnipWrapContentViewPager>(R.id.profile_tab_switcher).adapter?.notifyDataSetChanged()
    }


    override fun onResume() {
        super.onResume()
        showLoggedInView()
        App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
    }

    override fun onDestroy() {
        super.onDestroy()
        UserStateManager.removeAppStateListener(appEventListener)

    }


    private fun configureYTLayout(activity: FragmentActivity, view: View) {
        view.findViewById<View>(R.id.yt).apply {
            Glide.with(view.context).load(R.drawable.ic_youtube).centerCrop()
                .into(findViewById<ImageView>(R.id.ivStreamingPlatform))
            findViewById<TextView>(R.id.tvStreamingPlatform).text =
                view.context.resources.getString(R.string.youtube)
            sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.YOUTUBE)
                .apply {

                    findViewById<RecyclerView>(R.id.recyclerViewForChannels).visibility =
                        View.GONE
                    findViewById<TextView>(R.id.tvEmptyState).visibility = View.VISIBLE
                    findViewById<AppCompatButton>(R.id.btnAddAccount).text =
                        "Add Account"
                    findViewById<View>(R.id.viewSeparator).visibility = View.VISIBLE
                    if (AuthUtils.isUserTokenPresent()) {
                        this?.let {
                            findViewById<RecyclerView>(R.id.recyclerViewForChannels).visibility =
                                View.VISIBLE
                            findViewById<TextView>(R.id.tvEmptyState).visibility = View.GONE
                            findViewById<AppCompatButton>(R.id.btnAddAccount).text =
                                "Add Another Account"
                            findViewById<View>(R.id.viewSeparator).visibility = View.GONE

                            setYTChannelsList(
                                activity,
                                view,
                                it
                            )
                        }
                    }
                }
        }

        view.findViewById<AppCompatButton>(R.id.btnAddAccount).setOnClickListener {
            loginWithYoutube()
        }
    }

    private fun configureTwitchLayout(activity: FragmentActivity, view: View) {
        mBinding.root.findViewById<View>(R.id.twitch).apply {
            Glide.with(view.context).load(R.drawable.ic_twitch).centerCrop()
                .into(findViewById<ImageView>(R.id.ivStreamingPlatform))
            findViewById<TextView>(R.id.tvStreamingPlatform).text =
                view.context.resources.getString(R.string.twitch)
            sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.TWITCH)
                .apply {

                    findViewById<RecyclerView>(R.id.recyclerViewForChannels).visibility =
                        View.GONE
                    findViewById<TextView>(R.id.tvEmptyState).visibility = View.VISIBLE
                    findViewById<AppCompatButton>(R.id.btnAddAccount).text =
                        "Add Account"
                    findViewById<View>(R.id.viewSeparator).visibility = View.VISIBLE
                    if (AuthUtils.isUserTokenPresent()) {
                        this?.let {
                            findViewById<RecyclerView>(R.id.recyclerViewForChannels).visibility =
                                View.VISIBLE
                            findViewById<TextView>(R.id.tvEmptyState).visibility = View.GONE
                            findViewById<AppCompatButton>(R.id.btnAddAccount).text =
                                "Add Another Account"
                            findViewById<View>(R.id.viewSeparator).visibility = View.GONE
                            setTwitchChannelsList(
                                activity,
                                view,
                                it
                            )
                        }
                    }
                }
        }

        view.findViewById<AppCompatButton>(R.id.btnAddAccount).setOnClickListener {
            loginWithTwitch()
        }
    }

    private fun configureFBLayout(activity: FragmentActivity, view: View) {

        view.findViewById<View>(R.id.fb).apply {

            Glide.with(view.context).load(R.drawable.ic_fb).circleCrop()
                .into(findViewById<ImageView>(R.id.ivStreamingPlatform))

            findViewById<TextView>(R.id.tvStreamingPlatform).text =
                view.context.resources.getString(R.string.facebook)
            sharedViewModel.getAccountsForPlatform(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
                .apply {
                    findViewById<RecyclerView>(R.id.recyclerViewForChannels).visibility =
                        View.GONE
                    findViewById<TextView>(R.id.tvEmptyState).visibility = View.VISIBLE
                    findViewById<AppCompatButton>(R.id.btnAddAccount).text =
                        "Add Account"
                    findViewById<View>(R.id.viewSeparator).visibility = View.VISIBLE
                    if (AuthUtils.isUserTokenPresent()) {
                        this?.let {
                            findViewById<RecyclerView>(R.id.recyclerViewForChannels).visibility =
                                View.VISIBLE
                            findViewById<TextView>(R.id.tvEmptyState).visibility = View.GONE
                            findViewById<AppCompatButton>(R.id.btnAddAccount).text =
                                "Add Another Account"
                            findViewById<View>(R.id.viewSeparator).visibility = View.GONE
                            setFBChannelsList(
                                activity,
                                view,
                                it
                            )
                        }
                    }
                }

        }

        view.findViewById<AppCompatButton>(R.id.btnAddAccount).setOnClickListener {

            loginWithFacebook()
        }
    }


    private fun setYTChannelsList(
        activity: FragmentActivity,
        view: View,
        list: List<StreamingAccount>
    ) {
        val ytChannelList = view.findViewById<RecyclerView>(R.id.recyclerViewForChannels)
        ytChannelList!!.layoutManager = LinearLayoutManager(
            requireContext()
        )
        ytChannelList.itemAnimator = null
        val ytChannelAdapter = ChannelAdapter(view.context, list) {
            it.title?.let { it1 ->
                StreamRemoveChannelBottomsheet.newInstance(
                    it._id, it1
                ).run {
                    show(activity.supportFragmentManager, tag)
                }
            }
        }
        ytChannelList.adapter = ytChannelAdapter

    }

    private fun setFBChannelsList(
        activity: FragmentActivity,
        view: View,
        list: List<StreamingAccount>
    ) {
        val fbChannelList = view.findViewById<RecyclerView>(R.id.recyclerViewForChannels)
        fbChannelList!!.layoutManager = LinearLayoutManager(
            requireContext()
        )
        fbChannelList.itemAnimator = null
        val ytChannelAdapter = ChannelAdapter(view.context, list) {
            it.title?.let { it1 ->
                StreamRemoveChannelBottomsheet.newInstance(
                    it._id, it1
                ).run {
                    show(activity.supportFragmentManager, tag)
                }
            }
            //    sharedViewModel.removeStreamingAccount(it,requireActivity())
        }
        fbChannelList.adapter = ytChannelAdapter
    }

    private fun setTwitchChannelsList(
        activity: FragmentActivity,
        view: View,
        list: List<StreamingAccount>
    ) {
        val twitchChannelList = view.findViewById<RecyclerView>(R.id.recyclerViewForChannels)
        twitchChannelList!!.layoutManager = LinearLayoutManager(
            requireContext()
        )
        twitchChannelList.itemAnimator = null
        val twitchChannelAdapter = ChannelAdapter(view.context, list) {
            it.title?.let { it1 ->
                StreamRemoveChannelBottomsheet.newInstance(
                    it._id, it1
                ).run {
                    show(activity.supportFragmentManager, tag)
                }
            }
        }
        twitchChannelList.adapter = twitchChannelAdapter
    }

    private fun loginWithYoutube() {
        AnalyticsApiImpl.track(
            requireContext(), Constants.TRACK_CLICK_ADD_ACCOUNT,
            Property(Constants.PROP_PLATFORM, "youtube")
        )
        val youtubeBrandSignInHelper = YoutubeBrandSignInHelper.instance
        youtubeBrandSignInHelper.initialize(
            requireParentFragment().requireParentFragment(),
            Constants.YT_LOGIN_API
        )
    }

    private fun loginWithTwitch() {
        AnalyticsApiImpl.track(
            requireContext(), Constants.TRACK_CLICK_ADD_ACCOUNT,
            Property(Constants.PROP_PLATFORM, "twitch")
        )
        val twitchBrandSignInHelper = TwitchBrandSignInHelper.instance
        twitchBrandSignInHelper.initialize(
            requireParentFragment().requireParentFragment(),
            Constants.TWITCH_LOGIN_API
        )
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        fbConnectHelper.onActivityResult(requestCode, resultCode, data)
    }

    private fun loginWithFacebook() {
        AnalyticsApiImpl.track(
            requireContext(), Constants.TRACK_CLICK_ADD_ACCOUNT,
            Property(Constants.PROP_PLATFORM, "facebook")
        )
//        fbConnectHelper = FbConnectHelper(this, this)
        fbConnectHelper.connect(true)
    }


    override fun OnFbSuccess(graphResponse: GraphResponse?, token: AccessToken) {
        token.token.run {
            mBinding.loadingView.visibility = View.VISIBLE
            sharedViewModel.facebookAuth(StreamerFBAuthParam(this), requireActivity())
            sharedViewModel.fbAuthToken.postValue(this)
            sharedViewModel.selectedStreamingPlatform.add(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
            fbConnectHelper.logout()
        }
    }

    override fun OnFbError(errorMessage: String?) {
        Config.showErrorBottomSheet(
            ErrorParam("Facebook Error", errorMessage.toString(), "OK", null),
            requireActivity()
        )
        sharedViewModel.isFbSelected.postValue(false)
        // sharedViewModel.selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.FACEBOOK)
    }

    override fun onClick(v: View?) {
        when (v!!.id) {
            R.id.btnLogout -> {
                AnalyticsApiImpl.track(requireContext(), Constants.LOGOUT)
                AnalyticsApiImpl.reset(requireContext())
                profileViewModel.logoutUser()

            }

            R.id.tvWriteToUs -> Config.sendEmail(
                requireActivity(),
                EmailParam(Constants.TURNIP_CONTACT_EMAIL, "Write to Us", "")
            )

            R.id.tvFeedback -> Config.sendEmail(
                requireActivity(),
                EmailParam(Constants.TURNIP_CONTACT_EMAIL, "FeedBack", "")
            )

            R.id.tvTermsConditions -> Config.openChromeCustomTab(
                requireActivity(),
                Uri.parse(Constants.TURNIP_TERMS_AND_CONDITIONS_URL)
            )

            R.id.tvPrivacy -> Config.openChromeCustomTab(
                requireActivity(),
                Uri.parse(Constants.TURNIP_PRIVACY_URL)
            )

            R.id.tvFAQ -> findNavController().navigate(R.id.action_ProfileFragment_to_FAQFragment)

            R.id.tvConnectToDiscord -> Config.openLink(requireActivity(), Constants.Links.DISCORD)

            R.id.ivBack -> findNavController().popBackStack()

            R.id.tvEditName -> findNavController().navigate(R.id.editProfileFragment)

            R.id.tvSignupButton -> initiateLogin(false)

            R.id.tvDeleteAccount -> {
                requireActivity().supportFragmentManager.let {
                    deleteAccountConfirmationBottomSheet =
                        DeleteAccountConfirmationBottomSheet.newInstance(
                            onDeleteProfileClickListener,
                            onCancelProfileDeleteClickListener
                        )
                    deleteAccountConfirmationBottomSheet?.show(it, tag)
                }
            }
        }
    }

    private val onDeleteProfileClickListener = OnClickListener {
        val profileId = AuthPrefsUtil.getPrimaryClubId()
        profileViewModel.deleteUserProfile(profileId)
    }

    private val onCancelProfileDeleteClickListener = OnClickListener {
        // do nothing as of now.
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        val loginDialog = SignInDialogFragment.newInstance(isLoggingIn)
        loginDialog.show(childFragmentManager, "login_fragment")
    }


    private fun isStreamModule() =
        requireParentFragment().requireParentFragment() is StreamerNavHostFragment

    private fun showLogoutButton() {
        mBinding.btnLogout.visibility = if (AuthUtils.isUserTokenPresent()) View.VISIBLE else View.GONE
    }

    val appEventListener = object : AppEventListener {
        override fun onLoginStateChanged() {
            if (AuthUtils.isUserTokenPresent()) {
                sharedViewModel.meData(AuthUtils.getAccessToken())
            }
        }

    }

}