package com.rooms.network.data.zap2;

import androidx.annotation.Keep;

import java.util.ArrayList;
import java.util.List;

@Keep
public class ZapBackDetails extends ZapDetails {
    public ArrayList<ZapDetails> parents;
    public ZapDetails parentZapDetails;
    public String parentZapId;
}
