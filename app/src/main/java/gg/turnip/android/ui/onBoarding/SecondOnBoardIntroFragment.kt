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

class SecondOnBoardIntroFragment : Fragment() {


    val mBinding : FragmentFirstIntroductionBinding by viewBinding(
        FragmentFirstIntroductionBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Glide.with(requireContext()).load(R.drawable.onboarding_2_image).fitCenter()
            .into(mBinding.ivOnboarding)
        mBinding.onBoardingTitle.text = requireContext().getString(R.string.onboarding_second_lable)
        mBinding.onBoardingDesc.text  = requireContext().getString(R.string.onboarding_second_desc)


    }


}
