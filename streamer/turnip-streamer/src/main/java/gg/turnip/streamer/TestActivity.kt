package gg.turnip.streamer

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import gg.turnip.streamer.databinding.ActivityTestBinding
import gg.turnip.streamer.donation.DonationBitmapGenerator
import gg.turnip.streamer.donation.DonationEffect
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay.DONATION_PLATFORM
import gg.turnip.streamer.ui.streamSetup.streamView.Font

class TestActivity : AppCompatActivity() {

    private lateinit var mBinding : ActivityTestBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.setContentView(this,R.layout.activity_test)
        val dimens = Resolution.ResolutionValue.RESOLUTION_1080P
        val bitmap = DonationBitmapGenerator(this, prepareDonationEffect()).donationBitmap(
            dimens.screenWidth,
            dimens.screenHeight
        )
        mBinding.image.setImageBitmap(bitmap)
    }

    private fun prepareDonationEffect(): DonationEffect = DonationEffect(
        null,
        Font.RUBIK_MEDIUM,
        "Carry minati donated $1000",
        10f,
        Color.WHITE,
        20f,
        100f,
        DONATION_PLATFORM.TURNIP
    )
}