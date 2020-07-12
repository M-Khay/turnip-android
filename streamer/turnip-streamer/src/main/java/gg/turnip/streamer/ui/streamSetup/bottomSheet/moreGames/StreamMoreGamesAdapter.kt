package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamInstalledApp
import kotlinx.android.synthetic.main.more_games_item.view.*

class StreamMoreGamesAdapter(
    private val games: List<StreamInstalledApp>,
    private val context: Context,
    private val gameSelected: (app: StreamInstalledApp) -> Unit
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
        Glide.with(context).load(games[position].icon).centerCrop()
            .into(holder.ivGame)
        holder.itemView.setOnClickListener {
            gameSelected(games[position])
        }

        holder.tvGameName.text = games[position].name

    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGame = itemView.ivGame!!
        val tvGameName = itemView.tvGameName!!
    }


}