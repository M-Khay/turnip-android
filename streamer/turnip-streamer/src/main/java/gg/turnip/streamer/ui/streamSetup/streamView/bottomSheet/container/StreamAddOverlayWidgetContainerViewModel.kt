package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBar
import gg.turnip.streamer.ui.streamSetup.streamView.UserInfoType
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.InfoBarBanner
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.InfoWidgetData
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

class StreamAddOverlayWidgetContainerViewModel : ViewModel() {

    private val _infoBarSelected = MutableLiveData<InfoBar>()
    val infoBarSelected: LiveData<InfoBar>
        get() = _infoBarSelected

    val _customBannerSelected = MutableLiveData<CustomBanner>()
    val customBannerSelected: LiveData<CustomBanner>
        get() = _customBannerSelected

    var selectedInfoBarBanner: InfoBarBanner? = null

    fun prepareInfoBarBanner(infoBarDataList: List<InfoWidgetData>) {
        selectedInfoBarBanner?.let {
            val map = mutableMapOf<UserInfoType, String>()
            infoBarDataList.forEach { infoBarData ->
                when (infoBarData.infoType) {
                    WidgetInfoType.PAYTM -> map[UserInfoType.PAYMENT] =
                        infoBarData.value
                    WidgetInfoType.TWITTER_HANDLE -> map[UserInfoType.TWITTER] = infoBarData.value
                    WidgetInfoType.INSTAGRAM_HANDLER -> map[UserInfoType.INSTAGRAM] =
                        infoBarData.value
                    WidgetInfoType.FACEBOOK_HANDLE -> map[UserInfoType.FACEBOOK] = infoBarData.value
                    WidgetInfoType.UPI_HANDLE -> map[UserInfoType.UPI] = infoBarData.value
                }
            }

            it.infoBar.userInfoList.forEach { userInfo ->
                userInfo.text.line1.text = map[userInfo.type]
            }

            _infoBarSelected.value = it.infoBar
        }
    }
}