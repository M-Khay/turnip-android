package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;

@Keep
public class BaseZapDetails {
    public String _id;
    public Boolean deleted;
    public String profileId;
    public String contentType;
    public String userProfilePic;
    public String userUsername;
    public String type;
    @NonNull public Boolean viewable=false;
}
