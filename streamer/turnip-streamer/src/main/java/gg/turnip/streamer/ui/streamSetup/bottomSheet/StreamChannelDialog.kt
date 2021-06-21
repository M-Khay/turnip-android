package gg.turnip.streamer.ui.streamSetup.bottomSheet

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamingAccount
import gg.turnip.streamer.utils.Constants
import kotlinx.android.synthetic.main.bottomsheet_stream_channels.*

class StreamChannelDialog : BottomSheetDialogFragment() {

    interface StreamChannelViewModelContract {
        fun getAccountsForPlatform(platform: StreamerSharedViewModel.StreamingPlatform?): List<StreamingAccount>?
        fun setSelectedAccount(
            platform: StreamerSharedViewModel.StreamingPlatform,
            streamingAccount: StreamingAccount?
        )
    }

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private val platform: StreamerSharedViewModel.StreamingPlatform?
        get() = arguments?.getString(PLATFORM)?.let {
            when (it) {
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE.name -> StreamerSharedViewModel.StreamingPlatform.YOUTUBE
                StreamerSharedViewModel.StreamingPlatform.FACEBOOK.name -> StreamerSharedViewModel.StreamingPlatform.FACEBOOK
                StreamerSharedViewModel.StreamingPlatform.TWITCH.name -> StreamerSharedViewModel.StreamingPlatform.TWITCH
                StreamerSharedViewModel.StreamingPlatform.CUSTOM.name -> StreamerSharedViewModel.StreamingPlatform.CUSTOM
                else -> StreamerSharedViewModel.StreamingPlatform.DEFAULT
            }
        }
    private val streamingAccountList: List<StreamingAccount>?
        get() = platform?.let { sharedViewModel.getAccountsForPlatform(it) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_stream_channels, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setUpViewForPlatform()
        showChannels()

        btnAddAccount.setOnClickListener {
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_ADD_ACCOUNT,
                Property(Constants.PROP_PLATFORM, platform!!.name)
            )

            when (platform) {
                StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> {
                    sharedViewModel.loginWithYt.postValue(true)
                }

                StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> {
                    sharedViewModel.loginWithFB.postValue(true)
                }
                StreamerSharedViewModel.StreamingPlatform.TWITCH -> {
                    sharedViewModel.loginWithTwitch.postValue(true)
                }

            }
            dismiss()
        }
    }

    private fun setUpViewForPlatform() {
        when (platform) {
            StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> {
                channelTitle.text = resources.getString(R.string.stream_channel_title_youtube)
                channelInfo.text = resources.getString(R.string.stream_channel_info_youtube)
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.OPEN_YOUTUBE_BOTTOMSHEET
                )
            }

            StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> {
                channelTitle.text = resources.getString(R.string.stream_channel_title_facebook)
                channelInfo.text = resources.getString(R.string.stream_channel_info_facebook)
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.OPEN_FACEBOOK_BOTTOMSHEET
                )
            }
            StreamerSharedViewModel.StreamingPlatform.TWITCH -> {
                channelTitle.text = resources.getString(R.string.stream_channel_title_twitch)
                channelInfo.text = resources.getString(R.string.stream_channel_info_twitch)
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.OPEN_TWITCH_BOTTOMSHEET
                )
            }
        }
    }

    private fun showChannels() {
        var selectedChannel = platform?.let { sharedViewModel.getSelectedChannel(it)?._id }
        if (selectedChannel == null) {
            selectedChannel = streamingAccountList?.get(0)?.title
        }
        if (channelsList.adapter == null) {
            this.channelsList.layoutManager = LinearLayoutManager(
                requireContext()
            )
            if (!selectedChannel.isNullOrEmpty()) {
                channelsList.visibility = View.VISIBLE
                emptyChannel.visibility = View.GONE

                channelsList.itemAnimator = null
                channelsList.adapter =
                    selectedChannel?.let {
                        StreamChannelAdapter(
                            streamingAccountList ?: listOf<StreamingAccount>(),
                            requireContext(),
                            it
                        ) { streamingAccount ->

                            AnalyticsApiImpl.track(
                                requireContext(),
                                when (platform) {
                                    StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> Constants.SELECT_FACEBOOK_ACCOUNT
                                    StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> Constants.SELECT_YOUTUBE_ACCOUNT
                                    StreamerSharedViewModel.StreamingPlatform.TWITCH -> Constants.SELECT_TWITCH_ACCOUNT
                                    else -> "--"
                                }
                                ,
                                mutableListOf(
                                    Property(Constants.ID, streamingAccount._id),
                                    Property(Constants.PROP_PLATFORM, streamingAccount.platform?:""),
                                    Property(Constants.NAME, streamingAccount.title?:""),
                                    Property(Constants.TYPE, streamingAccount.type?:"")
                                )
                            )
                            platform?.let { sharedViewModel.setSelectedAccount(it, streamingAccount) }
                            dismiss()
                        }
                    }
                channelsList.isNestedScrollingEnabled = true
            } else {
                channelsList.visibility = View.GONE
                emptyChannel.visibility = View.VISIBLE
            }
        }

    }

    companion object {
        private const val PLATFORM = "platform"

        fun newInstance(platform: StreamerSharedViewModel.StreamingPlatform): StreamChannelDialog =
            StreamChannelDialog().apply {
                arguments = Bundle().apply {
                    putString(PLATFORM, platform.name)
                }
            }
    }

    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        var selectedChannel = sharedViewModel.getSelectedChannel(platform!!)
        if (selectedChannel == null) {
            selectedChannel = streamingAccountList?.get(0)!!
        }
        platform?.let {
            sharedViewModel.setSelectedAccount(
                it,
                selectedChannel
            )
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        when (platform) {
            StreamerSharedViewModel.StreamingPlatform.YOUTUBE -> {
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.CLOSE_YOUTUBE_BOTTOMSHEET
                )
            }

            StreamerSharedViewModel.StreamingPlatform.FACEBOOK -> {
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.CLOSE_FACEBOOK_BOTTOMSHEET
                )
            }
        }


    }
}