package com.rooms.ui.views.carousel

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.annotation.Nullable
import androidx.core.content.ContextCompat
import com.example.rooms_ui.R

/**
 * A simple [Fragment] subclass.
 * Use the [OverlapFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class OverlapFragment : Fragment() {
    var resourceId = 0
    override fun onCreate(@Nullable savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        resourceId = requireArguments().getInt(ARG_RES_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rootView: View = inflater.inflate(R.layout.fragment_overlap, container, false)
        val coverImageView = rootView.findViewById<View>(R.id.ImageZapBackView) as ImageView
        coverImageView.setImageDrawable(ContextCompat.getDrawable(requireContext(), resourceId))
        return rootView
    }

    companion object {
        const val ARG_RES_ID = "ARG_RES_ID"
        fun newInstance(resourceId: Int): OverlapFragment {
            val overlapFragment = OverlapFragment()
            val bundle = Bundle()
            bundle.putInt(ARG_RES_ID, resourceId)
            overlapFragment.arguments = bundle
            return overlapFragment
        }
    }
}
