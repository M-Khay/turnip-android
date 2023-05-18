package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import gg.turnip.android.R
import gg.turnip.android.databinding.ItemBestieBubbleBinding
import gg.turnip.android.network.data.BestiesContact
import kotlinx.android.synthetic.main.add_bestie_list_row_item.view.*
import com.amulyakhare.textdrawable.TextDrawable
import gg.turnip.android.util.Util.chooseRandomColor


class BestiesBubbleAdapter(
    val context: Context,
    private var contactList: MutableList<BestiesContact>,
    private val listener: AddBestieListAdapter.OnItemClickListener<BestiesContact>
) : RecyclerView.Adapter<BestieBubbleViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BestieBubbleViewHolder {
        val binding = ItemBestieBubbleBinding.inflate(LayoutInflater.from(parent.context))
        return BestieBubbleViewHolder(binding, listener)
    }

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: BestieBubbleViewHolder, position: Int) {
        holder.onBind(contactList[position],context)
    }

    fun addItem(bestiesContact: BestiesContact) {
        val index = contactList.indexOfFirst { it.phoneNumber == bestiesContact.phoneNumber }
        if (index > -1) {
            //TODO
        }
        contactList.add(bestiesContact)
        notifyItemInserted(contactList.size-1)
    }

    fun removeItem(bestiesContact: BestiesContact) {
        val index = contactList.indexOfFirst { it.phoneNumber == bestiesContact.phoneNumber }
        if (index > -1) {
            contactList.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}

class BestieBubbleViewHolder(
    val binding: ItemBestieBubbleBinding,
    val listener: AddBestieListAdapter.OnItemClickListener<BestiesContact>
) : RecyclerView.ViewHolder(binding.root) {

    fun onBind(bestiesContact: BestiesContact, context: Context) {
        if (bestiesContact.photoThumbnailUrl.isNullOrEmpty() || bestiesContact.photoThumbnailUrl.equals("null")) {
            val font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.resources.getFont(R.font.sans_heavy)
            } else {
                Typeface.SANS_SERIF
            }
            val drawable: TextDrawable = TextDrawable.builder()
                .beginConfig()
                .textColor(context.resources.getColor(R.color.white))
                .useFont(font)
                .textColor(Color.WHITE)
                .fontSize(68) /* size in px */
                .withBorder(4)
                .toUpperCase()
                .endConfig()
                .buildRound(
                    bestiesContact.name?.first().toString(),
                    chooseRandomColor(context, bestiesContact.name)
                )
            binding.profileIcon.setImageDrawable(drawable)
        } else {
            Glide.with(context).load(bestiesContact.photoThumbnailUrl).transform(CircleCrop()).into(binding.profileIcon)
        }
        binding.nameValue.text = bestiesContact.name
        binding.closeIcon.setOnClickListener {
            listener.onItemClick(it,0,bestiesContact)
        }
    }


}