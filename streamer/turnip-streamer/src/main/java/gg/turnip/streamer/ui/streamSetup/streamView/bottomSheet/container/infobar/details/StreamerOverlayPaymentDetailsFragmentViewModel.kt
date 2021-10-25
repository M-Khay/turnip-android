package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gg.turnip.streamer.db.InfoBar
import gg.turnip.streamer.db.StreamerDatabaseClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StreamerOverlayPaymentDetailsFragmentViewModel : ViewModel() {
    private val _infoWidgetDataList = mutableListOf<InfoWidgetData>()
    val infoWidgetDataList: List<InfoWidgetData>
        get() = _infoWidgetDataList

    val infoWidgetList = listOf<WidgetInfoType>(
        WidgetInfoType.PAYTM,
        WidgetInfoType.UPI_HANDLE,
        WidgetInfoType.TWITTER_HANDLE,
        WidgetInfoType.INSTAGRAM_HANDLER,
        WidgetInfoType.FACEBOOK_HANDLE
    )

    fun saveData(dataList: List<InfoWidgetData>) {
        val infoBarList = mutableListOf<InfoBar>()
        _infoWidgetDataList.clear()
        dataList.forEach { data ->
            data.takeIf { it.value.isNotEmpty() }?.let {
                _infoWidgetDataList.add(it)
            }
            //update database list with complete data
            infoBarList.add(InfoBar(data.infoType, data.value))
        }
        // save infoBar data to DB.
        viewModelScope.launch(Dispatchers.IO) {
            StreamerDatabaseClient.instance.infoBarDao().insertInfoBarContent(infoBarList)
        }
    }
}

data class InfoWidgetData(val value: String, val infoType: WidgetInfoType)