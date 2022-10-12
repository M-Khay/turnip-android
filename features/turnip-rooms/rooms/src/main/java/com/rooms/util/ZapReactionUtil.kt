package com.rooms.util

import com.example.rooms_ui.R
import com.rooms.network.data.zap.ZapReactionInfo

object ZapReactionUtil {
     val ZapReactionMap = hashMapOf<String, ZapReactionInfo>(
        "turnip_iss_vibe" to ZapReactionInfo(
            "turnip_iss_vibe",
            R.drawable.ic_zap_reaction_issa_vibe,
            R.raw.zap_reaction_issa_vibe
        ),
        "turnip_psyched" to ZapReactionInfo(
            "turnip_psyched",
            R.drawable.ic_zap_reaction_psyched,
            R.raw.zap_reaction_psyched_sticker
        ),
        "turnip_yikes" to ZapReactionInfo(
            "turnip_yikes",
            R.drawable.ic_zap_reaction_yikes,
            R.raw.zap_reaction_yikes
        ),
        "turnip_lol" to ZapReactionInfo(
            "turnip_lol",
            R.drawable.ic_zap_reaction_lol,
            R.raw.zap_reaction_lol
        ),
        "turnip_mind_blow" to ZapReactionInfo(
            "turnip_mind_blow",
            R.drawable.ic_zap_reaction_mind_blow,
            R.raw.zap_reaction_mind_blown
        ),
        "turnip_noice" to ZapReactionInfo(
            "turnip_noice",
            R.drawable.ic_zap_reaction_noice,
            R.raw.zap_reaction_noice
        ),
        "turnip_wish_i_was_there" to ZapReactionInfo(
            "turnip_wish_i_was_there",
            R.drawable.ic_zap_reaction_wish_i_was_there,
            R.raw.zap_reaction_wish_i_was_there
        ),
        "turnip_woohoo" to ZapReactionInfo(
            "turnip_woohoo",
            R.drawable.ic_zap_reaction_woohoo,
            R.raw.zap_reaction_woohoo
        ),
        )
}