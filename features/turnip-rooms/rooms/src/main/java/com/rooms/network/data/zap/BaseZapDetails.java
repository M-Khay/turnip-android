package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

@Keep
public class BaseZapDetails {
    public String _id;
    public Boolean deleted;
    public String profileId;
    public String contentType;
    public String userProfilePic;
    public String userUsername;
    public String type;
    @Nullable public Boolean anonymous;
    @NonNull public Boolean viewable=false;
    @Nullable public Metadata metadata;
}
