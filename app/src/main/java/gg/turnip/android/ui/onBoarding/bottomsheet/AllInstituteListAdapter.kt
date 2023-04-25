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
    private var instituteList: List<InstituteInfo>,
    private val currentlySelectedInstituteInfo: Institute?,
    private val instituteSelectedListener: OnItemClickListener<InstituteInfo>,
    private val addNewInstituteSelectedLister: OnItemClickListener<Any?>
) : RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return when (viewType) {
            EXISTING_INSTITUTE.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.all_institute_list_item, parent, false)
                InstituteViewHolder(
                    itemView,
                    context,
                    instituteSelectedListener,
                    currentlySelectedInstituteInfo
                )
            }
            ADD_NEW_INSTITUTE1.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.add_your_institue_list_item, parent, false)
                AddYourInstituteViewHolder(itemView, context, addNewInstituteSelectedLister)
            }
            else -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.all_institute_list_item, parent, false)
                InstituteViewHolder(
                    itemView,
                    context,
                    instituteSelectedListener,
                    currentlySelectedInstituteInfo
                )
            }
        }

    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        if (position < instituteList.size)
            holder.bind(instituteList[position])
        else
            holder.bind(null)
    }

    override fun getItemCount(): Int {
        return instituteList.size + 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < instituteList.size) {
            EXISTING_INSTITUTE.value
        } else {
            ADD_NEW_INSTITUTE1.value
        }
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
        private val instituteSelectedListener: OnItemClickListener<InstituteInfo>,
        private val currentlySelectedInstituteInfo: Institute?
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is InstituteInfo) {
                view.instituteName.text = data.name
                view.instituteLocation.text = data.location
                if (data.memberCount.isNullOrEmpty()) {
                    view.instituteMemberCount.visibility = View.GONE
                    view.instituteMemberCountText.visibility = View.GONE
                } else {
                    view.instituteMemberCount.visibility = View.VISIBLE
                    view.instituteMemberCountText.visibility = View.VISIBLE
                    val memberCount = data.memberCount.toString().filter { it.isDigit() }
                    view.instituteMemberCount.text = memberCount
                }
                view.setOnClickListener {
                    instituteSelectedListener.onItemClick(it, absoluteAdapterPosition, data)
                }
                view.insitituteSelected.visibility =
                    if (data._id == currentlySelectedInstituteInfo?.instituteId) View.VISIBLE else View.GONE

                if (view.insitituteSelected.isVisible)
                    view.background = context.resources.getDrawable(R.color.turnipGreyDarkest)
                view.insitituteSelected.visibility =
                    if (data.name == currentlySelectedInstituteInfo?.name) View.VISIBLE else View.GONE
            }
        }
    }

    class AddYourInstituteViewHolder(
        val view: View,
        val context: Context,
        private val addNewinstituteSelectedListener: OnItemClickListener<Any?>,
    ) : BaseViewHolder(view) {
        override fun bind(data: Any?) {
            view.setOnClickListener {
                addNewinstituteSelectedListener.onItemClick(it, 0, data)
            }
        }
    }

    enum class InstituteItemViewType(val value: Int) {
        EXISTING_INSTITUTE(0),
        ADD_NEW_INSTITUTE(1)
    }
}