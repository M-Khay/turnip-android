package gg.turnip.streamer.ui.overlay.expanded.panel.subscribersOverlay

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DonationEntity

class SubscribersOverlayViewModel(moshi: Moshi) : OverlayViewModel {

    private val subscriberModelList = mutableListOf<SubscribersOverlayModel>()

    val subscriberEvents: LiveData<List<SubscribersOverlayModel>>
        get() = _subscriberEvents
    private val _subscriberEvents = MutableLiveData<List<SubscribersOverlayModel>>()

    private val adapter = moshi.adapter(SubscriptionEntity::class.java)

    override fun setupInitialValue() {
        _subscriberEvents.postValue(subscriberModelList)
    }

    override suspend fun parseJSON(data: String) {
        val entity = adapter.fromJson(data)
        entity?.let {
            subscriberModelList.add(
                0,
                SubscribersOverlayModel(
                    it.user?.profilePicUrl ?: "",
                    it.user?.name ?: "",
                    it.user?.name ?: ""
                    //  it.user.handle
                )
            )
            _subscriberEvents.postValue(subscriberModelList)
        }
    }

    override suspend fun parseJSON(data: String, context: Context) {
        TODO("Not yet implemented")
    }
}