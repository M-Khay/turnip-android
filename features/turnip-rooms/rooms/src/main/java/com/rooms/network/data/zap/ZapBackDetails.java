package com.rooms.network.data.zap;

import androidx.annotation.Keep;

import java.util.ArrayList;

@Keep
public class ZapBackDetails extends ZapDetails {
    public ArrayList<ZapDetails> parents;
    public ZapDetails parentZapDetails;
    public String parentZapId;
}
