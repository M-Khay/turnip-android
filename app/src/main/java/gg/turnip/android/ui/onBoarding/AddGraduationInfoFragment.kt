package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import gg.turnip.android.R
class AddGraduationInfoFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_add_graduation_info, container, false)
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            AddGraduationInfoFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}