package gg.turnip.android.ui.onBoarding.bottomsheet

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.android.R
import gg.turnip.auth.network.data.Institute
import gg.turnip.android.network.data.onboarding.InstituteInfo
import kotlinx.android.synthetic.main.all_country_list_item.view.*

class AllInstituteListAdapter(
    val context: Context,
    private var instituteList: List<InstituteInfo>,
    private val currentlySelectedInstituteInfo: Institute?,
    private val instituteSelectedListener: OnItemClickListener<InstituteInfo>
) : RecyclerView.Adapter<AllInstituteListAdapter.InstituteViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InstituteViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.all_country_list_item, parent, false)
        return InstituteViewHolder(itemView, context, instituteSelectedListener)
    }

    override fun onBindViewHolder(holder: InstituteViewHolder, position: Int) {
        holder.bind(instituteList[position],currentlySelectedInstituteInfo)
    }

    override fun getItemCount(): Int {
        return instituteList.size
    }

    interface OnItemClickListener<T> {
        fun onItemClick(view: View?, position: Int, data: T)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setRefreshedInstituteList(instituteList: List<InstituteInfo>) {
        this.instituteList = instituteList
        notifyDataSetChanged()
    }

    class InstituteViewHolder(
        val view: View,
        val context: Context,
        private val instituteSelectedListener: OnItemClickListener<InstituteInfo>
    )  : RecyclerView.ViewHolder(view){
         fun bind(data: Any?, currentlySelectedInstituteInfo: Institute?) {
            if (data is InstituteInfo) {
                view.country_name.text = data.name
//                view.country_code_tv.text = "+${data.countryPhoneCode}"
//                Glide.with(context).load(World.getFlagOf(data.countryNameCode))
//                    .transform( CenterCrop(), RoundedCorners(40))
//                    .into(view.country_flag)
                view.setOnClickListener {
                    instituteSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                view.selected_country_tick_mark.visibility = if(data._id == currentlySelectedInstituteInfo?.instituteId) View.VISIBLE else View.GONE
            }
        }
    }

}