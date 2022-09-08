package com.rooms.network.data.zap2;

import androidx.annotation.Keep;

import java.util.HashMap;

@Keep
public class ZapDetails {
    public String _id;
    public Boolean deleted;
    public String contentType;
    public String clubId;
    public String fileUrl;
    public String fileThumbnailUrl;
    public Integer zapBackCount;
    public String type;
    public String userProfilePic;
    public String userUsername;
    public String userId;
    public String createdAt;
    public String updatedAt;
    public Long timestamp;
    public HashMap<String, Integer> zapAllReactions;
    public UserZapReaction userReaction;
}


