package com.rooms.network.data.zap

import androidx.annotation.Keep

@Keep
data class ZapImageMetadata(val operations:List<Operations>)

@Keep
data class Operations(val options:Options1)

@Keep
data class Options1(val sprites:List<Sprites>)

@Keep
data class Sprites(val options: Options2 )

@Keep
data class Options2(val alpha:Int,val endTime:Double,val identifier:String)

