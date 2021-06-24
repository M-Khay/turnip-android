package gg.turnip.streamer.donation

import android.graphics.Color
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.Font
import org.junit.Test

import org.junit.Assert.*

class DonationEffectTest {
    private fun getRegularDonationEffect(): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "Xeno Gamer just donated $2000",
        10f,
        Color.WHITE,
        20f,
        100f
    )

    private fun getBiggerNameDonationEffect(): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "Xeno Gamerrr just donated $2000",
        10f,
        Color.WHITE,
        20f,
        100f
    )

    private fun getNameOutOfRangeDonationEffect(): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "Xeno Gameetwewrwwer23rewrewrwerrr just donated $2000",
        10f,
        Color.WHITE,
        20f,
        100f
    )

    private fun getDonationOutOfRangeDonationEffect(): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "Xeno Gamer just donated $200000034534534500",
        10f,
        Color.WHITE,
        20f,
        100f
    )

    private fun getDonationNameOutOfRangeDonationEffect(): DonationEffect = DonationEffect(
        R.drawable.donation_asset,
        Font.RUBIK_MEDIUM,
        "Xeno Gamerhksjdfierfkwjhgfiugefkhsdfiugefksejgfie just donated $200000034534534500",
        10f,
        Color.WHITE,
        20f,
        100f
    )


    @Test
    fun `donation text length is 28`() {
        val donation = getRegularDonationEffect()
        println("${donation.text} : ${donation.getEllipsizedText()} | length: ${donation.getEllipsizedText().length}")
        assert(donation.getEllipsizedText().length == 28)
    }

    @Test
    fun `donation text length greater 28 due to donner name`() {
        val donation = getBiggerNameDonationEffect()
        println("${donation.text} : ${donation.getEllipsizedText()} | length: ${donation.getEllipsizedText().length}")
        assert(donation.getEllipsizedText().length == 28)
    }

    @Test
    fun `donation text length greater 28 due to donner name too long`() {
        val donation = getNameOutOfRangeDonationEffect()
        println("${donation.text} : ${donation.getEllipsizedText()} | length: ${donation.getEllipsizedText().length}")
        assert(donation.getEllipsizedText().length == 28)
    }


    @Test
    fun `donation text length greater 28 due to amount too long`() {
        val donation = getDonationOutOfRangeDonationEffect()
        println("${donation.text} : ${donation.getEllipsizedText()} | length: ${donation.getEllipsizedText().length}")
        assert(donation.getEllipsizedText().length == 28)
    }

    @Test
    fun `donation text length greater 28 due to amount and name too long`() {
        val donation = getDonationNameOutOfRangeDonationEffect()
        println("${donation.text} : ${donation.getEllipsizedText()} | length: ${donation.getEllipsizedText().length}")
        assert(donation.getEllipsizedText().length == 28)
    }
}