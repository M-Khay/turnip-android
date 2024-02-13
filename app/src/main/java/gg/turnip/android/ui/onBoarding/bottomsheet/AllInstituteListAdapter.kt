package gg.turnip.android.ui.onBoarding.bottomsheet

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.android.R
import gg.turnip.android.databinding.AllInstituteListItemBinding
import gg.turnip.android.network.data.onboarding.InstituteInfo
import gg.turnip.android.ui.onBoarding.bottomsheet.AllInstituteListAdapter.InstituteItemViewType.EXISTING_INSTITUTE
import gg.turnip.auth.network.data.Institute

class AllInstituteListAdapter(
    val context: Context,
    private var instituteList: MutableList<InstituteInfo>,
    private var currentlySelectedInstituteInfo: Institute?,
    private val instituteSelectedListener: OnItemClickListener<InstituteInfo>,
) : RecyclerView.Adapter<AllInstituteListAdapter.InstituteViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InstituteViewHolder {
        return when (viewType) {
            EXISTING_INSTITUTE.value -> {
                InstituteViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.all_institute_list_item, parent, false),
                    context,
                    instituteSelectedListener,
                )
            }
            else -> {
                InstituteViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.all_institute_list_item, parent, false),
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
        val binding: AllInstituteListItemBinding,
        val context: Context,
        private val instituteSelectedListener: OnItemClickListener<InstituteInfo>,
    ) : RecyclerView.ViewHolder(binding.root)  {
         fun bind(data: Any?,isSelected:Boolean) {
            if (data is InstituteInfo) {
                binding.instituteName.text = data.name
                binding.instituteLocation.text = data.location
                if (data.memberCount.isNullOrEmpty()) {
                    binding.instituteMemberCount.visibility = View.GONE
                    binding.instituteMemberCountText.visibility = View.GONE
                } else {
                    binding.instituteMemberCount.visibility = View.VISIBLE
                    binding.instituteMemberCountText.visibility = View.VISIBLE
                    val memberCount = data.memberCount
                    binding.instituteMemberCount.text = memberCount
                }
                binding.root.setOnClickListener {
                    instituteSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                if (isSelected) {
                    binding.instituteName.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                    binding.instituteLocation.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                    binding.instituteMemberCount.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                    binding.instituteMemberCountText.setTextColor(context.resources.getColor(R.color.turnipYellow2))
                }else{
                    binding.instituteName.setTextColor(context.resources.getColor(R.color.white))
                    binding.instituteLocation.setTextColor(context.resources.getColor(R.color.white))
                    binding.instituteMemberCount.setTextColor(context.resources.getColor(R.color.white))
                    binding.instituteMemberCountText.setTextColor(context.resources.getColor(R.color.white))
                }
            }
        }
    }

    enum class InstituteItemViewType(val value: Int) {
        EXISTING_INSTITUTE(0),
        ADD_NEW_INSTITUTE(1)
    }
}