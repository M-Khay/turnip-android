package com.rooms.util

import com.example.rooms_ui.R
import gg.turnip.chat.ui.data.ZapReactionInfo

//object ZapReactionUtil {
//     val ZapReactionMap = hashMapOf<String,ZapReactionInfo>(
//        ":turnip_heart" to ZapReactionInfo(":turnip_lit:", R.drawable.ic_zap_icon_active,R.raw.tp_demo_animation),
//        ":turnip_party:" to ZapReactionInfo("turnip_party:",R.drawable.ic_zap_icon_inactive,R.raw.tp_demo_animation)
//    )
//}

object ZapReactionUtil {
     val ZapReactionMap = hashMapOf<String, ZapReactionInfo>(
        "turnip_iss_vibe" to ZapReactionInfo(
            "turnip_iss_vibe",
            R.drawable.ic_zap_reaction_issa_vibe,
            R.raw.zap_reaction_iss_vibe
        ),
        "turnip_psyched" to ZapReactionInfo(
            "turnip_psyched",
            R.drawable.ic_zap_reaction_psyched,
            R.raw.zap_reaction_psyched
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
            R.raw.zap_reaction_mind_blow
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