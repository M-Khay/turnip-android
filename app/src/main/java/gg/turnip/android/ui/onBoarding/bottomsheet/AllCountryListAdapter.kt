package gg.turnip.android.ui.onBoarding.bottomsheet

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.streamer.utils.UserUtil
import kotlinx.android.synthetic.main.all_country_list_item.view.*

class AllCountryListAdapter(
    val context: Context,
    private val countryList: List<Country>,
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

    class CountryViewHolder(
        val view: View,
        val context: Context,
        private val countrySelectedListener: OnItemClickListener<Country>
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is Country) {
                view.country_name.text = data.countryName
                view.country_code_tv.text = data.countryPhoneCode.toString()
                view.country_flag?.text = UserUtil.getCountryFlag(data.countryNameCode)
                view.setOnClickListener {
                    countrySelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
            }
        }
    }

}