package gg.turnip.chat.ui.util

import gg.turnip.chat.ui.R

object EmojiConstant {
     val EMOJI_MAP= hashMapOf<String,Int>("U+1F49C" to R.drawable.ic_chat_reaction_like)

    fun getEmojiDrawable(emojiKey: String):Int{
        val emojiDrawable = EMOJI_MAP[emojiKey]
        if(emojiDrawable!=null){
            return emojiDrawable
        }
        return R.drawable.ic_chat_reaction_like
    }
}