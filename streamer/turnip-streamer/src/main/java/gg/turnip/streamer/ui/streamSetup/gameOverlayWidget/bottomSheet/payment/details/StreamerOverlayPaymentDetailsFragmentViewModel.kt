package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.details

import androidx.lifecycle.ViewModel

class StreamerOverlayPaymentDetailsFragmentViewModel : ViewModel() {
    val infoWidgetList = listOf<WidgetInfoType>(
        WidgetInfoType.PAYTM,
        WidgetInfoType.GOOGLE_PAY,
        WidgetInfoType.UPI_HANDLE,
        WidgetInfoType.TWITTER_HANDLE,
        WidgetInfoType.INSTAGRAM_HANDLER,
        WidgetInfoType.FACEBOOK_HANDLE
    )
}
