package com.example.turnip_media_creator.data

import androidx.annotation.Keep

@Keep
data class CategoryCoverDetails(val coverId: String,
                                val score: Long,
                                val name: String,
                                val url: String,
                                val thumbnailUrl: String,
                                val imageRequired: Boolean,
                                val textCover: Boolean,
                                val pastVerb: String,
                                val presentVerb: String,
                                val minimumImageCount: Long,
                                val aiCover: Boolean,
                                val visible: Boolean,
                                val pro: Boolean,
                                val caption: String,
                                val coverType: String,
                                val anonymous: Boolean,
                                val minimumTagCount: Long,
                                val aiProperties: AiProperties,)
