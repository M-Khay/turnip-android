package com.rooms.ui.bottomSheetDialog.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import kotlinx.android.synthetic.main.testimonial_list_view_item.view.*

class TestimonialAdapter(private var testimonialList: List<Testimonail>) :
    RecyclerView.Adapter<TestimonialAdapter.TestimoniaViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TestimoniaViewHolder {
        return TestimoniaViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.testimonial_list_view_item, parent, false)
        )
    }



    override fun onBindViewHolder(holder: TestimoniaViewHolder, position: Int) {
        holder.bind(testimonialList[position])
    }

    override fun getItemCount(): Int {
      return  testimonialList.size
    }

    inner class TestimoniaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        fun bind(testimonial: Testimonail) {
            itemView.testimony_tv.text = testimonial.testimony
            itemView.user_name.text = testimonial.name
            Glide.with(itemView.context).load(testimonial.userImage)
                .centerCrop()
                .into(itemView.testimony_iv)
        }
        fun getView() = itemView
    }
}

data class Testimonail(val name: String, val testimony: String, val userImage: Int)