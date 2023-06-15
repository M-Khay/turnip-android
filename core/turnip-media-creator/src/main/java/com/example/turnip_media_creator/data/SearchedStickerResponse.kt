package com.example.turnip_media_creator.data

import androidx.annotation.Keep

@Keep
data class SearchedStickerResponse(val data : SearchedStickerList)

@Keep
data class SearchedStickerList(val stickers: List<SearchedStickerBody>)

@Keep
data class SearchedStickerBody(val _id:String, val name:String, val tag:String, val url:String, val score:String, val keywords:List<SearchedStickerKeywords>)

@Keep
data class SearchedStickerKeywords(val text:String)
