package gg.turnip.streamer.network.remote

data class ErrorResponse(
    val errors: List<Error>
)

data class Error(
    val detail: String,
    val title: String
)