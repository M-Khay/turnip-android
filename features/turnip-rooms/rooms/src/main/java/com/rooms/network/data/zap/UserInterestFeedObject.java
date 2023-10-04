package com.rooms.network.data.zap;

import androidx.annotation.Keep;

import com.rooms.network.data.zap.BaseFeedObject;

import java.util.List;

@Keep
public class UserInterestFeedObject extends BaseFeedObject {
    public AllTopicsList data;
    public Boolean hasCompletedSelectingInterest = false;
}

