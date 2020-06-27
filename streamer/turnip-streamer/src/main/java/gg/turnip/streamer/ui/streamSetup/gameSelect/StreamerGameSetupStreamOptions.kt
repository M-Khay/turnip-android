package gg.turnip.streamer.ui.streamSetup.gameSelect

data class GameSetupStreamOptionsResponse(
    val data: Data
)

data class Data(
    val type: String,
    val moods: ArrayList<Moods>,
    val teamOptions: ArrayList<String>,
    val languages: ArrayList<String>,
    val games: ArrayList<Games>
)


data class Moods(
    val emoji: String,
    val text: String
)

data class Games(
    val position: Int,
    val title: String,
    val iconUrl: String,
    val showcaseImageUrl: String,
    val packageName: String,
    val gameplayImageUrl: String
)