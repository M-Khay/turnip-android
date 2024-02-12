package com.rooms.ui.bottomSheetDialog.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TestimonialListViewItemBinding

class TestimonialAdapter(private var testimonialList: List<Testimonail>) :
    RecyclerView.Adapter<TestimonialAdapter.TestimoniaViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestimoniaViewHolder {
        return TestimoniaViewHolder(
            DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.testimonial_list_view_item, parent, false)
        )
    }



    override fun onBindViewHolder(holder: TestimoniaViewHolder, position: Int) {
        holder.bind(testimonialList[position])
    }

    override fun getItemCount(): Int {
      return  testimonialList.size
    }

    inner class TestimoniaViewHolder(val view: TestimonialListViewItemBinding) : RecyclerView.ViewHolder(view.root) {
        fun bind(testimonial: Testimonail) {
            view.testimonyTv.text = testimonial.testimony
            view.userName.text = testimonial.name
            Glide.with(view.root.context).load(testimonial.userImage)
                .centerCrop()
                .into(view.testimonyIv)
        }
    }
}

data class Testimonail(val name: String, val testimony: String, val userImage: Int)