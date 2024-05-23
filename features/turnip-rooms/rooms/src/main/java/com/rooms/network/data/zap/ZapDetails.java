package com.rooms.network.data.zap;

import androidx.annotation.Keep;
import androidx.annotation.Nullable;

import com.example.turnip_media_creator.network.data.TaggedProfile;

import org.json.JSONObject;

import java.util.List;

@Keep
public class ZapDetails extends BaseZapDetails {
    public String fileUrl;
    public String fileThumbnailUrl;
    @Nullable public Integer zapBackCount;
    public String userId;
    public String createdAt;
    public String updatedAt;
    public Long timestamp;
    public String state;
    @Nullable public ZapReactions reactions;
    public String dominantColor;
    public String dominantDarkColor;
    @Nullable public String captionColor;
    @Nullable public String captionDarkColor;
    public String baseGradientColor;
    @Nullable public ZapDetails parentZapDetails;
    @Nullable public List<TaggedProfile> taggedProfiles;

    public int currentPosition = 0;

    @Nullable public Boolean keyZap;

    @Nullable public Boolean keyZappable;

    @Nullable public Boolean forceShareSheet;
    @Nullable public Boolean forceSaveZap ;
    public String chainId = "";

    @Nullable public String loadState;
}


