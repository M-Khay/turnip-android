package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.android.network.data.BestiesContact
import kotlinx.android.synthetic.main.add_bestie_list_row_item.view.*
import kotlinx.android.synthetic.main.add_bestie_list_row_item.view.user_name
import kotlinx.android.synthetic.main.add_bestie_list_row_item.view.user_profile_pic
import kotlinx.android.synthetic.main.added_bestie_list_row_item.view.*

class AddBestieListAdapter(
    private var contactList: MutableList<BestiesContact>,
    private val bestieSelectedListener:OnItemClickListener<BestiesContact>,
    private val bestieUnselectedListener:OnItemClickListener<BestiesContact>
) : RecyclerView.Adapter<BaseViewHolder>() {

    private var hasBestieAdded: Boolean = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        var itemView : View
        return when(viewType){
            BestiesViewType.ADDED_AS_BESTIE.value->{
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.add_bestie_list_row_item, parent, false)
                 AddBestieViewHolder(itemView, parent.context, bestieSelectedListener)

            }
            BestiesViewType.NOT_ADDED_AS_BESTIE.value->{
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.added_bestie_list_row_item, parent, false)
                 AddedBestieViewHolder(itemView, parent.context, bestieUnselectedListener)

            }
            else->{
                itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.add_bestie_list_row_item, parent, false)
                AddBestieViewHolder(itemView, parent.context, bestieSelectedListener)
            }
        }

    }

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(contactList[position])
    }

    fun addContactToAddBestieList(contact: BestiesContact){
//        contactList.add(contact.index,contact)
        contact.isAddedAsBestie = true
        contactList.sortBy { it.isAddedAsBestie.not()}
        if(contactList.first { it.isAddedAsBestie==true }!=null){
            hasBestieAdded = true
        }
        notifyDataSetChanged()

    }

    fun removeContactFromAddBestieList(contact: BestiesContact){
        contact.isAddedAsBestie = false
        contactList.sortBy { it.isAddedAsBestie.not()}
        if(contactList.first { it.isAddedAsBestie==true }!=null){
            hasBestieAdded = true
        }
        notifyDataSetChanged()

    }

    override fun getItemViewType(position: Int): Int {
        return if(contactList[position].isAddedAsBestie.not()){
            BestiesViewType.ADDED_AS_BESTIE.value
        }else{
            BestiesViewType.NOT_ADDED_AS_BESTIE.value
        }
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
                Glide.with(context).load(data.photoThumbnailUrl)
                    .transform(CenterCrop(), RoundedCorners(40))
                    .placeholder(com.example.rooms_ui.R.drawable.ic_placeholder_room_club)
                    .into(view.user_profile_pic)
                view.setOnClickListener {
                    bestieSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
//                view.selected_country_tick_mark.visibility =
//                    if (data.isSelected) View.VISIBLE else View.GONE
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
//                view.country_code_tv.text = "+${data.countryPhoneCode}"
                Glide.with(context).load(data.photoThumbnailUrl)
                    .transform(CenterCrop(), RoundedCorners(40))
                    .placeholder(com.example.rooms_ui.R.drawable.ic_placeholder_room_club)
                    .into(view.user_profile_pic)
                view.setOnClickListener {
                    removeBestieListener.onItemClick(it, absoluteAdapterPosition, data)
                }
//                view.selected_country_tick_mark.visibility =
//                    if (data.isSelected) View.VISIBLE else View.GONE
            }
        }

    }

    interface OnItemClickListener<T> {
        fun onItemClick(view: View?, position: Int, data: T)
    }

    enum class BestiesViewType(val value:Int){
        ADDED_AS_BESTIE(0),
        NOT_ADDED_AS_BESTIE(1)
    }
}

