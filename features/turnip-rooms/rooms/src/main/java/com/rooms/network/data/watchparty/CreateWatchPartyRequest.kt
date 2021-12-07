package com.rooms.network.data.watchparty

import android.icu.text.CaseMap
import androidx.annotation.Keep

@Keep
data class CreateWatchPartyRequest(val url : String, val title: String)