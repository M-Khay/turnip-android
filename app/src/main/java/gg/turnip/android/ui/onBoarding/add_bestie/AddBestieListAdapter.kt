package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.turnipstyle.adapter.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.android.databinding.AddBestieListRowItemBinding
import gg.turnip.android.databinding.AddedBestieListRowItemBinding
import gg.turnip.android.network.data.BestiesContact
import gg.turnip.android.util.Util.chooseRandomColor
import kotlin.random.Random

class AddBestieListAdapter(
    private var contactList: MutableList<BestiesContact>,
    private val bestieSelectedListener: OnItemClickListener<BestiesContact>,
    private val bestieUnselectedListener: OnItemClickListener<BestiesContact>
) : RecyclerView.Adapter<BaseViewHolder>() {

    private var hasBestieAdded: Boolean = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return when (viewType) {
            BestiesViewType.NOT_ADDED_AS_BESTIE.value -> {
                AddBestieViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.add_bestie_list_row_item, parent, false), parent.context, bestieSelectedListener)
            }
            BestiesViewType.ADDED_AS_BESTIE.value -> {
                AddedBestieViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.added_bestie_list_row_item, parent, false), parent.context, bestieUnselectedListener)

            }
            else -> {
                AddBestieViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.add_bestie_list_row_item, parent, false), parent.context, bestieSelectedListener)
            }
        }
    }

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(contactList[position])
    }

    fun notifyBestieUpdated(contact: BestiesContact, isBestie : Boolean) {
        val index = contactList.indexOfFirst { it.phoneNumber == contact.phoneNumber }
        if (index > -1) {
            contactList[index].isAddedAsBestie = isBestie
            contactList[index].type = if (isBestie) BestiesViewType.ADDED_AS_BESTIE else BestiesViewType.NOT_ADDED_AS_BESTIE
            notifyItemChanged(index)
        }
    }

    fun addAllContactToAddBestieList(contact: List<BestiesContact>) {
        contactList.clear()
        contactList.addAll(contact)
        notifyDataSetChanged()
    }

    fun removeContact(contact: BestiesContact) {
        contactList.remove(contact)
        contactList.sortBy { it.name?.lowercase() }
        contactList.sortBy { it.type.value }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return contactList[position].type.value
    }

    class AddBestieViewHolder(
        val binding: AddBestieListRowItemBinding,
        val context: Context,
        private val bestieSelectedListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(binding.root) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                binding.userName.text = data.name
                binding.giveIv?.let {
                    Glide.with(binding.root.context).asGif()
                        .load(R.drawable.ic_doggie)
                        .into(it)
                }
                val font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.resources.getFont(R.font.sans_heavy)
                } else {
                    Typeface.SANS_SERIF
                }
                val drawable: TextDrawable = TextDrawable.builder()
                    .beginConfig()
                    .useFont(font)
                    .textColor(Color.WHITE)
                    .fontSize(68)
                    .withBorder(4)
                    .toUpperCase()
                    .endConfig()
                    .buildRound(
                        data.name?.first().toString(),
                        chooseRandomColor(context,data.name)
                    )
                binding.userProfilePic.setImageDrawable(drawable)

                if (data.photoThumbnailUrl.isNullOrEmpty()
                        .not() && data.photoThumbnailUrl.equals("null").not()
                )
                    Glide.with(context).load(data.photoThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(64))
                        .placeholder(com.example.rooms_ui.R.drawable.ic_placeholder_room_club)
                        .into(binding.userProfilePic)

                binding.root.setOnClickListener {
                    bestieSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }

            }
        }
    }

    class AddBestieFromContactViewHolder(
        val view: View,
        val context: Context,
        private val bestieSelectedListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                //view.title.text = data.name
            }
        }

    }

    class AddedBestieViewHolder(
        val binding: AddedBestieListRowItemBinding,
        val context: Context,
        private val removeBestieListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(binding.root) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                binding.userName.text = data.name
                getRandomColor()
                val font = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.resources.getFont(R.font.sans_heavy)
                } else {
                    Typeface.SANS_SERIF
                }
//                view.country_code_tv.text = "+${data.countryPhoneCode}"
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
                        data.name?.first().toString(),
                        chooseRandomColor(context,data.name)
                    )
                binding.userProfilePic.setImageDrawable(drawable)
                if (data.photoThumbnailUrl.isNullOrEmpty()
                        .not() && data.photoThumbnailUrl.equals("null").not()
                ) {
                    Glide.with(context).load(data.photoThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(64))
                        .placeholder(com.example.rooms_ui.R.drawable.ic_placeholder_room_club)
                        .into(binding.userProfilePic)
                }
                binding.root.setOnClickListener {
                    removeBestieListener.onItemClick(it, absoluteAdapterPosition, data)
                }
//                view.selected_country_tick_mark.visibility =
//                    if (data.isSelected) View.VISIBLE else View.GONE
            }
        }

        private fun getRandomColor(): Int {

            val listOfColors = listOf(
                Color.BLUE,
                Color.GREEN,
                Color.RED,
                Color.WHITE,
                R.color.green_live_indicator,
                R.color.orange
            )
            return listOfColors.get(Random.nextInt(0, 5))
        }

    }

    interface OnItemClickListener<T> {
        fun onItemClick(view: View?, position: Int, data: T)
    }

    enum class BestiesViewType(val value: Int) {
        ADDED_AS_BESTIE(1),
        NOT_ADDED_AS_BESTIE(2),
    }
}

