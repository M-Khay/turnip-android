package gg.turnip.android.ui.onBoarding.bottomsheet

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.blongho.country_data.World
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.turnipstyle.adapter.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.android.databinding.AllCountryListItemBinding

class AllCountryListAdapter(
    val context: Context,
    private var countryList: List<Country>,
    private val countrySelectedListener: OnItemClickListener<Country>
) : RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return CountryViewHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.all_country_list_item,parent,false),context,countrySelectedListener)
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
        val binding: AllCountryListItemBinding,
        val context: Context,
        private val countrySelectedListener: OnItemClickListener<Country>
    ) : BaseViewHolder(binding.root) {
        override fun bind(data: Any?) {
            if (data is Country) {
                binding.countryName.text = data.countryName
                binding.countryCodeTv.text = "+${data.countryPhoneCode}"
                Glide.with(context).load(World.getFlagOf(data.countryNameCode))
                    .transform( CenterCrop(), RoundedCorners(40))
                    .into(binding.countryFlag)
                binding.root.setOnClickListener {
                    countrySelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                binding.selectedCountryTickMark.visibility = if(data.isSelected) View.VISIBLE else View.GONE
            }
        }
    }

}