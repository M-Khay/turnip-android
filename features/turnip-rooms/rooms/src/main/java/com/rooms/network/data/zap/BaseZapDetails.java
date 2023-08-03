package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.JsonObject;

import java.lang.reflect.Array;
import java.util.List;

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
    @Nullable public Boolean guessable;
    @Nullable public Boolean guessedCorrectly;
    @NonNull public Boolean viewable=false;
    @Nullable public Metadata metadata;
    @Nullable public CTADetails ctaDetails;

    @Nullable public String subText;

    @Nullable public JsonObject analytics;

}
