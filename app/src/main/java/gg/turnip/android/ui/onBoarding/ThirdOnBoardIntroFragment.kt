package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import gg.turnip.android.R
import kotlinx.android.synthetic.main.fragment_first_introduction.*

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
        rlParent.setBackgroundColor(resources.getColor(R.color.turnipGreyDarkest))
        Glide.with(requireContext()).load(R.drawable.onboarding_3_image).fitCenter()
            .into(ivOnboarding as ImageView)
        onBoardingTitle.text = requireContext().getString(R.string.onboarding_third_lable)
        onBoardingDesc.text = requireContext().getString(R.string.onboarding_third_desc)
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
