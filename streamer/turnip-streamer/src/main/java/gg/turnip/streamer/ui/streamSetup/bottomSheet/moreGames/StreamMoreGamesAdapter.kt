package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.utils.Constants
import java.util.Objects

class StreamMoreGamesAdapter(
    private val games: List<Games>,
    private val context: Context,
    private val alreadySelectedGame: Games?,
    private val gameSelected: (app: Games) -> Unit
) : RecyclerView.Adapter<StreamMoreGamesAdapter.DataObjectHolder>() {
    private var checkedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.more_games_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return games.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {

        Glide.with(context)
            .load(if (games[position].drawableImage != null) games[position].drawableImage else games[position].iconUrl)
            .centerCrop()
            .into(holder.ivGame)
        holder.itemView.setOnClickListener {
            holder.channelGameSelect.performClick()
        }

        holder.tvGameName.text = games[position].title
        holder.channelGameSelect.setOnClickListener {
            gameSelected(games[position])
            AnalyticsApiImpl.track(
                context,
                Constants.TRACK_SELECT_GAME_MORE_GAMES,
                Property(Constants.GAME, games[position].title!!)
            )
        }
        holder.channelGameSelect.isChecked = false

        if (alreadySelectedGame != null) if (Objects.equals(games[position], alreadySelectedGame)) {
            holder.channelGameSelect.isChecked = true
        }

    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGame = itemView.findViewById<ImageView>(R.id.ivGame)
        val tvGameName = itemView.findViewById<TextView>(R.id.tvGameName)
        val channelGameSelect = itemView.findViewById<RadioButton>(R.id.channelGameSelect)
    }


}