package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import android.content.Context
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.VisibleForTesting
import androidx.core.net.toUri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.squareup.moshi.Moshi
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.infobar.InfoBarModel
import gg.turnip.streamer.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.ui.overlay.expanded.panel.OverlayViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.Font
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream

class DonationOverlayViewModel(val repository: ApiClient, moshi: Moshi) : OverlayViewModel {
    private val donationModelList = mutableListOf<DonationOverlayModel>()
    private val donationEffectMap = mutableMapOf<String, File>()

    val donationEvents: LiveData<List<DonationOverlayModel>>
        get() = _donationEvents
    private val _donationEvents = MutableLiveData<List<DonationOverlayModel>>()

    val donationEvent: LiveData<DonationEffect>
        get() = _donationEvent
    private val _donationEvent = MutableLiveData<DonationEffect>()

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
                    it.platform ?: "",
                    it.payload?.donation?.imageUrlApp?: ""
                )
            )
            _donationEvents.postValue(donationModelList)
            downloadDonation(context, it)
            showDonationToast(it, context)
        }
    }

    private fun prepareDonationEffect(donation: DonationEntity, effectUri: Uri ): DonationEffect = DonationEffect(
        effectUri,
        if (donation.platform == "turnip") Font.RUBIK_BOLD else Font.RUBIK_MEDIUM,
        donation.payload?.donation?.donationText?: "${donation.user?.name} donated ${donation.payload?.donation?.amountText}",
        10f,
        Color.WHITE,
        20f,
        100f,
        if (donation.platform == "turnip") DONATION_PLATFORM.TURNIP else DONATION_PLATFORM.YOUTUBE
    )

    private fun writeDonationToDisc(url: String, body: ResponseBody,context: Context, donation: DonationEntity) {
        val donationFile = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "donation_effect.png")
        val inputStream = body.byteStream()
        val fileOut = FileOutputStream(donationFile)
        fileOut.use { output ->
            val buffer = ByteArray(4 * 1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }
        Log.d("donation","donatoin file writtern at: ${donationFile.toURI().toString()}")

        _donationEvent.postValue(prepareDonationEffect(donation, donationFile.toUri()))
    }

    private suspend fun downloadDonation(context: Context, donationEntity: DonationEntity) {
        donationEntity.payload?.donation?.imageUrlStream?.let {
            try {
                val response = repository.downloadOverlay(it)
                Log.d("donation", response.code().toString())
                /*
                if (response.code()  != 200 || response.code()  != 201) {
                    throw Exception("Donation download failed. Response status: ${response.code()}")
                }*/
                response.body()?.let { body -> writeDonationToDisc(it, body, context, donationEntity) }
                //TODO: show user that download failed
            }catch (e: java.lang.Exception) {
                Log.d("donation", "Exception: ${e.message}")
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
                    ?.logExceptionWithMessage(e, "API : Download Donation $it")
            }
        } ?: showDefaultDonationEffect(donationEntity)
    }

    private fun showDefaultDonationEffect(donation: DonationEntity) {
        _donationEvent.postValue(
            DonationEffect(
                null, //Uri.parse("android.resource://your.package.here/drawable/donation_asset"),
                if (donation.platform == "turnip") Font.RUBIK_BOLD else Font.RUBIK_MEDIUM,
                donation.payload?.donation?.donationText ?: "${donation.user?.name} donated ${donation.payload?.donation?.amountText}",
                10f,
                Color.WHITE,
                20f,
                100f,
                if (donation.platform == "turnip") DONATION_PLATFORM.TURNIP else DONATION_PLATFORM.YOUTUBE
            )
        )
    }


    private fun showDonationToast(donation: DonationEntity, context: Context) {
        val text = "${donation.user?.name ?: "Someone"} sent ${donation.payload?.donation?.amountText}"
        Config.showCustomToastWhileStreaming(text, context)
    }

    @VisibleForTesting
    fun getEntity(data: String): DonationEntity? = adapter.fromJson(data)
}

enum class DONATION_PLATFORM(
    val pName: String,
    val widthPer: Double,
    val heightPer: Double,
    val textPer: Double
) {
    TURNIP(
        "turnip",
        34 / 100.00,
        40 / 100.00,
        6.3 / 100.00
    ),
    YOUTUBE(
        "youtube",
        29 / 100.00,
        18 / 100.00,
        14 / 100.00
    ),
    FACEBOOK(
        "facebook",
        29 / 100.00,
        18 / 100.00,
        14 / 100.00
    )
}