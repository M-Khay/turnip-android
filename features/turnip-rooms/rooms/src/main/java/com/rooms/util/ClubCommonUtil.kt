package com.rooms.util

import android.content.Context
import android.os.Build
import android.text.Html
import android.widget.TextView
import androidx.core.text.HtmlCompat
import com.example.rooms_ui.R
import com.rooms.network.data.zap.ZapDetails
import gg.turnip.auth.util.AuthPrefsUtil

object ClubCommonUtil {

    fun hasDeleteZapPermission(permissions: List<String>?): Boolean {
        if (permissions.isNullOrEmpty()) return false
        return permissions.firstOrNull { it == "deleteAnyZap_club" } != null    }

    fun setZapDisplayName(zapDetails: ZapDetails, context: Context, textView: TextView){
        val myProfileId : String= AuthPrefsUtil.getPrimaryClubId();
        val text : String = if (zapDetails.anonymous == true ) {
            if (myProfileId == zapDetails.profileId) {
                context.getString(R.string.you_zapped_anonymously)
            } else if(zapDetails.taggedProfiles?.firstOrNull{it.profileId == myProfileId} != null)  {
                context.getString(R.string.x_zapped_you,zapDetails.userUsername)
            }else {
                context.getString(R.string.zapped_anonymously,zapDetails.userUsername)
            }
        } else {
            context.getString(R.string.zapped,zapDetails.userUsername )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            textView.text = Html.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY)
        } else {
            textView.text = Html.fromHtml(text)
        }
    }

    fun setZapDisplayNameWithZappedText(
        zapDetails: ZapDetails,
        context: Context,
        textView: TextView,
        zappedtv: TextView
    ){
        val myProfileId : String= AuthPrefsUtil.getPrimaryClubId();
        val text : String = if (zapDetails.anonymous == true ) {
            if (myProfileId == zapDetails.profileId) {
                context.getString(R.string.you_zapped_anonymously)
            } else if(zapDetails.taggedProfiles?.firstOrNull{it.profileId == myProfileId} != null)  {
                context.getString(R.string.x_zapped_you,zapDetails.userUsername)
            }else {
                context.getString(R.string.zapped_anonymously,zapDetails.userUsername)
            }
        } else {
            context.getString(R.string.zapped_past_verb,zapDetails.userUsername,zapDetails.pastVerb )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            textView.text = Html.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY)
        } else {
            textView.text = Html.fromHtml(text)
        }
    }

    fun setZapDisplayNameZapBack(zapDetails: ZapDetails, context: Context, textView: TextView){
        val myProfileId : String= AuthPrefsUtil.getPrimaryClubId();
        val text : String = if (zapDetails.anonymous == true ) {
            if (myProfileId == zapDetails.profileId) {
                "<b>You</b> ${zapDetails.pastVerb}"
            }else {
                "<b>${zapDetails.userUsername}</b> ${zapDetails.pastVerb}"
            }
        } else {
            "${zapDetails.userUsername} ${zapDetails.pastVerb}"
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            textView.text = Html.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY)
        } else {
            textView.text = Html.fromHtml(text)
        }
    }

    fun setZappedUserDisplayName(zapDetails: ZapDetails, context: Context, textView: TextView){
        val text : String = if (zapDetails.anonymous == true ) {
            if (AuthPrefsUtil.getPrimaryClubId() == zapDetails.profileId) {
                "You"
            } else {
                "Someone"
            }
        } else {
            zapDetails.userUsername
        }
        textView.text = text
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//            textView.text = Html.fromHtml(text, HtmlCompat.FROM_HTML_MODE_LEGACY)
//        } else {
//            textView.text = Html.fromHtml(text)
//        }
    }


}