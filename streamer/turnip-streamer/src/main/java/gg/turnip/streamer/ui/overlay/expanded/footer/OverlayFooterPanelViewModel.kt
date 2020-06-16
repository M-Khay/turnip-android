package gg.turnip.streamer.ui.overlay.expanded.footer

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel

class OverlayFooterPanelViewModel(moshi: Moshi) : OverlayViewModel {

    val totalViewers: LiveData<Int>
        get() = _totalViewers
    private val _totalViewers = MutableLiveData<Int>()

    val currentViewers: LiveData<Int>
        get() = _currentViewers
    private val _currentViewers = MutableLiveData<Int>()

    private val adapter = moshi.adapter(StatsEntity::class.java)

    fun initializeValues() {
        _totalViewers.postValue(0)
        _currentViewers.postValue(0)
    }

    override fun parseJSON(data: String) {
        adapter.fromJson(data)?.let {
            _totalViewers.postValue(it.payload.totalViewers)
            _currentViewers.postValue(it.payload.currentViewers)
        }
    }
}