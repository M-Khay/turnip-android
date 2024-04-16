package com.example.turnip_media_creator.data

import androidx.annotation.Keep


@Keep
data class CoverListForCategoryResponse(val data:CoverListForCategoryBody)


@Keep
data class CoverListForCategoryBody( val categoryId: String,
                                     val classId: String,
                                     val backgroundUrl:String ="",
                                     val name: String,
                                     val displayName: String,
                                     val score: Long,
                                     val carouselLength: Long,
                                     val width: Double,
                                     val coverList: List<CategoryCoverDetails>,
                                     val nextToken:String)


