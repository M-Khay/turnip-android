package com.turnip.rooms_api.listener

interface RoomAPIListener  {
    fun onChannelJoinSuccess(metadata : String)
    fun onLeaveChannel(elapsed: Int, leftChannel: String?)
    fun onUserOffline(uId : Int,reason : String)
    fun onUserJoined(uId : Int, elapsed: Int)
    fun onAudioSpeakerStateChanged()
    fun onUserMuteStateChanged(uid: Int, state: Int)
    fun onSpeakerInfoChanged()
    fun onUserRoleChanged()
    fun onProminentSpeakerChanged(uId: Int,  volume : Int)
    fun onUserAudioOutputVolumeChanged()
}