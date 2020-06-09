package gg.turnip.streamer.ui.overlay.expanded.panel.effectsOverlay

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.effects_overlay_item.view.*

class EffectsOverlayAdapter(
    private val effects: List<EffectsOverlayModel>,
    private val context: Context
) : RecyclerView.Adapter<EffectsOverlayAdapter.DataObjectHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.effects_overlay_item, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return effects.size
    }

    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        Glide.with(context).load(effects[position].imgUrl).centerCrop()
            .into(holder.ivUser)
    }

    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUser = itemView.ivEffect!!
    }


}