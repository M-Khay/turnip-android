package gg.turnip.android.network.data

import androidx.annotation.Keep


@Keep
data class SyncUserContactRequest(val contacts:List<TurnipContacts>)


@Keep
data class TurnipContacts(val name: String, val phoneNumber: String,val favourite:Boolean=false,val profilePhotoExists : Boolean)
