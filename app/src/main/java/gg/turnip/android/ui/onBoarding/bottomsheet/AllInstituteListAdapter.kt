package gg.turnip.android.ui.onBoarding.bottomsheet

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.InstituteInfo
import gg.turnip.android.ui.onBoarding.bottomsheet.AllInstituteListAdapter.InstituteItemViewType.EXISTING_INSTITUTE
import gg.turnip.auth.network.data.Institute
import kotlinx.android.synthetic.main.all_institute_list_item.view.*
import gg.turnip.android.ui.onBoarding.bottomsheet.AllInstituteListAdapter.InstituteItemViewType.ADD_NEW_INSTITUTE as ADD_NEW_INSTITUTE1

class AllInstituteListAdapter(
    val context: Context,
    private var instituteList: MutableList<InstituteInfo>,
    private var currentlySelectedInstituteInfo: Institute?,
    private val instituteSelectedListener: OnItemClickListener<InstituteInfo>,
) : RecyclerView.Adapter<AllInstituteListAdapter.InstituteViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InstituteViewHolder {
        return when (viewType) {
            EXISTING_INSTITUTE.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.all_institute_list_item, parent, false)
                InstituteViewHolder(
                    itemView,
                    context,
                    instituteSelectedListener,
                )
            }
            else -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.all_institute_list_item, parent, false)
                InstituteViewHolder(
                    itemView,
                    context,
                    instituteSelectedListener,
                )
            }
        }
    }

    fun updateSelectedInstitute(institute: InstituteInfo?) {
        val lastSelectedInstitute =
            instituteList.indexOfFirst { currentlySelectedInstituteInfo?.instituteId == it._id }
        notifyItemChanged(lastSelectedInstitute)
        if(institute!=null) {
            currentlySelectedInstituteInfo = Institute(institute._id, institute.name, null,null)
            val newSelectedInstitute =
                instituteList.indexOfFirst { currentlySelectedInstituteInfo?.instituteId == it._id }
            notifyItemChanged(newSelectedInstitute)
        }else{
            currentlySelectedInstituteInfo = null
        }

    }

    fun addNewInstituteToList(institute: InstituteInfo){
        instituteList.add(0, institute)
    }

    override fun onBindViewHolder(holder: InstituteViewHolder, position: Int) {
        holder.bind(instituteList[position],instituteList[position]._id==currentlySelectedInstituteInfo?.instituteId)

    }

    override fun getItemCount(): Int {
        return instituteList.size
    }

    override fun getItemViewType(position: Int): Int {
        return EXISTING_INSTITUTE.value
    }


    interface OnItemClickListener<T> {
        fun onItemClick(view: View?, position: Int, data: T)
    }

    class InstituteViewHolder(
        val view: View,
        val context: Context,
        private val instituteSelectedListener: OnItemClickListener<InstituteInfo>,
    ) : RecyclerView.ViewHolder(view)  {
         fun bind(data: Any?,isSelected:Boolean) {
            if (data is InstituteInfo) {
                view.instituteName.text = data.name
                view.instituteLocation.text = data.location
                if (data.memberCount.isNullOrEmpty()) {
                    view.instituteMemberCount.visibility = View.GONE
                    view.instituteMemberCountText.visibility = View.GONE
                } else {
                    view.instituteMemberCount.visibility = View.VISIBLE
                    view.instituteMemberCountText.visibility = View.VISIBLE
                    val memberCount = data.memberCount
                    view.instituteMemberCount.text = memberCount
                }
                view.setOnClickListener {
                    instituteSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                if (isSelected) {
                    view.instituteName.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                    view.instituteLocation.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                    view.instituteMemberCount.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                    view.instituteMemberCountText.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                }else{
                    view.instituteName.setTextColor(context.resources.getColor(R.color.white))
                    view.instituteLocation.setTextColor(context.resources.getColor(R.color.white))
                    view.instituteMemberCount.setTextColor(context.resources.getColor(R.color.white))
                    view.instituteMemberCountText.setTextColor(context.resources.getColor(R.color.white))
                }
            }
        }
    }

    enum class InstituteItemViewType(val value: Int) {
        EXISTING_INSTITUTE(0),
        ADD_NEW_INSTITUTE(1)
    }
}