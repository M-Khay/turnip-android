package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;

@Keep
public class ZapDetails {
    public String _id;
    public Boolean deleted;
    public String contentType;
    public String profileId;
    public String fileUrl;
    public String fileThumbnailUrl;
    @Nullable public Integer zapBackCount;
    public String type;
    public String userProfilePic;
    public String userUsername;
    public String userId;
    public String createdAt;
    public String updatedAt;
    public Long timestamp;
    public String state;
    @Nullable public ZapReactions reactions;
}


