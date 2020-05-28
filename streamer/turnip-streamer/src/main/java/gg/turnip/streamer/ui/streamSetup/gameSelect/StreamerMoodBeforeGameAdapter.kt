package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.mood_item.view.*

class StreamerMoodBeforeGameAdapter(
    private val moods: ArrayList<Moods>,
    private val context: Context
) : RecyclerView.Adapter<StreamerMoodBeforeGameAdapter.DataObjectHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.mood_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return moods.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        holder.tvMood.text = moods[position].emoji + " " + moods[position].text
    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMood = itemView.tvMood!!
    }
}