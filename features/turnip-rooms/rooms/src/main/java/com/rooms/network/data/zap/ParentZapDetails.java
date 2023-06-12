package com.rooms.network.data.zap;

import androidx.annotation.Keep;

import com.rooms.ui.zap.adapter.ZapType;

@Keep
public class ParentZapDetails extends ZapDetails {

    public ParentZapDetails copyZapBackDetailsIntoParentZapDetails(ZapBackDetails zapBackDetails) {
        this._id = zapBackDetails._id;
        this.deleted = zapBackDetails.deleted;
        this.contentType = zapBackDetails.contentType;
        this.profileId = zapBackDetails.profileId;
        this.fileUrl = zapBackDetails.fileUrl;
        this.fileThumbnailUrl = zapBackDetails.fileThumbnailUrl;
        this.zapBackCount = zapBackDetails.zapBackCount;
        this.userProfilePic = zapBackDetails.userProfilePic;
        this.userUsername = zapBackDetails.userUsername;
        this.userId = zapBackDetails.userId;
        this.createdAt = zapBackDetails.createdAt;
        this.updatedAt = zapBackDetails.updatedAt;
        this.timestamp = zapBackDetails.timestamp;
        this.reactions = zapBackDetails.reactions;
        this.dominantColor = zapBackDetails.dominantColor;
        this.dominantDarkColor = zapBackDetails.dominantDarkColor;
        this.baseGradientColor = zapBackDetails.baseGradientColor;
        this.viewable = zapBackDetails.viewable;
        this.metadata = zapBackDetails.metadata;
        this.anonymous = zapBackDetails.anonymous;
        this.type = ZapType.ORIGINAL.getType();
        this.guessable = zapBackDetails.guessable;
        this.ctaDetails = zapBackDetails.ctaDetails;
        this.guessedCorrectly = zapBackDetails.guessedCorrectly;

        return this;
    }

    public ParentZapDetails copyZapDetailsIntoParentZapDetails(ZapDetails zapDetails) {
        this._id = zapDetails._id;
        this.deleted = zapDetails.deleted;
        this.contentType = zapDetails.contentType;
        this.profileId = zapDetails.profileId;
        this.fileUrl = zapDetails.fileUrl;
        this.fileThumbnailUrl = zapDetails.fileThumbnailUrl;
        this.zapBackCount = zapDetails.zapBackCount;
        this.userProfilePic = zapDetails.userProfilePic;
        this.userUsername = zapDetails.userUsername;
        this.userId = zapDetails.userId;
        this.createdAt = zapDetails.createdAt;
        this.updatedAt = zapDetails.updatedAt;
        this.timestamp = zapDetails.timestamp;
        this.reactions = zapDetails.reactions;
        this.dominantColor = zapDetails.dominantColor;
        this.dominantDarkColor = zapDetails.dominantDarkColor;
        this.baseGradientColor = zapDetails.baseGradientColor;
        this.viewable = zapDetails.viewable;
        this.metadata = zapDetails.metadata;
        this.anonymous = zapDetails.anonymous;
        this.ctaDetails = zapDetails.ctaDetails;
        this.guessable = zapDetails.guessable;
        this.guessedCorrectly = zapDetails.guessedCorrectly;

        this.type = ZapType.ORIGINAL.getType();

        return this;


    }
}
