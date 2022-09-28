package com.rooms.network.data.zap2;

import androidx.annotation.Keep;

import java.util.List;

@Keep
public class ZapReactions {
    public int count;
    public List<TopZapReactions> topReactions;
    public UserZapReaction userReaction;

    @Keep
    public class UserZapReaction{
        public String _id;
        public String userId;
        public String profilePic;
        public String reactionId;
        public String updatedAt;
        public String username;
    }



}

