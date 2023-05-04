package gg.turnip.android.network.data

data class AddBestiesRequest(val contacts:List<String>)

data class BestiesContact(val name:String?,val phoneNumber:String?, val photoThumbnailUrl:String?, val index:Int, var isAddedAsBestie: Boolean)
