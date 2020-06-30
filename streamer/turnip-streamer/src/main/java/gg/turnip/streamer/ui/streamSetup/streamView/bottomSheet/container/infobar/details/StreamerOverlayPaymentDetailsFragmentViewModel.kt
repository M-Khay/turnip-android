package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import androidx.lifecycle.ViewModel

class StreamerOverlayPaymentDetailsFragmentViewModel : ViewModel() {
    private val _infoWidgetDataList = mutableListOf<InfoWidgetData>()
    val infoWidgetDataList: List<InfoWidgetData>
        get() = _infoWidgetDataList

    val infoWidgetList = listOf<WidgetInfoType>(
        WidgetInfoType.PAYTM,
        WidgetInfoType.GOOGLE_PAY,
        WidgetInfoType.UPI_HANDLE,
        WidgetInfoType.TWITTER_HANDLE,
        WidgetInfoType.INSTAGRAM_HANDLER,
        WidgetInfoType.FACEBOOK_HANDLE
    )

    fun saveData(dataList: List<InfoWidgetData>) {
        _infoWidgetDataList.clear()
        dataList.forEach { data ->
            data.takeIf { it.value.isNotEmpty() }?.let {
                _infoWidgetDataList.add(it)
            }
        }
    }
}

data class InfoWidgetData(val value: String, val infoType: WidgetInfoType)