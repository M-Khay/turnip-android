package gg.turnip.streamer

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.databinding.FragmentFaqBinding

class FAQFragment : BaseNavFragment() {

    val mBinding : FragmentFaqBinding by viewBinding(FragmentFaqBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
         mBinding.ivBack.setOnClickListener{
            requireActivity().onBackPressed()
        }
        return  mBinding.root
    }

}