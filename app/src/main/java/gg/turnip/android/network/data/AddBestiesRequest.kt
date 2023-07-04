package gg.turnip.android.network.data

import androidx.annotation.Keep
import gg.turnip.android.ui.onBoarding.add_bestie.AddBestieListAdapter

@Keep
data class AddBestiesRequest(val besties:List<AddBestiesBody>)

@Keep
data class AddBestiesBody(val phoneNumber: String?, val name: String)
@Keep
data class BestiesContact(val name:String?,val phoneNumber:String?, val photoThumbnailUrl:String?, val index:Int, var isAddedAsBestie: Boolean,var type:AddBestieListAdapter.BestiesViewType)
