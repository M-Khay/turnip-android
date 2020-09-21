package gg.turnip.streamer.utils

import gg.turnip.streamer.db.InfoBar
import gg.turnip.streamer.ui.streamSetup.gameSelect.SocialInfo
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

object DBUtils {

    fun getInfoBarDataList(socialInfo: SocialInfo): List<InfoBar>{
        val infoWidgetList = listOf<WidgetInfoType>(
            WidgetInfoType.PAYTM,
            WidgetInfoType.UPI_HANDLE,
            WidgetInfoType.TWITTER_HANDLE,
            WidgetInfoType.INSTAGRAM_HANDLER,
            WidgetInfoType.FACEBOOK_HANDLE
        )
        val infoBarDataList = mutableListOf<InfoBar>()
        socialInfo.let { socialInfo ->
            for (infoType in infoWidgetList) {
                when (infoType) {
                    WidgetInfoType.PAYTM ->
                        socialInfo.paytm?.let {
                            infoBarDataList.add(
                                InfoBar(
                                    WidgetInfoType.PAYTM,
                                    socialInfo.paytm
                                )
                            )
                        }
                    WidgetInfoType.UPI_HANDLE ->
                        socialInfo.upiHandle?.let {
                            infoBarDataList.add(
                                InfoBar(
                                    WidgetInfoType.UPI_HANDLE,
                                    socialInfo.upiHandle
                                )
                            )
                        }
                    WidgetInfoType.TWITTER_HANDLE ->
                        socialInfo.twitterHandle?.let {
                            infoBarDataList.add(
                                InfoBar(
                                    WidgetInfoType.TWITTER_HANDLE,
                                    socialInfo.twitterHandle
                                )
                            )
                        }
                    WidgetInfoType.FACEBOOK_HANDLE ->
                        socialInfo.facebookHandle?.let {
                            infoBarDataList.add(
                                InfoBar(
                                    WidgetInfoType.FACEBOOK_HANDLE,
                                    socialInfo.facebookHandle
                                )
                            )
                        }
                    WidgetInfoType.INSTAGRAM_HANDLER ->
                        socialInfo.instagramHandle?.let {
                            infoBarDataList.add(
                                InfoBar(
                                    WidgetInfoType.INSTAGRAM_HANDLER,
                                    socialInfo.instagramHandle
                                )
                            )
                        }
                }
            }
        }
        return infoBarDataList
    }
}