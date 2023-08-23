package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.reflect.Array;
import java.util.List;

@Keep
public class BaseZapDetails extends BaseFeedObject{
    public Boolean deleted;
    public String profileId;
    public String contentType;
    public String userProfilePic;
    public String userUsername;

    @Nullable
    public Boolean anonymous;
    @Nullable
    public Boolean guessable;
    @Nullable
    public Boolean guessedCorrectly;
    @NonNull
    public Boolean viewable = false;
    @Nullable
    public Metadata metadata;
    @Nullable
    public CTADetails ctaDetails;

    @Nullable
    public String subText;
    @Nullable
    public String basis;

    public enum ZapBasis {
        RECOMMENDED("recommended");

        public String value;

        private ZapBasis(String value) {
            this.value = value;
        }
    }
}
