package gg.turnip.streamer

import android.app.Application
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import fr.bmartel.speedtest.SpeedTestReport
import fr.bmartel.speedtest.SpeedTestSocket
import fr.bmartel.speedtest.inter.ISpeedTestListener
import fr.bmartel.speedtest.model.SpeedTestError
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.analytics.Trait
import gg.turnip.auth.util.AuthUtils
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.data.CustomRTMP
import gg.turnip.streamer.db.StreamerDatabaseClient
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.infobar.InfoBarModel
import gg.turnip.streamer.network.data.*
import gg.turnip.streamer.network.data.kyc.EarningsResponse
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.stream.StreamHomeResponse
import gg.turnip.streamer.network.enitity.UserInfo
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.ui.streamEnd.StreamStatResponse
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamChannelDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.selectLanguage.StreamSelectLanguageDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay.StreamDelayBottomSheet
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamDelay.StreamDelayModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.streamQuality.StreamQualityModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.*
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerFBAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerGoogleAuthParam
import gg.turnip.streamer.ui.streamSetup.gameStreamDescription.StreamerTwitchAuthParam
import gg.turnip.streamer.utils.*
import gg.turnip.streamer.utils.Config
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import kotlin.coroutines.CoroutineContext

class StreamerSharedViewModel(private val context: Application) : AndroidViewModel(context),
    StreamChannelDialog.StreamChannelViewModelContract,
    StreamQualityDialog.StreamQualityViewModelContract,
    StreamSelectLanguageDialog.StreamSelectLanguageContract,
    StreamDelayBottomSheet.StreamDelayViewModelContract {

    private val TAG = StreamerSharedViewModel::class.java.simpleName

    //TODO: remove it, this is only for testing
    private val rtmpUrlList = arrayListOf<String>(
        "rtmp://52.38.143.196:1935/turnip_medialive/primary",
        "rtmp://13.233.238.200/live/ydtest",
        "rtmp://3.6.223.76:1935/live/ydtest",
        "rtmp://3.7.63.83:1935/live/ydtest"
    )

    enum class StreamingPlatform {
        DEFAULT,
        YOUTUBE,
        FACEBOOK,
        TWITCH,
        CUSTOM
    }

    private val parentJob = SupervisorJob()
    private val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)
    private val repository = ApiClient(context)
    private var streamId: String? = null

    var streamKey: String? = null
        private set
    var channelId: String? = null
    val selectedStreamingPlatform = mutableListOf<StreamingPlatform>()
    var streamTitle: String? = null
    var isStreamPrivate: Boolean = false
    var streamDescription: String? = null
    var infoBarId: String? = null
    var socialInfo: SocialInfo? = null
    var infoBarSet: Boolean = false
    var thumbnailUrl: String? = null
    var thumbnailSet: Boolean = false
    var overlayUploadUrl : String? = null

    var landScapeMode : Boolean = true
    var isWatchPartyEnabled: Boolean = false


    // var gamePackageName = MutableLiveData<String>()
    var selectedGamePackageName = MutableLiveData<String>()
    var dataIntentForStreamingScreenCapture = Intent()
    var selectedGameFromMoreGames = MutableLiveData<Games>()
    var featuredGames = ArrayList<Games>()
    var moreGames = ArrayList<Games>()
    var googleAuthResponse = MutableLiveData<StreamMeDataResponse?>()
    var twitchAuthResponse = MutableLiveData<StreamMeDataResponse?>()
    var fbAuthResponse = MutableLiveData<StreamMeDataResponse?>()
    var meDataSaved = MutableLiveData<Boolean?>()

    //medata
    var meDataResponse = MutableLiveData<StreamMeDataResponse>()
    var stopStreamService = MutableLiveData<Boolean>()
    val infobarModel = InfoBarModel(repository, context)

    val selectedImageURI: LiveData<Uri>
        get() = _selectedImageURI
    val _selectedImageURI = MutableLiveData<Uri>()

    var earningResponse = MutableLiveData<StatefulResult<EarningsResponse>>()

    fun setMoreGamesIntersectionWithInstalledApps() {
        moreGames.clear()
        for (installedApp in InstalledAppInfo.getInstalledGames(context)) {
            moreGames.add(
                0,
                Games(
                    0,
                    installedApp.name,
                    null,
                    null,
                    installedApp.packageName,
                    null,
                    installedApp.icon
                )
            )
        }
        moreGamesList()

    }

    fun allInstalledApps(): ArrayList<Games> {
        val apps = ArrayList<Games>()
        for (installedApp in InstalledAppInfo.getAllInstalledApps(context)) {
            apps.add(
                Games(
                    0,
                    installedApp.name,
                    null,
                    null,
                    installedApp.packageName,
                    null,
                    installedApp.icon
                )
            )
        }
        return apps
    }

    private fun moreGamesList() {
        if (featuredGames.isNotEmpty())
            for (game in featuredGames) {
                val itr: MutableIterator<Games> = moreGames.iterator()
                while (itr.hasNext()) {
                    val x = itr.next()
                    if (x.packageName == game.packageName) itr.remove()
                }
                continue
            }


        val games = featuredGames.slice(6 until featuredGames.size)
        if (games.isNotEmpty()) // as some game may be already present in the featured games
            moreGames.addAll(games)
    }

    //Speed recommendation https://support.google.com/youtube/answer/2853702?hl=en
    // private

    val streamQualityList = mutableListOf<StreamQualityModel>().apply {
        add(StreamQualityModel("240p", "Needs 500 Kbps", false, false, false, 240, 500))
        add(StreamQualityModel("360p", "Needs 700 Kbps", false, false, false, 360, 700))
        add(StreamQualityModel("480p", "Needs 1.5 Mbps", false, false, false, 480, 1526))
        add(StreamQualityModel("720p", "Needs 3 Mbps", false, false, false, 720, 3072))
        add(StreamQualityModel("1080p", "Needs 4 Mbps", false, false, false, 1080, 4096))
    }

    val streamDelayList = listOf<StreamDelayModel>(
        StreamDelayModel(
            context.getString(R.string.stream_delay_none_title),
            context.getString(R.string.stream_delay_none_sub_title),
            R.drawable.ic_message,
            0
        ),
        StreamDelayModel(
            context.getString(R.string.stream_delay_30_sec_title),
            context.getString(R.string.stream_delay_30_sec_sub_title),
            R.drawable.ic_dice,
            45
        ),
        StreamDelayModel(
            context.getString(R.string.stream_delay_60_sec_title),
            context.getString(R.string.stream_delay_60_sec_sub_title),
            R.drawable.ic_eyes,
            75
        ),
        StreamDelayModel(
            context.getString(R.string.stream_delay_90_sec_title),
            context.getString(R.string.stream_delay_90_sec_sub_title),
            R.drawable.ic_cup,
            105
        )
    )
    val streamingAccounts = mutableMapOf<StreamingPlatform, List<StreamingAccount>>()
    private val selectedStreamingAccount = mutableMapOf<StreamingPlatform, StreamingAccount>()

    fun clearSelectedStreamAccount() {
        selectedStreamingAccount.clear()
    }

    val accountSelected: LiveData<StreamingPlatform>
        get() = _accountSelected
    private val _accountSelected = MutableLiveData<StreamingPlatform>()

    val permissionRequested = mutableListOf<String>()

    private val _permissionGranted = MutableLiveData<Boolean>()
    var _permissionAlreadyGranted: Boolean = false
    val permissionGranted: LiveData<Boolean>
        get() = _permissionGranted


    //Auth token of Google and FB
    var isFbSelected = MutableLiveData<Boolean>()
    var istwitchSelected = MutableLiveData<Boolean>()
    var isYtSelected = MutableLiveData<Boolean>()
    var isCustomRtmpSelected = MutableLiveData<Boolean>(false)
    var isChromeCustomTabClosed = MutableLiveData<Pair<StreamingPlatform, Boolean>>()


    var screenCaptureData: Pair<Int, Intent>? = null

    var selectedLanguage = MutableLiveData<Languages>()
    var selectedStreamQuality = MutableLiveData<StreamQualityModel>()
    var selectedStreamDelay = MutableLiveData<StreamDelayModel>()
    private val _isStreaming = MutableLiveData<Boolean>()

    val showLoader: LiveData<Boolean>
        get() = _showLoader
    private val _showLoader = MutableLiveData<Boolean>()

    val overlayUploadLoader: LiveData<Boolean>
        get() = _overlayUploadLoader
    private val _overlayUploadLoader = MutableLiveData<Boolean>()

    val overlayPermissionGranted: LiveData<Boolean>
        get() = _overlayPermissionGranted
    private val _overlayPermissionGranted = MutableLiveData<Boolean>()

    var rtmpUrl: String? = null
    var streamCamera: Boolean? = null
    var streamAudio: Boolean? = null
    var streamOverlay: Boolean = false
    var clientStream: Boolean = false


    var googleAuthToken = MutableLiveData<String>()
    var twitchAuthToken = MutableLiveData<String>()
    var fbAuthToken = MutableLiveData<String>()
    var uploadSpeedInKbps: Int? = null
    private val speedTestSocket = SpeedTestSocket().apply {
        addSpeedTestListener(object : ISpeedTestListener {
            override fun onCompletion(report: SpeedTestReport?) {
                uploadSpeedInKbps = report?.let { it.transferRateBit.toInt() / 1024 }
                Log.d("Internet_upload_speed", uploadSpeedInKbps.toString())
            }

            override fun onProgress(percent: Float, report: SpeedTestReport?) {
            }

            override fun onError(speedTestError: SpeedTestError?, errorMessage: String?) {
            }
        })
    }

    fun speedCheck() {
        scope.launch(Dispatchers.IO) {
            speedTestNetwork()
        }
    }

    private fun speedTestNetwork() {
        speedTestSocket.startUpload("http://ipv4.ikoula.testdebit.info/", 1000000)
    }

    private fun getPlatform(platform: String): StreamingPlatform = when (platform) {
        "youtube" -> StreamingPlatform.YOUTUBE
        "facebook" -> StreamingPlatform.FACEBOOK
        "twitch" -> StreamingPlatform.TWITCH
        "custom" -> StreamingPlatform.CUSTOM
        else -> StreamingPlatform.DEFAULT
    }

    fun overlayPermission(granted: Boolean) {
        _overlayPermissionGranted.value = granted
    }

    fun isStreaming(state: Boolean) {
        _isStreaming.value = state
    }

    fun checkIsStreaming(): Boolean = _isStreaming.value ?: false

    fun fetchStreamDetails(activity: FragmentActivity) {
        fetchRtmpUrl(activity)
    }

    fun startStream() {
        liveStream()
    }

    private fun isSavedOverlayGif() : Boolean = infobarModel.isCustomOverlay && Prefs.getBoolean(Constants.IS_CUSTOM_BANNER_URI_GIF,false)

    //heck till we re-write it
    private fun getCustomOverlayUrl() =
        overlayUploadUrl?.split("?")?.get(0) ?:
        if (isSavedOverlayGif()) addGifExtension(infobarModel.overlayUrl?.split("?")?.get(0)) else
            infobarModel.overlayUrl?.split("?")?.get(0)

    private fun addGifExtension(url : String?) : String {
        return when {
            url.isNullOrEmpty() -> {
                ""
            }
            url.contains("gif") -> {
                "$url"
            }
            else -> {
                "$url.gif"
            }
        }
    }

    var streamDescParam = MutableLiveData<StreamDescParam>()
    var selectedGame = MutableLiveData<Games>()
    var sharedGames = MutableLiveData<ArrayList<Games>>()

    private fun fetchRtmpUrl(activity: FragmentActivity) {

        fun getStreamTargets(): List<String> = selectedStreamingPlatform.flatMap {
            listOf(
                selectedStreamingAccount[it]?._id ?: ""
            )
        }.filter { it.isNotEmpty() }


        fun preparePayload(): CreateStreamRequest {
            val streamQuality = context.resources.displayMetrics.run {
                Resolution.streamResolution(
                    this.widthPixels,
                    this.heightPixels,
                    getQuality()?.quality
                )
            }
            val versionDetails = Config.getVersionAndBuildNumber(context)
            return CreateStreamRequest(
                CreateStreamRequestData(
                    streamTitle ?: "Default Title",
                    streamDescription ?: "Default description",
                    getStreamTargets(),
                    Video(
                        "H264",
                        streamQuality.screenWidth,
                        streamQuality.screenHeight,
                        30,
                        Resolution.gtBitrate(streamQuality.screenHeight, 30),
                        "16:9",
                        2
                    ),
                    Audio("AAC", 2, 44100, 64 * 1024),
                    if (isStreamPrivate) "private" else "public",
                    listOf<Widget>(),
                    Device(
                        Settings.Secure.getString(
                            context.applicationContext.contentResolver,
                            Settings.Secure.ANDROID_ID
                        ),
                        Build.MANUFACTURER,
                        Build.MODEL,
                        Build.PRODUCT,
                        "Android"
                    ),
                    Os(
                        "Android",
                        Build.VERSION.RELEASE
                    ),
                    Screen(
                        (Resources.getSystem().displayMetrics.density * 160f).toDouble(),
                        Resources.getSystem().displayMetrics.heightPixels,
                        Resources.getSystem().displayMetrics.widthPixels
                    ),
                    App(
                        versionDetails.second,
                        "Turnip",
                        context.packageName,
                        versionDetails.first
                    ),
                    selectedGame.value?.title ?: "",
                    InfoBar(infoBarId, socialInfo?.apply {
                        SocialInfo(
                            paytm?.takeIf { it.isNotEmpty() },
                            upiHandle?.takeIf { it.isNotEmpty() },
                            twitterHandle?.takeIf { it.isNotEmpty() },
                            facebookHandle?.takeIf { it.isNotEmpty() },
                            instagramHandle?.takeIf { it.isNotEmpty() }
                        )
                    }
                    ),
                    if (infoBarSet) getCustomOverlayUrl() else "",
                    if (thumbnailSet) thumbnailUrl?.split("?")?.get(0) else null,
                    selectedStreamDelay.value?.delayValueInSec ?: 0,
                    infobarModel.isCustomOverlay,
                    if (landScapeMode)  "landscape" else "portrait",
                    watchParty = isWatchPartyEnabled
                )
            )
        }

        scope.launch(ApiConstant.context) {
            try {
                Log.e(TAG, "Create Stream Api Called")
                AnalyticsApiImpl.track(
                    context,
                    "Create Stream Api Called",
                    Property(Constants.STREAM_PREVIEW, preparePayload().toString())
                )
                _showLoader.postValue(true)

                val data =
                    ResponseHandler(repository.createStream(preparePayload())).handleResponse(
                        activity
                    )
                if (data != null) {
                    rtmpUrl = data.data.rtmp.url
                    streamKey = data.data.rtmp.streamkey
                    streamId = data.data._id
                    channelId = data.data.channelId
                    streamOverlay = (data.data.clientOverlay ?: false)
                    clientStream = data.data.clientStream ?: false
                    _showLoader.postValue(false)
                    joinRoomChannel(data.data.watchPartyRoomId)
                } else {
                    rtmpUrl = null
                    streamId = null
                    channelId = null
                    _showLoader.postValue(false)
                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/streams")

            }
        }
    }

    private fun joinRoomChannel(watchPartyRoomId: String?) {
        if (isWatchPartyEnabled && watchPartyRoomId != null) {
            context.baseContext.startService(getIntent(watchPartyRoomId))
        }
    }

    private fun getIntent(watchPartyRoomId: String): Intent {
        val channelData = Bundle()
        channelData.putString("ROOM_ID",watchPartyRoomId)
        return Intent(
            context.applicationContext,
            Class.forName("com.rooms.service.RoomService")
        ).apply {
            action = "JOIN_ROOM_FOR_ID"
        }.putExtras(channelData)
    }

    private fun liveStream() {
        scope.launch(ApiConstant.context) {
            try {
                streamId?.let {
                    val data = ResponseHandler(repository.liveStream(it)).handleResponse(context)
                    //TODO: for testing, remove later
                    if (true || data != null) {

                    } else {
                        //API failed
                    }
                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/streams/{streamId}/live")

            }
        }
    }

    fun allPermissionsGranted(granted: Boolean) {
        _permissionGranted.value = granted
        _permissionAlreadyGranted = true

    }

    fun getStreamId() = streamId

    fun meData(accessToken: String) {

        accessToken.takeIf { it.isNotEmpty() }?.apply { getMeData(this) }
    }

    fun processStreamingAccounts(streamingAccounts: List<StreamingAccount>) {
        val platformsWithScope = mutableListOf<StreamingAccount>()
        streamingAccounts.forEach { account ->
            if (account.platform != StreamingPlatform.YOUTUBE.name || account.scope.isNullOrEmpty() || account.scope.contains("https://www.googleapis.com/auth/youtube.readonly").not()) {
                platformsWithScope.add(account)
            }
        }
        this.streamingAccounts.clear()
        val map = platformsWithScope.groupBy { it.platform }
        map.keys.forEach {
            it?.let { this.streamingAccounts[getPlatform(it)] = map[it] as List<StreamingAccount> }
        }
    }

    override fun getAccountsForPlatform(platform: StreamingPlatform?): List<StreamingAccount>? {
        //    Log.e(TAG, platform?.let { streamingAccounts[it] }.toString() + "--")
        return platform?.let { streamingAccounts[it] }
    }

    override fun setSelectedAccount(
        platform: StreamingPlatform,
        streamingAccount: StreamingAccount?
    ) {
        streamingAccount?.let {
            selectedStreamingAccount[platform] = it
            _accountSelected.value = platform
        }
    }

    override fun setSelectedQuality(quality: StreamQualityModel) {
        selectedStreamQuality.postValue(quality)
    }

    fun getQuality(): StreamQualityModel? = selectedStreamQuality.value

    override fun setSelectedStreamDelay(streamDelayValue: StreamDelayModel) {
        selectedStreamDelay.value = streamDelayValue
    }

    fun getSelectedStreamDelay(): StreamDelayModel? = selectedStreamDelay.value

    override fun setSelectedLanguage(language: Languages) {
        selectedLanguage.postValue(language)
    }

    fun getSelectedLanguage(): Languages? = selectedLanguage.value

    fun getSelectedChannel(platform: StreamingPlatform) = selectedStreamingAccount[platform]

    private fun getMeData(accessToken: String ) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    ResponseHandler(repository.getMeData(accessToken, UserUtil.getUserCountry(context))).handleResponse(context)
                if (data != null) {
                    processMeResponse(data)
                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/users/me")

            }
        }
    }

    private fun processMeResponse(data: StreamMeDataResponse) {
        data.data.streamingAccounts?.let { processStreamingAccounts(it) }
        storeInfoBarDataToDB(SocialInfo.getSocialInfo(data.data))
        storeUserDataToPreference(UserInfo.getUserInfo(data.data))
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.loginWithFirebaseApp(data.data.firebaseToken)
        setUpOverlayInfo(data)
        Prefs.putString(Constants.STREAMING_ACCOUNTS,Gson().toJson(data.data.streamingAccounts))
        meDataResponse.postValue(data)
    }

    fun clearStreamingAccounts() {
        this.streamingAccounts.clear()
    }

    fun clearStreamerDatabase() {
        scope.launch {
            StreamerDatabaseClient.instance.clearDatabase()
        }
    }

    private fun getMaxQuality() = context.resources.displayMetrics.run {
        val resolution = Resolution.streamResolution(this.widthPixels, this.heightPixels)
        resolution.screenHeight
    }

    fun getDefaultQuality() =
        if (getMaxQuality() < Resolution.ResolutionValue.RESOLUTION_480P.screenHeight)
            Resolution.ResolutionValue.RESOLUTION_360P.screenHeight
        else Resolution.ResolutionValue.RESOLUTION_480P.screenHeight

    fun getSystemStreamQualityList(): List<StreamQualityModel> = streamQualityList
    fun getStreamDelayListOptions(): List<StreamDelayModel> = streamDelayList

    fun getRecommendedQuality(
        qualityList: List<StreamQualityModel> = getSystemStreamQualityList(),
        internetSpeed: Int? = uploadSpeedInKbps,
        maxQuality: Int = getMaxQuality()
    ): StreamQualityModel {
        val defaultStreamQualityModel =
            qualityList.find { it.value == getDefaultQuality() } ?: qualityList[2]
        val recommendedStreamQualityModel =
            internetSpeed?.let { speed ->
                qualityList.lastOrNull { it.speed < speed } ?: qualityList[0]
            }
                ?: defaultStreamQualityModel

        val maxStreamQualityModel =
            qualityList.find { it.value == maxQuality } ?: defaultStreamQualityModel
        var finalRecommendedQuality: StreamQualityModel = recommendedStreamQualityModel
        maxStreamQualityModel?.let { maxQuality ->
            recommendedStreamQualityModel?.let { recommendedQuality ->
                if (recommendedQuality.value > maxQuality.value) {
                    finalRecommendedQuality = maxQuality
                }
            }
        }

        return finalRecommendedQuality
    }


    fun googleAuth(streamerGoogleAuthParam: StreamerGoogleAuthParam, activity: FragmentActivity) {
        viewModelScope.launch(ApiConstant.context) {
            try {
                val data =
                    ResponseHandler(repository.googleAuth(streamerGoogleAuthParam)).handleResponse(
                        activity
                    )

                googleAuthResponse.postValue(data)
                if (data != null) {
                    setAnalyticsIdentifier(data)
                    Prefs.putString(Constants.ACCESS_TOKEN, data.data.accessToken)
                    storeInfoBarDataToDB(SocialInfo.getSocialInfo(data.data))
                    storeUserDataToPreference(UserInfo.getUserInfo(data.data))
                    Prefs.putString(Constants.STREAMING_ACCOUNTS,Gson().toJson(data.data.streamingAccounts))
                    setUpOverlayInfo(data)
                    meDataSaved.postValue(true)
                }

            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/oauth/callback/google")

            }
        }
    }


    fun twitchAuth(twitchAuthParam: StreamerTwitchAuthParam, activity: FragmentActivity) {
        viewModelScope.launch(ApiConstant.context) {
            try {
                val data =
                    ResponseHandler(repository.twitchAuth(twitchAuthParam)).handleResponse(
                        activity
                    )
                twitchAuthResponse.postValue(data)

                if (data != null) {
                    setAnalyticsIdentifier(data)
                    Prefs.putString(Constants.ACCESS_TOKEN, data.data.accessToken)
                    storeInfoBarDataToDB(SocialInfo.getSocialInfo(data.data))
                    storeUserDataToPreference(UserInfo.getUserInfo(data.data))
                    setUpOverlayInfo(data)
                    meDataSaved.postValue(true)

                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/oauth/callback/twitch")

            }
        }
    }

    private fun setUpOverlayInfo(response: StreamMeDataResponse) {
        response.data.customOverlay?.let { infobarModel.isCustomOverlay = it }
        response.data.overlayUrl?.let {
            if (it.isNotEmpty()) it.last() else null
        }?.also {
            infobarModel.overlayUrl = it
            viewModelScope.launch(Dispatchers.IO) {
                infobarModel.downloadOverlay()
            }
        }
    }

    private fun storeInfoBarDataToDB(socialInfo: SocialInfo?) {
        socialInfo?.let {
            viewModelScope.launch(Dispatchers.IO) {
                StreamerDatabaseClient.instance.infoBarDao()
                    .insertInfoBarContent(DBUtils.getInfoBarDataList(it))
            }
        }
    }

    fun uploadOverlay(url: String, bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            infobarModel.uploadOverlay(url, bitmap)
        }
        overlayUploadUrl = null
    }

    fun facebookAuth(streamerFBAuthParam: StreamerFBAuthParam, activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    ResponseHandler(repository.faceBookAuth(streamerFBAuthParam)).handleResponse(
                        activity
                    )
                fbAuthResponse.postValue(data)

                if (data != null) {
                    setAnalyticsIdentifier(data)
                    Prefs.putString(Constants.ACCESS_TOKEN, data.data.accessToken)
                    storeUserDataToPreference(UserInfo.getUserInfo(data.data))
                    storeInfoBarDataToDB(SocialInfo.getSocialInfo(data.data))
                    setUpOverlayInfo(data)
                    Log.e(TAG, data.toString())
                    meDataSaved.postValue(true)

                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/oauth/callback/facebook")

            }
        }
    }

    private fun setAnalyticsIdentifier(streamMeDataResponse: StreamMeDataResponse) {
        if (!AuthUtils.isUserTokenPresent()) streamMeDataResponse.run {
            val traits = mutableListOf<Trait>()
            traits.add(Trait("name", "${data.firstName ?: ""} ${data.lastName ?: ""}"))
            data.email?.let { Trait("email", it) }?.let { traits.add(it) }
            data.profilePicUrl?.let { Trait("avatar", it) }?.let { traits.add(it) }
            data.createdAt?.let { Trait("createdAt", it) }?.let { traits.add(it) }
            data.firstName?.let { Trait("firstName", it) }?.let { traits.add(it) }
            data.lastName?.let { Trait("lastName", it) }?.let { traits.add(it) }

            if (data.newUser) {
                data._id?.let { AnalyticsApiImpl.setAlias(context, it) }
                data._id?.let { AnalyticsApiImpl.setIdentify(context, it, traits) }
                AnalyticsApiImpl.track(context, Constants.SIGN_UP)
            } else {
                data._id?.let {
                    AnalyticsApiImpl.setIdentify(
                        context,
                        it,
                        traits
                    )
                }
                AnalyticsApiImpl.track(context, Constants.LOGIN)
            }
        }
    }

    fun removeStreamingAccount(streamingAccountID: String, activity: FragmentActivity) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    ResponseHandler(repository.removeStreamingAccount(streamingAccountID)).handleResponse(
                        activity
                    )
                data!!.data.streamingAccounts?.let { processStreamingAccounts(it) }
                fbAuthResponse.postValue(data)
                if (data != null) {
                    storeUserDataToPreference(UserInfo.getUserInfo(data.data))
                    Prefs.putString(Constants.STREAMING_ACCOUNTS,Gson().toJson(data.data.streamingAccounts))
                    Log.e(TAG, data.toString())
                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(
                        e,
                        "API :/api/v1/streaming_accounts/{removeStreamingAccount}"
                    )
            }
        }
    }

    private fun storeUserDataToPreference(userData: UserInfo) {
        Prefs.putString(Constants.ACCESS_TOKEN, userData.accessToken)
        Prefs.putString(Constants.USER_ID, userData.id)
        Prefs.putString(Constants.FIRST_NAME, userData.name.firstName)
        Prefs.putString(
            Constants.USER_NAME,
            userData.name.firstName + " " + userData.name.lastName ?: ""
        )
        Prefs.putString(Constants.LAST_NAME, userData.name.lastName)
        Prefs.putString(Constants.PROFILE_PIC, userData.profilePicUrl)
        Prefs.putString(Constants.EMAIL, userData.email)
        userData.firebaseToken?.let {
            Prefs.putString(Constants.FIREBASE_AUTH, it)
        }
        // saveFeatureFlags(userData.featureFlags)
        disableZapsFeatureFlag(userData.featureFlags)

        storeKYCData(userData)

        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)
            ?.setUserId(userData.id)
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.FIRST_NAME, userData.name.firstName)
            )
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.LAST_NAME, userData.name.lastName)
            )
        TurnipPlatformApiImpl.getApp()
            .getAPI<TurnipCrashReportingApi>(TurnipCrashReportingApi::class.java)?.setCustomKey(
                Pair(Constants.EMAIL, userData.email)
            )
    }

    // TODO
    // uncomment this when merging zaps to development branch . and Delete disableZapsFeatureFlags
//    fun saveFeatureFlags(featureFlags: FeatureFlags?) {
//        Prefs.putBoolean(
//            Constants.FEATURE_REGISTRATION,
//            featureFlags?.registration ?: false
//        )
//        Prefs.putBoolean(
//            Constants.FEATURE_ZAPS,
//            featureFlags?.zaps ?: false
//        )
//        Prefs.putBoolean(
//            Constants.FEATURE_ROOMS,
//            featureFlags?.rooms ?: false
//        )
//        Prefs.putBoolean(
//            Constants.FEATURE_STREAMER,
//            featureFlags?.streams ?: false
//        )
//    }

    // TODO
    // remove this method when zaps are merged into development,
    // for now only enable rooms and streams and don't respect what me api gives in response.
    fun disableZapsFeatureFlag(featureFlags: FeatureFlags?) {
        Prefs.putBoolean(
            Constants.FEATURE_REGISTRATION,
            featureFlags?.registration ?: false
        )
        Prefs.putBoolean(
            Constants.FEATURE_ZAPS,
            false
        )
        Prefs.putBoolean(
            Constants.FEATURE_ROOMS,
            true
        )
        Prefs.putBoolean(
            Constants.FEATURE_STREAMER,
            true
        )
    }

    private fun storeKYCData(userData: UserInfo) {
        try {
            Prefs.putString(Constants.KYC_STATUS, userData.kycStatus ?: "")
            val kycDetails = Gson().toJson(userData.kycDetails)
            Prefs.putString(Constants.KYC_DETAILS, kycDetails)
        } catch (e: Exception) {
            Log.e(TAG, "storeKYCData: ", e)
        }
    }

    fun fetchEarningDetails() {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(earningResponse) {
                        repository.getEarnings()
                    }.handleResponse(
                        context
                    )
                Log.d("fetchEarningDetails", data.toString())
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/users/earnings")

            }
        }
    }

    fun syncCustomRTMP(customData: CustomRTMP) {
        scope.launch(ApiConstant.context) {
            try {

                val data =
                    ResponseHandler(
                        repository.updateCustomRTMP(
                            CustomRTMPRequestBody(
                                customData.url,
                                customData.key
                            )
                        )
                    )
                        .handleResponse(context)
                if (data != null) {
                    selectedStreamingPlatform.remove(StreamerSharedViewModel.StreamingPlatform.CUSTOM)
                    isCustomRtmpSelected.postValue(true)
                    data.data.streamingAccounts?.let { processStreamingAccounts(it) }
                }
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/streaming_accounts/custom_rtmp")

            }
        }
    }

    var loginWithFB = MutableLiveData<Boolean>()
    var loginWithYt = MutableLiveData<Boolean>()
    var loginWithTwitch = MutableLiveData<Boolean>()


    val streamHome: LiveData<StatefulResult<StreamHomeResponse>>
        get() = _streamHome
    private val _streamHome = MutableLiveData<StatefulResult<StreamHomeResponse>>()

    fun getStreamHome() {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_streamHome) {
                       repository.getStreamHome()
                    }.handleResponse(context)
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/streams/homep")
            }
        }
    }


    val streamEndStat: LiveData<StatefulResult<StreamStatResponse>>
        get() = _streamEndStat
    private val _streamEndStat = MutableLiveData<StatefulResult<StreamStatResponse>>()

    fun getStreamHome(streamId : String) {
        scope.launch(ApiConstant.context) {
            try {
                val data =
                    StatefulResponseHandler(_streamEndStat) {
                       repository.getStreamStat(streamId)
                    }.handleResponse(context)
            } catch (e: Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : api/v1/streams/$streamId/stats")
            }
        }
    }

    fun fetchOverlayInfoForDetails(data: GetOverlayUrlRequestBody, selectedImage: Uri) {
        _overlayUploadLoader.postValue(true)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                ResponseHandler(repository.getUploadUrl(data)).handleResponse(context)?.let {
                    val customOverlayFile =
                        ImageUtil.saveCustomOverlayGifBitmapFromUri(context, selectedImage)
                    _selectedImageURI.postValue(selectedImage)
                    uploadOverlay(it.data!!.uploadUrl,customOverlayFile)
                }
            } catch (e: java.lang.Exception) {
                _overlayUploadLoader.postValue(false)
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : /api/v1/stream`s/overlays")
            }
        }
    }

    private fun uploadOverlay(thumbnailUploadUrl : String, thumbnailFile : File) {
        viewModelScope.launch(ApiConstant.context) {
            try {
                thumbnailUploadUrl.let {
                    val data = ResponseHandler(repository.uploadImage(it, thumbnailFile))
                        .handleResponse(context)
                    if (data != null) {
                        if (infobarModel.isCustomOverlay) {
                            overlayUploadUrl = thumbnailUploadUrl
                        }
                    } else {
                        _overlayUploadLoader.postValue(false)
                    }
                }
            }catch (e: java.lang.Exception) {
                _overlayUploadLoader.postValue(false)
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : Upload Image $thumbnailUploadUrl")
            }
        }
    }


}