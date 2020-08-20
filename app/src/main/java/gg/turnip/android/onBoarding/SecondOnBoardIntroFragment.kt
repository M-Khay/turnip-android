package gg.turnip.android.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.R
import gg.turnip.android.util.Constants
import kotlinx.android.synthetic.main.fragment_first_introduction.*
import kotlinx.android.synthetic.main.onboarding_bottom_layout.*

class SecondOnBoardIntroFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_first_introduction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.ON_BOARDING,
            Constants.ON_BOARDING_2
        )
        AnalyticsApiImpl.track(requireContext(), Constants.TRACK_ON_BOARDING_2)


        Glide.with(requireContext()).load(R.drawable.onboarding_second).fitCenter()
            .into(ivOnboarding as ImageView)
        onBoardingTitle.text = requireContext().getString(R.string.onboarding_second_lable)
        onBoardingDesc.text = requireContext().getString(R.string.onboarding_second_desc)
    }
}
