package gg.turnip.streamer.db

import androidx.room.TypeConverter
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

class Converters {

    @TypeConverter
    fun fromWidgetInfoType(value : WidgetInfoType) =  value.title

    @TypeConverter
    fun toWidgetInfoType(value : String) : WidgetInfoType {
        return when(value){
            WidgetInfoType.PAYTM.title -> WidgetInfoType.PAYTM
            WidgetInfoType.UPI_HANDLE.title -> WidgetInfoType.UPI_HANDLE
            WidgetInfoType.TWITTER_HANDLE.title -> WidgetInfoType.TWITTER_HANDLE
            WidgetInfoType.FACEBOOK_HANDLE.title -> WidgetInfoType.FACEBOOK_HANDLE
            WidgetInfoType.INSTAGRAM_HANDLER.title -> WidgetInfoType.INSTAGRAM_HANDLER
            else -> WidgetInfoType.PAYTM
        }
    }
}