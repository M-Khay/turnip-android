package com.rooms.network.data.zap2;

import androidx.annotation.Keep;

@Keep
public class ZapBackDetails extends ZapDetails {
    public ZapDetails parentZapDetails;
    public String parentZapId;
}
