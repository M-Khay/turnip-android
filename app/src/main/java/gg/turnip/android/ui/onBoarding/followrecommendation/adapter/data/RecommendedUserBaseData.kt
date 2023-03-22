package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data

import com.google.errorprone.annotations.Keep

@Keep
open class RecommendedUserBaseData()

@Keep
data class FollowUserData(
    val userId: String,
    val profileId: String,
    val username: String,
    val name: String,
    val thumbnailUrl: String,
    val subText: String,
    val stickerUrl: String?,
     var isSelected: Boolean = false
) : RecommendedUserBaseData()

@Keep
data class ShowMoreUserData(
    val username: String,
    val subText: String,
    val moreUserThumbnailUrl1: String,
    val moreUserThumbnailUrl2: String,
    val moreUserThumbnailUrl3: String,
     val isSelected: Boolean = false
) : RecommendedUserBaseData()

@Keep
data class UpdatedUserData(var selectedUser: FollowUserData?,val  allSelectedUsers:MutableList<FollowUserData>)