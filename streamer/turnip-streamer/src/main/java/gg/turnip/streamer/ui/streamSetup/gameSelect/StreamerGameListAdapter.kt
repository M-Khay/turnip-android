package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
    private val supportFragmentManager: FragmentManager
) : RecyclerView.Adapter<StreamerGameListAdapter.DataObjectHolder>() {
    private var checkedPosition = 0

    private var mListener: GameListener? = null

    interface GameListener {
        fun onClick(game: Games?)
        fun onGameNotInstalled(game: Games?)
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
        Glide.with(context).load(streamerGamesList[position].showcaseImageUrl).centerCrop()
            .placeholder(R.drawable.ed_bg)
            .into(holder.ivGameImage)

        if (checkedPosition == -1) {
            holder.ivGameImage.alpha = 1f
        } else {
            if (checkedPosition == position) {
                holder.ivGameImage.alpha = 0.5f
            } else {
                holder.ivGameImage.alpha = 1f
            }
        }

        holder.itemView.setOnClickListener {
            if (InstalledAppInfo.isAppAlreadyInstalled(
                    context,
                    streamerGamesList[position].packageName
                )
            ) {
                holder.ivGameImage.alpha = 0.5f
                if (checkedPosition != position) {
                    notifyItemChanged(checkedPosition)
                    checkedPosition = position
                }
                mListener?.onClick(streamerGamesList[position])
            } else {
                //Game is not installed, ask for install it from playstore

                mListener?.onGameNotInstalled(streamerGamesList[position])
                val dialog =
                    StreamGameInstallDialog()
                dialog.show(supportFragmentManager, dialog.tag)
            }

        }


    }


    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvGameName = itemView.tvGameName!!
        val ivGameImage = itemView.ivGameImg!!
    }
}