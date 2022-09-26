package gg.turnip.chat.ui.util

import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.ZapReactionInfo


object ZapReactionUtil {
     val ZapReactionMap = hashMapOf<String, ZapReactionInfo>(
        "turnip_amazing" to ZapReactionInfo("turnip_amazing", R.drawable.ic_reaction_hype,R.raw.tp_demo_animation),
        "turnip_psyched" to ZapReactionInfo("turnip_psyched",R.drawable.ic_reaction_psyched,R.raw.tp_demo_animation),
        "turnip_hype" to ZapReactionInfo("turnip_hype", R.drawable.ic_reaction_hype,R.raw.tp_demo_animation),
        "turnip_love" to ZapReactionInfo("turnip_love",R.drawable.ic_reaction_psyched,R.raw.tp_demo_animation),
        "turnip_lit" to ZapReactionInfo("turnip_lit", R.drawable.ic_reaction_hype,R.raw.tp_demo_animation),
        "turnip_red" to ZapReactionInfo("turnip_red",R.drawable.ic_reaction_psyched,R.raw.tp_demo_animation),
        "turnip_op" to ZapReactionInfo("turnip_op", R.drawable.ic_reaction_hype,R.raw.tp_demo_animation),
        "turnip_five" to ZapReactionInfo("turnip_five",R.drawable.ic_reaction_psyched,R.raw.tp_demo_animation),
        "turnip_hello" to ZapReactionInfo("turnip_hello",R.drawable.ic_reaction_psyched,R.raw.tp_demo_animation),
        "turnip_turnip" to ZapReactionInfo("turnip_turnip",R.drawable.ic_reaction_psyched,R.raw.tp_demo_animation),
        )
}


