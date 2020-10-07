package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import androidx.lifecycle.ViewModel
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.*

class StreamerOverlayPaymentWidgetViewModel : ViewModel() {
    private val listOfInfoBar: List<InfoBar>
        get() = listOf(
            InfoBar(
                "",
                637.49f,
                26.5f,
                listOf(
                    UserInfo(
                        Logo("", 12f, 12f, 25f, 8f),
                        Text(
                            Line(null, 8f, 41f, 7f, Font.EXO_BOLD),
                            Line("PAYTM/GPAY", 5f, 41f, 16f, Font.EXO_BOLD)
                        ),
                        UserInfoType.PAYMENT
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 118f, 4f),
                        Text(Line(null, 8f, 132f, 5f, Font.EXO_BOLD)),
                        UserInfoType.FACEBOOK
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 269f, 5f),
                        Text(Line(null, 8f, 283f, 5f, Font.EXO_BOLD)),
                        UserInfoType.TWITTER
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 386f, 5f),
                        Text(Line(null, 8f, 400f, 5f, Font.EXO_BOLD)),
                        UserInfoType.INSTAGRAM
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 534f, 7f),
                        Text(
                            Line(null, 8f, 548f, 7f, Font.EXO_BOLD),
                            Line("UPI ID", 5f, 547f, 16f, Font.EXO_BOLD)
                        ),
                        UserInfoType.UPI
                    )
                ),
                InfoBarType.TYPE1
            ),
            InfoBar(
                "",
                637.49f,
                26.5f,
                listOf(
                    UserInfo(
                        Logo("", 12f, 12f, 25f, 8f),
                        Text(
                            Line(null, 8f, 41f, 7f, Font.EXO_BOLD),
                            Line("PAYTM/GPAY", 5f, 41f, 16f, Font.EXO_BOLD)
                        ),
                        UserInfoType.PAYMENT
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 118f, 4f),
                        Text(Line(null, 8f, 132f, 5f, Font.EXO_BOLD)),
                        UserInfoType.FACEBOOK
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 269f, 5f),
                        Text(Line(null, 8f, 283f, 5f, Font.EXO_BOLD)),
                        UserInfoType.TWITTER
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 386f, 5f),
                        Text(Line(null, 8f, 400f, 5f, Font.EXO_BOLD)),
                        UserInfoType.INSTAGRAM
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 534f, 7f),
                        Text(
                            Line(null, 8f, 548f, 7f, Font.EXO_BOLD),
                            Line("UPI ID", 5f, 547f, 16f, Font.EXO_BOLD)
                        ),
                        UserInfoType.UPI
                    )
                ),
                InfoBarType.TYPE2
            ),
            InfoBar(
                "",
                637.49f,
                26.5f,
                listOf(
                    UserInfo(
                        Logo("", 12f, 12f, 25f, 8f),
                        Text(
                            Line(null, 8f, 41f, 7f, Font.EXO_BOLD),
                            Line("PAYTM/GPAY", 5f, 41f, 16f, Font.EXO_BOLD)
                        ),
                        UserInfoType.PAYMENT
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 118f, 4f),
                        Text(Line(null, 8f, 132f, 5f, Font.EXO_BOLD)),
                        UserInfoType.FACEBOOK
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 269f, 5f),
                        Text(Line(null, 8f, 283f, 5f, Font.EXO_BOLD)),
                        UserInfoType.TWITTER
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 386f, 5f),
                        Text(Line(null, 8f, 400f, 5f, Font.EXO_BOLD)),
                        UserInfoType.INSTAGRAM
                    ),
                    UserInfo(
                        Logo("", 12f, 12f, 534f, 7f),
                        Text(
                            Line(null, 8f, 548f, 7f, Font.EXO_BOLD),
                            Line("UPI ID", 5f, 547f, 16f, Font.EXO_BOLD)
                        ),
                        UserInfoType.UPI
                    )
                ),
                InfoBarType.TYPE3
            ),
            InfoBar("",637.49f,26.5f,infoList,InfoBarType.TYPE4),
            InfoBar("",637.49f,26.5f,infoList,InfoBarType.TYPE5),
            InfoBar("",637.49f,26.5f,infoList,InfoBarType.TYPE6)
        )

    val listOfInfoBarBanner: List<InfoBarBanner>
        get() {
            fun getImage(type: InfoBarType) = when (type) {
                InfoBarType.TYPE1 -> R.drawable.infobar_widget_1
                InfoBarType.TYPE2 -> R.drawable.infobar_widget_2
                InfoBarType.TYPE3 -> R.drawable.infobar_widget_3
                InfoBarType.TYPE4 -> R.drawable.infobar_widget_4
                InfoBarType.TYPE5 -> R.drawable.infobar_widget_5
                InfoBarType.TYPE6 -> R.drawable.infobar_widget_6
            }

            val list = mutableListOf<InfoBarBanner>()
            listOfInfoBar.forEach {
                list.add(InfoBarBanner(getImage(it.type), it))
            }
            return list
        }

    val infoList = listOf(
        UserInfo(
            Logo("", 12f, 12f, 25f, 8f),
            Text(
                Line(null, 8f, 41f, 7f, Font.EXO_BOLD),
                Line("PAYTM/GPAY", 5f, 41f, 16f, Font.EXO_BOLD)
            ),
            UserInfoType.PAYMENT
        ),
        UserInfo(
            Logo("", 12f, 12f, 118f, 4f),
            Text(Line(null, 8f, 132f, 5f, Font.EXO_BOLD)),
            UserInfoType.FACEBOOK
        ),
        UserInfo(
            Logo("", 12f, 12f, 269f, 5f),
            Text(Line(null, 8f, 283f, 5f, Font.EXO_BOLD)),
            UserInfoType.TWITTER
        ),
        UserInfo(
            Logo("", 12f, 12f, 386f, 5f),
            Text(Line(null, 8f, 400f, 5f, Font.EXO_BOLD)),
            UserInfoType.INSTAGRAM
        ),
        UserInfo(
            Logo("", 12f, 12f, 534f, 7f),
            Text(
                Line(null, 8f, 548f, 7f, Font.EXO_BOLD),
                Line("UPI ID", 5f, 547f, 16f, Font.EXO_BOLD)
            ),
            UserInfoType.UPI
        )
    )

}