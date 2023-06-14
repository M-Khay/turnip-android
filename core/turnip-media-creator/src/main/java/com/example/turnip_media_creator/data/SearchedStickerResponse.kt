package com.example.turnip_media_creator.data

data class SearchedStickerResponse(val data : SearchedStickerList)

data class SearchedStickerList(val stickers: List<SearchedStickerBody>)

data class SearchedStickerBody(val _id:String, val name:String, val tag:String, val url:String, val score:String, val keywords:List<SearchedStickerKeywords>)

data class SearchedStickerKeywords(val text:String)
