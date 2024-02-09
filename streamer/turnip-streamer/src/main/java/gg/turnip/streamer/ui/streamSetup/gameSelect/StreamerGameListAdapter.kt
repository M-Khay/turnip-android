package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.ui.SelectableRoundedImageView

class StreamerGameListAdapter(
    private val streamerGamesList: List<Games>,
    private val context: Context,
    private val positionToSelect: Int
) : RecyclerView.Adapter<StreamerGameListAdapter.DataObjectHolder>() {
    //-1 for not to select any game by default
    private var checkedPosition = positionToSelect
    fun unCheckGames() {
        checkedPosition = -1
    }

    private var mListener: GameListener? = null

    interface GameListener {
        fun onClick(game: Games)
    }

    fun setListener(listener: GameListener) {
        mListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.games_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return streamerGamesList.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {

        holder.tvGameName.text = streamerGamesList[position].title
        Glide.with(context).load(streamerGamesList[position].showcaseImageUrl)
            .centerCrop()
            .placeholder(R.drawable.background_rounded_corners_gray_black_12dp)
            .into(holder.ivGameImage)

        if (checkedPosition == -1) {
            holder.ivGameImage.alpha = 1f
            holder.ivGameImage.setBorderWidthDP(0f)
            holder.ivCheckbox.visibility = View.GONE

        } else {
            if (checkedPosition == position) {
                holder.ivGameImage.alpha = 0.8f
                holder.ivGameImage.setBorderWidthDP(2F)
                holder.ivGameImage.borderColor = Color.WHITE
                holder.ivCheckbox.visibility = View.VISIBLE
                mListener?.onClick(streamerGamesList[position])
            } else {
                holder.ivGameImage.alpha = 1f
                holder.ivGameImage.setBorderWidthDP(0f)
                holder.ivCheckbox.visibility = View.GONE
            }
        }

        holder.itemView.setOnClickListener {
            if (checkedPosition != position) {
                notifyItemChanged(checkedPosition)
                checkedPosition = position
                notifyItemChanged(checkedPosition)
                //mListener?.onClick(streamerGamesList[position])
                AnalyticsApiImpl.track(context,Constants.TRACK_SELECT_GAME, Property(Constants.GAME, streamerGamesList[position].title!!))
            }
        }
    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGameName = itemView.findViewById<TextView>(R.id.tvGameName)
        var ivGameImage = itemView.findViewById<SelectableRoundedImageView>(R.id.ivGameImg)
        var ivCheckbox = itemView.findViewById<ImageView>(R.id.ivCheckbox)

    }
}