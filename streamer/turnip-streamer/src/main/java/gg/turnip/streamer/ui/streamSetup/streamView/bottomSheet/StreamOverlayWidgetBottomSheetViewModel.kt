package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBar

class StreamOverlayWidgetBottomSheetViewModel : ViewModel() {

     val _drawInfoBar = MutableLiveData<InfoBar>()
    val drawInfoBar: LiveData<InfoBar>
        get() = _drawInfoBar

     val _drawCustomBanner = MutableLiveData<CustomBanner>()
    val drawCustomBanner: LiveData<CustomBanner>
        get() = _drawCustomBanner

    fun setSelectedInfoBar(infoBar: InfoBar) {
        _drawInfoBar.value = infoBar
    }
    fun setSelectedCustomBanner(customBanner: CustomBanner) {
        _drawCustomBanner.value = customBanner
    }

    var tempInfoBar: InfoBar? = null

}