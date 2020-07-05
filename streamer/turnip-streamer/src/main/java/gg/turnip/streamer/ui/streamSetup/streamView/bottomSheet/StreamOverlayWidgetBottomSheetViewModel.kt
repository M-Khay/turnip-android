package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBar

class StreamOverlayWidgetBottomSheetViewModel : ViewModel() {

    private val _drawInfoBar = MutableLiveData<InfoBar>()
    val drawInfoBar: LiveData<InfoBar>
        get() = _drawInfoBar

    fun setSelectedInfoBar(infoBar: InfoBar) {
        _drawInfoBar.value = infoBar
    }


    var closeBottomSheet = MutableLiveData<Boolean>()
}