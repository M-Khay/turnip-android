package com.example.turnip_media_creator.network.data

import androidx.annotation.Keep

@Keep
data class ImageSearchResponse(val data : ImageSearchResult)

@Keep
data class ImageSearchResult(val nextOffset : Int,val totalImages : Int, val images : List<SearchImageItem>)

@Keep
data class SearchImageItem(val contentUrl : String, val thumbnailUrl : String, val imageId : String, val name : String, val encodingFormat : String,
val width : Int, val height : Int)