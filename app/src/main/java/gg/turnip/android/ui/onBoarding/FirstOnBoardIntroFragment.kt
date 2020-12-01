package gg.turnip.android.ui.onBoarding

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.R
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_first_introduction.*
import kotlinx.android.synthetic.main.onboarding_bottom_layout.*

class FirstOnBoardIntroFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_first_introduction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)



        Glide.with(requireContext()).load(R.drawable.onboarding_1_image)
            .into(ivOnboarding as ImageView)
        onBoardingTitle.text = requireContext().getString(R.string.onboarding_first_lable)
        onBoardingDesc.text = requireContext().getString(R.string.onboarding_first_desc)
        btnGetStarted.setOnClickListener {

            Prefs.putBoolean(gg.turnip.streamer.utils.Constants.IS_FIRST_TIME_USER, false)
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_COMPLETE_ON_BOARDING
            )
            requireActivity().startActivity(Intent(requireActivity(), HomeActivity::class.java))
            requireActivity().finish()
        }
    }


}
