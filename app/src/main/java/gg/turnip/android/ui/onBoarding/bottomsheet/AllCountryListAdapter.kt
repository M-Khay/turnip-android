package gg.turnip.android.ui.onBoarding.bottomsheet

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.blongho.country_data.World
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.FitCenter
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.streamer.utils.UserUtil
import kotlinx.android.synthetic.main.all_country_list_item.view.*
import kotlinx.android.synthetic.main.all_country_list_item.view.country_code_tv
import kotlinx.android.synthetic.main.fragment_phone_number_signup.view.*

class AllCountryListAdapter(
    val context: Context,
    private var countryList: List<Country>,
    private val countrySelectedListener: OnItemClickListener<Country>
) : RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.all_country_list_item,parent,false)
        return CountryViewHolder(itemView,context,countrySelectedListener)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
       holder.bind(countryList[position])
    }

    override fun getItemCount(): Int {
        return countryList.size
    }

    interface OnItemClickListener<T> {
        fun onItemClick(view: View?, position: Int, data: T)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setCountryList(countryList: List<Country>){
        this.countryList = countryList
        notifyDataSetChanged()
    }

    class CountryViewHolder(
        val view: View,
        val context: Context,
        private val countrySelectedListener: OnItemClickListener<Country>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is Country) {
                view.country_name.text = data.countryName
                view.country_code_tv.text = "+${data.countryPhoneCode}"
                Glide.with(context).load(World.getFlagOf(data.countryNameCode))
                    .transform( CenterCrop(), RoundedCorners(40))
                    .into(view.country_flag)
                view.setOnClickListener {
                    countrySelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                view.selected_country_tick_mark.visibility = if(data.isSelected) View.VISIBLE else View.GONE
            }
        }
    }

}