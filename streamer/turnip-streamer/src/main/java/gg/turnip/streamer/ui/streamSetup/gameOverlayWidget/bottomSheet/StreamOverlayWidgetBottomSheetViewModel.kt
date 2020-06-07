package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.InfoBar

class StreamOverlayWidgetBottomSheetViewModel : ViewModel() {

    private val _drawInfoBar = MutableLiveData<InfoBar>()
    val drawInfoBar: LiveData<InfoBar>
        get() = _drawInfoBar

    fun setSelectedInfoBar(infoBar: InfoBar) {
        _drawInfoBar.value = infoBar
    }
}