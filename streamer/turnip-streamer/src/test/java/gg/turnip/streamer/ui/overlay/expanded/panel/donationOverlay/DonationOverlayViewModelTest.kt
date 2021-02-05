package gg.turnip.streamer.ui.overlay.expanded.panel.donationOverlay

import com.squareup.moshi.Moshi
import org.junit.Assert.*
import org.junit.Test

class DonationOverlayViewModelTest {
    private val moshi = Moshi.Builder().build()
    private val donationViewModel:DonationOverlayViewModel = DonationOverlayViewModel(moshi)

    @Test
    fun when_fields_present_then_parse_success() {
        val donationEntity = donationViewModel.getEntity(getDonationEntityObjectWithOutNullOrEmptyField())
        assert(donationEntity?.eventType == "event")
    }

    @Test
    fun when_fields_donation_not_present_then_parse_success() {
        val donationEntity = donationViewModel.getEntity(getDonationEntityObjectWithNullDonationField())
        assert(donationEntity?.eventType == "event")
    }

    private fun getDonationEntityObjectWithOutNullOrEmptyField(): String {
        return "{\n" +
                "  \"eventType\": \"event\",\n" +
                "  \"detailedEventType\": \"test\",\n" +
                "  \"platform\": \"YT\",\n" +
                "  \"id\": \"123434\",\n" +
                "  \"timestamp\": 1234456456,\n" +
                "  \"payload\": {\n" +
                "    \"message\": {\n" +
                "      \"text\": \"message\"\n" +
                "    },\n" +
                "    \"donation\": {\n" +
                "      \"amount\": 20,\n" +
                "      \"currency\": \"INR\",\n" +
                "      \"amountText\": \"20\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"user\": {\n" +
                "    \"name\": \"CarryMinati\",\n" +
                "    \"profilePicUrl\": \"http: //test_url\"\n" +
                "  }\n" +
                "}"
    }

    private fun getDonationEntityObjectWithNullDonationField(): String {
        return "{\n" +
                "  \"eventType\": \"event\",\n" +
                "  \"detailedEventType\": \"test\",\n" +
                "  \"platform\": \"YT\",\n" +
                "  \"id\": null,\n" +
                "  \"timestamp\": 1234456456,\n" +
                "  \"payload\": {\n" +
                "    \"message\": {\n" +
                "      \"text\": \"message\"\n" +
                "    },\n" +
                "    \"donation\": null\n" +
                "  },\n" +
                "  \"user\": {\n" +
                "    \"name\": \"CarryMinati\",\n" +
                "    \"profilePicUrl\": \"http: //test_url\"\n" +
                "  }\n" +
                "}"
    }
}