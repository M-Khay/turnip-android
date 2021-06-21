package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.content.Context
import androidx.annotation.VisibleForTesting
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay.ChatEntity
import gg.turnip.streamer.utils.Config

class DonationOverlayViewModel(moshi: Moshi) : OverlayViewModel {
    private val donationModelList = mutableListOf<DonationOverlayModel>()

    val donationEvents: LiveData<List<DonationOverlayModel>>
        get() = _donationEvents
    private val _donationEvents = MutableLiveData<List<DonationOverlayModel>>()

    val donationEvent: LiveData<DonationEntity>
        get() = _donationEvent
    private val _donationEvent = MutableLiveData<DonationEntity>()

    private val adapter = moshi.adapter(DonationEntity::class.java)

    override fun setupInitialValue() {
        _donationEvents.postValue(donationModelList)
    }

    override suspend fun parseJSON(data: String) {
        TODO("Not yet implemented")
    }

    override suspend fun parseJSON(data: String, context: Context) {
        val entity = getEntity(data)
        entity?.let {
            donationModelList.add(
                0,
                DonationOverlayModel(
                    it.user?.profilePicUrl ?: "",
                    it.user?.name ?: "",
                    it.payload?.message?.text ?: "",
                    it.payload?.donation?.amountText ?: "",
                    it.platform ?: ""
                )
            )
            _donationEvents.postValue(donationModelList)
            _donationEvent.postValue(it)
            showChatToast(it, context)
        }
    }

    private fun showChatToast(donation: DonationEntity, context: Context) {
        val text = "${donation.user?.name ?: "Someone"} sent ${donation.payload?.donation?.currency}${donation.payload?.donation?.amountText}"
        Config.showCustomToastWhileStreaming(text, context)
    }

    @VisibleForTesting
    fun getEntity(data: String): DonationEntity? = adapter.fromJson(data)
}