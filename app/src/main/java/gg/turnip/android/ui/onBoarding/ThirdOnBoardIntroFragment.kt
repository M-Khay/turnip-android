package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentFirstIntroductionBinding

private const val ARG_PARAM1 = "param1"

class ThirdOnBoardIntroFragment : Fragment() {

    private var isRegistrationFlow: Boolean = false


    val mBinding : FragmentFirstIntroductionBinding by viewBinding(
        FragmentFirstIntroductionBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        isRegistrationFlow = arguments?.getBoolean(ARG_PARAM1) ?: isRegistrationFlow
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return mBinding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding.rlParent.setBackgroundColor(resources.getColor(R.color.turnipGreyDarkest))
        Glide.with(requireContext()).load(R.drawable.onboarding_3_image).fitCenter()
            .into(mBinding.ivOnboarding)
        mBinding.onBoardingTitle.text = requireContext().getString(R.string.onboarding_third_lable)
        mBinding.onBoardingDesc.text = requireContext().getString(R.string.onboarding_third_desc)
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
