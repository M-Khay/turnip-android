package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.games_item.view.*

class StreamerTeamOptionsAdapter(
    private val streamerGamesList: List<StreamerGamesListResponse>,
    private val context: Context
) : RecyclerView.Adapter<StreamerTeamOptionsAdapter.DataObjectHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.games_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return streamerGamesList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        holder.tvGameName.text = streamerGamesList[position].name
        Glide.with(context).load(streamerGamesList[position].img_url).centerCrop().into(holder.ivGameImage)
    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGameName = itemView.tvGameName!!
        val ivGameImage = itemView.ivGameImg !!
    }
}