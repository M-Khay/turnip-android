package gg.turnip.android.ui.onBoarding.add_bestie

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.turnipstyle.adapter.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.android.network.data.BestiesContact
import kotlinx.android.synthetic.main.added_bestie_list_row_item.view.*

class AddedBestieListAdapter (private var contactList: MutableList<BestiesContact>,
                              private val removeBestieListener:OnItemClickListener<BestiesContact>
) : RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.added_bestie_list_row_item, parent, false)
        return AddBestieViewHolder(itemView, parent.context, removeBestieListener)
    }

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(contactList[position])
    }

    fun addContactToAddBestieList(contact: BestiesContact){
        contactList.add(contact)
        notifyDataSetChanged()

    }

    fun removeContactFromAddBestieList(contact: BestiesContact){
        contactList.remove(contact)
        notifyDataSetChanged()

    }

    class AddBestieViewHolder(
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

}

