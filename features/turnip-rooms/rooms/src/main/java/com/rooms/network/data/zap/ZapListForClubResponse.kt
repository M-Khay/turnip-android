package com.rooms.network.data.zap

import com.rooms.network.data.zap2.ZapDetails

data class ZapListForClubResponse(val data: AllZapsForClub)

data class AllZapsForClub(val zaps: List<ZapDetails>)
