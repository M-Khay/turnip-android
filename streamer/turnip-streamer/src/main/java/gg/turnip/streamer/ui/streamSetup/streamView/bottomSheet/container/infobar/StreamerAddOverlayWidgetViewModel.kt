package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import android.app.Application
import android.content.Context
import android.graphics.ImageDecoder
import android.graphics.Movie
import android.graphics.drawable.AnimatedImageDrawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toFile
import androidx.core.net.toUri
import androidx.lifecycle.*
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.db.CustomBanner
import gg.turnip.streamer.infobar.InfoBarModel
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlRequestBody
import gg.turnip.streamer.network.data.overlay.GetOverlayUrlResponse
import gg.turnip.streamer.network.remote.*
import gg.turnip.streamer.ui.streamSetup.streamView.*
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ImageUtil
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import android.webkit.MimeTypeMap


import android.content.ContentResolver




class StreamerAddOverlayWidgetViewModel(private val context: Application) : AndroidViewModel(context) {

    private val listOfInfoBar: List<InfoBar>
        get() = listOf(
            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE7),
            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE8),
            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE9),
            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE10),

            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE4),
            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE5),
            InfoBar("", 637.49f, 26.5f, infoList, InfoBarType.TYPE6),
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
                )
        )

    val listOfOverlay: List<OverlayType>
        get() {
            val list = mutableListOf<OverlayType>()
            // To save/retrieve multiple custom banner, use Database.
            // val savedCustomBanner = StreamerDatabaseClient.instance.customBannerDao().getCustomBannerList()
            val savedCustomBanner = Prefs.getString(Constants.CUSTOM_BANNER_URI)
            if (savedCustomBanner == "" )
                list.add(OverlayType(OverlayBannerType.ADD_NEW_OVERLAY, null))
            else list.add(OverlayType(OverlayBannerType.CUSTOM_BANNER, CustomBanner(savedCustomBanner)))
            listOfInfoBarBanner.forEach {
                list.add(OverlayType(OverlayBannerType.INFO_BAR_BANNER, it))
            }
            return list
        }

    private val listOfInfoBarBanner: List<InfoBarBanner>
        get() {
            fun getImage(type: InfoBarType) = when (type) {
                InfoBarType.TYPE1 -> R.drawable.infobar_widget_1
                InfoBarType.TYPE2 -> R.drawable.infobar_widget_2
                InfoBarType.TYPE3 -> R.drawable.infobar_widget_3
                InfoBarType.TYPE4 -> R.drawable.infobar_widget_4
                InfoBarType.TYPE5 -> R.drawable.infobar_widget_5
                InfoBarType.TYPE6 -> R.drawable.infobar_widget_6
                InfoBarType.TYPE7 -> R.drawable.infobar_widget_7
                InfoBarType.TYPE8 -> R.drawable.infobar_widget_8
                InfoBarType.TYPE9 -> R.drawable.infobar_widget_9
                InfoBarType.TYPE10 -> R.drawable.infobar_widget_10
            }

            val list = mutableListOf<InfoBarBanner>()
            // 1. if user already have selected any custom overlay, add it to the list.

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

    fun saveCustomBanner(uri: Uri,context : Context) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } else {
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            val inforBarModel = InfoBarModel(ApiClient(context),context)
            val file = inforBarModel.writeOverlayToDisc(bitmap)
            Prefs.putString(Constants.CUSTOM_BANNER_URI, uri.toString())
            Prefs.putBoolean(Constants.IS_CUSTOM_BANNER_URI_GIF,isGifResource(uri, context))

        }catch (e: Exception) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)?.logException(e)
            gg.turnip.streamer.utils.Log.d("Exception while reading image", e.message!!)
        }

    }

    fun isGifResource(uri: Uri, context: Context): Boolean {
        var mimeType: String? = null
        mimeType = if (ContentResolver.SCHEME_CONTENT == uri.scheme) {
            val cr: ContentResolver = context.contentResolver
            cr.getType(uri)
        } else {
            val fileExtension = MimeTypeMap.getFileExtensionFromUrl(
                uri
                    .toString()
            )
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                fileExtension.toLowerCase()
            )
        }
        return mimeType == "image/gif"
    }

}