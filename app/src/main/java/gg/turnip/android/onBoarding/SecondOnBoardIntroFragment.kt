package gg.turnip.android.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import gg.turnip.android.R
import kotlinx.android.synthetic.main.onboarding_bottom_layout.*

class SecondOnBoardIntroFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_second_intoduction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        onBoardingTitle.text= requireContext().getString(R.string.onboarding_second_lable)
        onBoardingDesc.text= requireContext().getString(R.string.onboarding_second_desc)
    }
}
