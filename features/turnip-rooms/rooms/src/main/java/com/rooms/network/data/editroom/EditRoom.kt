package com.rooms.network.data.editroom

data class EditAudioLobbySettingsRequest(val data : EditAudioLobbySettings)

data class EditAudioLobbySettings(val type: String,val hasAudience: Boolean)