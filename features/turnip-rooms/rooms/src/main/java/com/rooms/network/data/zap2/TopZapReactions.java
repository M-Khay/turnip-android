package com.rooms.network.data.zap2;

import androidx.annotation.Keep;

@Keep
public class TopZapReactions{
    public String _id;
    public String userId;
    public String profilePic;
    public String reactionId;
    public String updatedAt;
    public String username;
    public TopZapReactions(String reactionId){
        this.reactionId = reactionId;
    }
}