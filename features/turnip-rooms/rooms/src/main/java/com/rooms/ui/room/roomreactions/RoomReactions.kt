package com.rooms.ui.room.roomreactions

import com.example.rooms_ui.R


enum class RoomReactions(val reaction : String) {
    LOVE("LOVE"),
    POOP("POOP"),
    LAUGH("LAUGH"),
    HUNDRED("HUNDRED"),
    CLAPS("CLAPS"),
    HAND_DOWN("HAND_DOWN"),
    NONE("CLOSE")
}

public fun getInteractionDrawable(reaction : String) : Int{
    return when(reaction) {
        RoomReactions.POOP.reaction -> {
            R.drawable.ic_emoji_poop
        }
        RoomReactions.LOVE.reaction -> {
            R.drawable.ic_emoji_love
        }
        RoomReactions.LAUGH.reaction -> {
            R.drawable.ic_emoji_laugh
        }
        RoomReactions.CLAPS.reaction -> {
            R.drawable.ic_emoji_clap
        }
        RoomReactions.HUNDRED.reaction -> {
            R.drawable.ic_emoji_100
        }
        RoomReactions.HAND_DOWN.reaction -> {
            R.drawable.ic_emoji_up_hand
        }
        RoomReactions.NONE.reaction -> {
            0
        }
        else -> 0
    }
}