package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.rooms.network.data.zap.ZapDetails
import java.util.ArrayList

@Keep
class ZapBackDetails : ZapDetails() {
    var parents: ArrayList<ZapDetails>? = null
    var parentZapId: String? = null
    var chainLength: Int? = null
}