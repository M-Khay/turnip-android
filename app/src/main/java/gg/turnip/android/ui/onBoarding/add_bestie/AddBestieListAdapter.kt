package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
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
                AddBestieFromContactViewHolder(itemView, parent.context, bestieSelectedListener)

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
        contactList.sortBy { it.type.value }
        if (contactList.firstOrNull() { it.isAddedAsBestie == true } != null) {
            hasBestieAdded = true
        }
        if (contactList.firstOrNull() { it.type == BestiesViewType.BESTIES_HEADER } == null) {
            // its the first bestie
            contactList.add(
                0, BestiesContact(
                    "Your Besties", "",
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
        contactList.sortBy { it.type.value }
        if (contactList.firstOrNull() { it.isAddedAsBestie == true } == null) {
            hasBestieAdded = false
            if (contactList.firstOrNull() { it.type == BestiesViewType.BESTIES_HEADER } != null) {
                contactList.removeAt(0)
            }
        }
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
                val drawable: TextDrawable = TextDrawable.builder()
                    .beginConfig()
                    .textColor(Color.BLACK)
                    .useFont(Typeface.SANS_SERIF)
                    .fontSize(60) /* size in px */
                    .bold()
                    .toUpperCase()
                    .endConfig()
                    .buildRound(data.name?.first().toString(), Color.WHITE)
                view.user_profile_pic.setImageDrawable(drawable)
                view.setOnClickListener {
                    bestieSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }

            }
        }
        private fun getRandomColor(): Int {

            val listOfColors = listOf( Color.BLUE,Color.GREEN, Color.RED,Color.WHITE, R.color.green_live_indicator, R.color.orange)
            return listOfColors.get( Random.nextInt(0,5))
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

    class AddedBestieViewHolder(
        val view: View,
        val context: Context,
        private val removeBestieListener: OnItemClickListener<BestiesContact>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is BestiesContact) {
                view.user_name.text = data.name
                getRandomColor()
//                view.country_code_tv.text = "+${data.countryPhoneCode}"
                val drawable: TextDrawable = TextDrawable.builder()
                    .beginConfig()
                    .textColor(R.color.turnip_grey_med)
                    .useFont(Typeface.SANS_SERIF)
                    .fontSize(60) /* size in px */
                    .bold()
                    .toUpperCase()
                    .endConfig()
                    .buildRound(data.name?.first().toString(), Color.WHITE)
                view.user_profile_pic.setImageDrawable(drawable)
                view.setOnClickListener {
                    removeBestieListener.onItemClick(it, absoluteAdapterPosition, data)
                }
//                view.selected_country_tick_mark.visibility =
//                    if (data.isSelected) View.VISIBLE else View.GONE
            }
        }

        private fun getRandomColor(): Int {

            val listOfColors = listOf( Color.BLUE,Color.GREEN, Color.RED,Color.WHITE, R.color.green_live_indicator, R.color.orange)
            return listOfColors.get( Random.nextInt(0,5))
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

