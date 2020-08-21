package gg.turnip.android.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.R
import gg.turnip.android.util.App
import gg.turnip.api.StreamerApi
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_first_introduction.*
import kotlinx.android.synthetic.main.onboarding_bottom_layout.*

private const val ARG_PARAM1 = "param1"

class ThirdOnBoardIntroFragment : Fragment() {

    private var isRegistrationFlow: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isRegistrationFlow = arguments?.getBoolean(ARG_PARAM1) ?: isRegistrationFlow
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_first_introduction, container, false)
        if (!isRegistrationFlow) {
            //   btnRegister.visibility = View.INVISIBLE
        }
        return view
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            gg.turnip.android.util.Constants.ON_BOARDING,
            gg.turnip.android.util.Constants.PROP_ON_BOARDING_1
        )

        AnalyticsApiImpl.track(
            requireContext(),
            gg.turnip.android.util.Constants.TRACK_ON_BOARDING_3
        )


        Glide.with(requireContext()).load(R.drawable.onboarding_three).fitCenter()
            .into(ivOnboarding as ImageView)
        onBoardingTitle.text = requireContext().getString(R.string.onboarding_third_lable)
        onBoardingDesc.text = requireContext().getString(R.string.onboarding_third_desc)
        btnGetStarted.visibility = View.VISIBLE


        btnGetStarted.setOnClickListener {

            Prefs.putBoolean(Constants.IS_FIRST_TIME_USER, false)
            AnalyticsApiImpl.track(
                requireContext(),
                gg.turnip.android.util.Constants.TRACK_COMPLETE_ON_BOARDING
            )
            App.getAPI<StreamerApi>(StreamerApi::class.java)?.launch(requireActivity())
            requireActivity().finish()
        }

    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param registrationFlow Parameter 1.
         * @return A new instance of fragment ThirdOnBoardIntroFragment.
         */
        @JvmStatic
        fun newInstance(registrationFlow: Boolean) =
            ThirdOnBoardIntroFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(ARG_PARAM1, registrationFlow)
                }
            }
    }
}
