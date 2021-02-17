package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.graphics.drawable.Drawable
import androidx.annotation.Keep

@Keep
data class GameSetupStreamOptionsResponse(
    val data: Data
)

@Keep
data class Data(
    val type: String,
    val moods: ArrayList<Moods>,
    val teamOptions: ArrayList<String>,
    val languages: ArrayList<String>,
    val games: ArrayList<Games>,
    val languages_with_locale: List<Languages>
)

@Keep
data class Moods(
    val emoji: String,
    val text: String
)

@Keep
data class Games(
    val position: Int? = null,
    val title: String? = null,
    val iconUrl: String? = null,
    val showcaseImageUrl: String? = null,
    val packageName: String? = null,
    val gameplayImageUrl: String?= null,
    val drawableImage: Drawable?= null
)

@Keep
data class Languages(val language : String, val locale : String, var select :Boolean?)