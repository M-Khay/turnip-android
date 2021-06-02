package com.rooms.network.data.editroom

import androidx.annotation.Keep

@Keep
data class EditAudioLobbySettingsRequest(val data : EditAudioLobbySettings)

@Keep
data class EditAudioLobbySettings(val type: String,val hasAudience: Boolean)