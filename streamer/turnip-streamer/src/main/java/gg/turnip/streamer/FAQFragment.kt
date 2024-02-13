package gg.turnip.streamer

import android.os.Bundle
import android.view.View
import by.kirich1409.viewbindingdelegate.viewBinding
import gg.turnip.streamer.databinding.FragmentFaqBinding

class FAQFragment : BaseNavFragment(R.layout.fragment_faq) {

    val mBinding : FragmentFaqBinding by viewBinding(FragmentFaqBinding::bind)


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding.ivBack.setOnClickListener{
            requireActivity().onBackPressed()
        }
    }

}