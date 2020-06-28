package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamGameInstallDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames.StreamMoreGamesDialog
import gg.turnip.streamer.utils.InstalledAppInfo
import kotlinx.android.synthetic.main.games_item.view.*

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
            .placeholder(R.drawable.ed_bg)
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
            }
        }
    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGameName = itemView.tvGameName!!
        var ivGameImage = itemView.ivGameImg!!
        var ivCheckbox = itemView.ivCheckbox!!

    }
}