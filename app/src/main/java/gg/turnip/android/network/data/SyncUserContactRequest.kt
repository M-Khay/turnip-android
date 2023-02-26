package gg.turnip.android.network.data


data class SyncUserContactRequest(val contacts:List<TurnipContacts>)

data class TurnipContacts(val name: String, val phoneNumber: String,val favourite:Boolean=false)
