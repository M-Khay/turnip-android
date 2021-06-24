package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatEntity

class DonationOverlayViewModel(moshi: Moshi) : OverlayViewModel {
    private val donationModelList = mutableListOf<DonationOverlayModel>()

    val donationEvents: LiveData<List<DonationOverlayModel>>
        get() = _donationEvents
    private val _donationEvents = MutableLiveData<List<DonationOverlayModel>>()

    private val adapter = moshi.adapter(DonationEntity::class.java)

    override fun setupInitialValue() {
        _donationEvents.postValue(donationModelList)
    }

    override fun parseJSON(data: String) {
        val entity = getEntity(data)
        entity?.let {
            donationModelList.add(
                0,
                DonationOverlayModel(
                    it.user?.profilePicUrl ?: "",
                    it.user?.name ?: "",
                    it.payload?.message?.text ?: "",
                    it.payload?.donation?.amountText ?: "",
                    it.platform ?: "",
                    it.payload?.donation?.imageUrlApp?: ""
                )
            )
            _donationEvents.postValue(donationModelList)
        }
    }

    @VisibleForTesting
    fun getEntity(data: String): DonationEntity? = adapter.fromJson(data)

    override fun parseJSON(data: String, context: Context) {
        TODO("Not yet implemented")
    }
}