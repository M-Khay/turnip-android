package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.InfoBar
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.InfoBarType
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.Line
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.UserInfoType
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.InfoBarBanner
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.details.InfoWidgetData
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.details.WidgetInfoType

class StreamOverlayWidgetHomeViewModel : ViewModel() {
    private val _infoBarSelected = MutableLiveData<InfoBar>()
    val infoBarSelected: LiveData<InfoBar>
        get() = _infoBarSelected

    var selectedInfoBarBanner: InfoBarBanner? = null
    fun prepareInfoBarBanner(infoBarDataList: List<InfoWidgetData>) {
        selectedInfoBarBanner?.let {
            val map = mutableMapOf<UserInfoType, String>()
            infoBarDataList.forEach { infoBarData ->
                when (infoBarData.infoType) {
                    WidgetInfoType.PAYTM, WidgetInfoType.GOOGLE_PAY -> map[UserInfoType.PAYMENT] =
                        infoBarData.value
                    WidgetInfoType.TWITTER_HANDLE -> map[UserInfoType.TWITTER] = infoBarData.value
                    WidgetInfoType.INSTAGRAM_HANDLER -> map[UserInfoType.INSTAGRAM] =
                        infoBarData.value
                    WidgetInfoType.FACEBOOK_HANDLE -> map[UserInfoType.FACEBOOK] = infoBarData.value
                    WidgetInfoType.UPI_HANDLE -> map[UserInfoType.UPI] = infoBarData.value
                }
            }

            it.infoBar.userInfo.forEach { userInfo ->
                userInfo.text.line1.text = map[userInfo.type]
            }

            _infoBarSelected.value = it.infoBar
        }
    }
}