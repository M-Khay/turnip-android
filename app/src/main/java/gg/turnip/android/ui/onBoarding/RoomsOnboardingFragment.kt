package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import gg.turnip.android.R
class RoomsOnboardingFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_rooms_onboarding, container, false)
    }

    companion object {
        @JvmStatic
        fun newInstance() = RoomsOnboardingFragment()
    }
}