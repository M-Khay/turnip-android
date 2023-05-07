package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.android.network.data.BestiesContact
import kotlinx.android.synthetic.main.add_best_from_contact_header_list_item.view.*
import kotlinx.android.synthetic.main.add_bestie_list_row_item.view.*
import kotlin.random.Random

class AddBestieListAdapter(
    private var contactList: MutableList<BestiesContact>,
    private val bestieSelectedListener: OnItemClickListener<BestiesContact>,
    private val bestieUnselectedListener: OnItemClickListener<BestiesContact>
) : RecyclerView.Adapter<BaseViewHolder>() {

    private var hasBestieAdded: Boolean = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        var itemView: View
        return when (viewType) {
            BestiesViewType.NOT_ADDED_AS_BESTIE.value -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.add_bestie_list_row_item, parent, false)
                AddBestieViewHolder(itemView, parent.context, bestieSelectedListener)

            }
            BestiesViewType.ADDED_AS_BESTIE.value -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.added_bestie_list_row_item, parent, false)
                AddedBestieViewHolder(itemView, parent.context, bestieUnselectedListener)

            }
            BestiesViewType.BESTIES_HEADER.value -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.your_bff_header_list_item, parent, false)
                YourBestieViewHolder(itemView, parent.context, bestieSelectedListener)

            }
            BestiesViewType.CONTACTS_HEADER.value -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.add_best_from_contact_header_list_item, parent, false)
                AddBestieFromContactViewHolder(itemView, parent.context, bestieSelectedListener)

            }
            else -> {
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.add_bestie_list_row_item, parent, false)
                AddBestieViewHolder(itemView, parent.context, bestieSelectedListener)
            }
        }

    }

    override fun getItemCount(): Int {
//        return if (hasBestieAdded) {
//            contactList.size
//        } else {
        return contactList.size
//        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(contactList[position])
    }

    fun addContactToAddBestieList(contact: BestiesContact) {
//        contactList.add(contact.index,contact)
        var ifItsFirstBestie = hasBestieAdded
        contact.isAddedAsBestie = true
        contact.type = BestiesViewType.ADDED_AS_BESTIE
//        contactList.sortedWith (compareBy<BestiesContact>{ it.type.value })
//
//        contactList.sortedWith(compareBy<BestiesContact> { it.type.value }.thenBy { it.name })
//
        contactList.sortBy { it.name?.lowercase() }

        contactList.sortBy { it.type.value }
        if (contactList.firstOrNull() { it.isAddedAsBestie == true } != null) {
            hasBestieAdded = true
        }
        if (contactList.firstOrNull() { it.type == BestiesViewType.BESTIES_HEADER } == null) {
            // its the first bestie
            contactList.add(
                0, BestiesContact(
                    "Your BFFs", "",
                    "",
                    0,
                    false,
                    AddBestieListAdapter.BestiesViewType.BESTIES_HEADER
                )
            )
        }
        notifyDataSetChanged()

    }

    fun addAllContactToAddBestieList(contact: List<BestiesContact>) {
        contactList.clear()
        contactList.addAll(contact)
        notifyDataSetChanged()


    }

    fun removeContactFromAddBestieList(contact: BestiesContact) {
        contact.isAddedAsBestie = false
        contact.type = BestiesViewType.NOT_ADDED_AS_BESTIE
//        contactList.sortedWith(compareBy<BestiesContact> { it.type.value }.thenBy { it.name })
//        contactList.sortedWith (compareBy<BestiesContact>{ it.type.value })

        contactList.sortBy { it.name?.lowercase() }
        contactList.sortBy { it.type.value }
        if (contactList.firstOrNull() { it.isAddedAsBestie == true } == null) {
            hasBestieAdded = false
            if (contactList.firstOrNull() { it.type == BestiesViewType.BESTIES_HEADER } != null) {
                contactList.removeAt(0)
            }
        }
        notifyDataSetChanged()

    }

    fun removeContact(contact: BestiesContact) {
        contactList.remove(contact)
        contactList.sortBy { it.name?.lowercase() }
        contactList.sortBy { it.type.value }
        notifyDataSetChanged()

    }

    override fun getItemViewType(position: Int): Int {
//        if (hasBestieAdded && position == 0) {
//            return BestiesViewType.BESTIES_HEADER.value
//        }
//        val actualPositionInList = getDataFromListAtPosition(position)
//        if (contactList[position].isAddedAsBestie) {
//            return  BestiesViewType.ADDED_AS_BESTIE.value
//        }

        return contactList[position].type.value
    }

    class AddBestieViewHolder(
        val view: View,
        val context: Context,
        private val bestieSelectedListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                view.user_name.text = data.name
//                view.country_code_tv.text = "+${data.countryPhoneCode}"
                view.give_iv?.let {
                    Glide.with(view.context).asGif()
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
                    .textColor(context.resources.getColor(R.color.white))
                    .useFont(font)
                    .textColor(Color.WHITE)
                    .fontSize(68) /* size in px */
                    .withBorder(4)
                    .toUpperCase()
                    .endConfig()
                    .buildRound(
                        data.name?.first().toString(),
                        context.resources.getColor(R.color.purple_2)
                    )
                view.user_profile_pic.setImageDrawable(drawable)

                if (data.photoThumbnailUrl.isNullOrEmpty()
                        .not() && data.photoThumbnailUrl.equals("null").not()
                )
                    Glide.with(context).load(data.photoThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(64))
                        .placeholder(com.example.rooms_ui.R.drawable.ic_placeholder_room_club)
                        .into(view.user_profile_pic)

                view.setOnClickListener {
                    bestieSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }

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

    class AddBestieFromContactViewHolder(
        val view: View,
        val context: Context,
        private val bestieSelectedListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                view.title.text = data.name
            }
        }

    }

    class YourBestieViewHolder(
        val view: View,
        val context: Context,
        private val bestieSelectedListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                view.ic_contact?.let {
                    Glide.with(view.context).asGif()
                        .load(R.drawable.ic_doggie)
                        .into(it)
                }
            }
        }

    }

    class AddedBestieViewHolder(
        val view: View,
        val context: Context,
        private val removeBestieListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                view.user_name.text = data.name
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
                        context.resources.getColor(R.color.purple_2)
                    )
                view.user_profile_pic.setImageDrawable(drawable)
                if (data.photoThumbnailUrl.isNullOrEmpty()
                        .not() && data.photoThumbnailUrl.equals("null").not()
                ) {
                    Glide.with(context).load(data.photoThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(64))
                        .placeholder(com.example.rooms_ui.R.drawable.ic_placeholder_room_club)
                        .into(view.user_profile_pic)
                }
                view.setOnClickListener {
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

    fun getDataFromListAtPosition(position: Int): Int {
        return position + 1
    }

    interface OnItemClickListener<T> {
        fun onItemClick(view: View?, position: Int, data: T)
    }

    enum class BestiesViewType(val value: Int) {
        BESTIES_HEADER(0),
        ADDED_AS_BESTIE(1),
        CONTACTS_HEADER(2),
        NOT_ADDED_AS_BESTIE(3)
    }
}

