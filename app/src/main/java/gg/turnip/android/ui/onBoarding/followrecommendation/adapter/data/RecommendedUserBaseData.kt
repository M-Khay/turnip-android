package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data

open class RecommendedUserBaseData()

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

data class ShowMoreUserData(
    val username: String,
    val subText: String,
    val moreUserThumbnailUrl1: String,
    val moreUserThumbnailUrl2: String,
    val moreUserThumbnailUrl3: String,
     val isSelected: Boolean = false
) : RecommendedUserBaseData()


data class UpdatedUserData(var selectedUser: FollowUserData?,val  allSelectedUsers:MutableList<FollowUserData>)