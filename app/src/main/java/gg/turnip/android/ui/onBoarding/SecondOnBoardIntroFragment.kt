package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import by.kirich1409.viewbindingdelegate.viewBinding
import com.bumptech.glide.Glide
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentFirstIntroductionBinding

class SecondOnBoardIntroFragment : Fragment(R.layout.fragment_first_introduction) {


    val mBinding : FragmentFirstIntroductionBinding by viewBinding(
        FragmentFirstIntroductionBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Glide.with(requireContext()).load(R.drawable.onboarding_2_image).fitCenter()
            .into(mBinding.ivOnboarding)
        mBinding.onBoardingTitle.text = requireContext().getString(R.string.onboarding_second_lable)
        mBinding.onBoardingDesc.text  = requireContext().getString(R.string.onboarding_second_desc)


    }


}
