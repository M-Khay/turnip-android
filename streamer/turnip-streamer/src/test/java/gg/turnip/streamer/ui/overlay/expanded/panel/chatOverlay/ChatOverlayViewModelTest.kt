package gg.turnip.streamer.ui.overlay.expanded.panel.chatOverlay

import com.squareup.moshi.Moshi
import org.junit.Test

class ChatOverlayViewModelTest {
    private val moshi = Moshi.Builder().build()
    private val chatViewModel: ChatOverlayViewModel = ChatOverlayViewModel(moshi)

    @Test
    fun when_field_not_present_then_parse_success() {
       val chatEntity = chatViewModel.getEntity(getChatEntityObjectWithMissingField())
        assert(chatEntity?.eventType == "event")
    }

    @Test
    fun when_field_null_then_parse_success() {
        val chatEntity = chatViewModel.getEntity(getChatEntityObjectWithNullField())
        assert(chatEntity?.eventType == "event")
    }

    private fun getChatEntityObjectWithMissingField(): String {
        return "{\n" +
                "  \"eventType\": \"event\",\n" +
                "  \"detailedEventType\": \"test\",\n" +
                "  \"platform\": \"YT\",\n" +
//                "  \"id\": null,\n" +
                "  \"timestamp\": 1234456456,\n" +
                "  \"payload\": {\n" +
                "    \"message\": {\n" +
                "      \"text\": \"message\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"user\": {\n" +
                "    \"name\": \"CarryMinati\",\n" +
                "    \"profilePicUrl\": \"http: //test_url\"\n" +
                "  }\n" +
                "}"
    }

    private fun getChatEntityObjectWithNullField(): String {
        return "{\n" +
                "  \"eventType\": \"event\",\n" +
                "  \"detailedEventType\": \"test\",\n" +
                "  \"platform\": \"YT\",\n" +
                "  \"id\": null,\n" +
                "  \"timestamp\": 1234456456,\n" +
                "  \"payload\": {\n" +
                "    \"message\": {\n" +
                "      \"text\": \"message\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"user\": {\n" +
                "    \"name\": \"CarryMinati\",\n" +
                "    \"profilePicUrl\": \"http: //test_url\"\n" +
                "  }\n" +
                "}"
    }
}