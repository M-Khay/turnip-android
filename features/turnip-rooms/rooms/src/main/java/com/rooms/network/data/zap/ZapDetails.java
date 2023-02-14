package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;

@Keep
public class ZapDetails extends BaseZapDetails {
    public String fileUrl;
    public String fileThumbnailUrl;
    @Nullable public Integer zapBackCount;
    public String userId;
    public String profileId;
    public String createdAt;
    public String updatedAt;
    public Long timestamp;
    public String state;
    @Nullable public ZapReactions reactions;
    public String dominantColor;
    public String dominantDarkColor;
    public String baseGradientColor;
    @Nullable public ZapDetails parentZapDetails;
}


