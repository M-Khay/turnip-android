package com.example.turnip_media_creator.data

import androidx.annotation.Keep

@Keep
data class CategoryListForCoverClassResponse(val data :CategoryListForCoverClassBody)

@Keep
data class CategoryListForCoverClassBody(val categoryList:MutableList<CoverListForCategoryBody>,val nextToken:String?)

