package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;

import java.util.ArrayList;

@Keep
public class ZapBackDetails extends ZapDetails {
    public ArrayList<ZapDetails> parents;
//   @Nullable
//   public ZapDetails parentZapDetails;
    public String parentZapId;
}
