package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentGenderSelectionBinding

class GenderSelection : Fragment() {

    private lateinit var mBinding : FragmentGenderSelectionBinding
    private var selectedOption = ""

    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_gender_selection,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.maleOption.setOnClickListener {
            if (selectedOption == "male") {
                selectedOption = ""
                onGenderOptionClicked(false,false,false)
            } else {
                selectedOption = "male"
                onGenderOptionClicked(true,false,false)
            }
        }

        mBinding.femaleOption.setOnClickListener {
            if (selectedOption == "female") {
                selectedOption = ""
                onGenderOptionClicked(false,false,false)
            } else {
                selectedOption = "female"
                onGenderOptionClicked(false,true,false)
            }
        }

        mBinding.nonBinaryOption.setOnClickListener {
            if (selectedOption == "non-binary") {
                selectedOption = ""
                onGenderOptionClicked(false,false,false)
            } else {
                selectedOption = "non-binary"
                onGenderOptionClicked(false,false,true)
            }
        }

        mBinding.continueButton.setOnClickListener {
            onFinalOptionSelected(selectedOption)
        }
    }

    private fun onFinalOptionSelected(selectedOption: String) {
        userOnboardingViewModel.genderSelected = selectedOption
        findNavController().navigate(R.id.action_genderSelection_to_addGraduationInfoFragment)
    }

    private fun onGenderOptionClicked(male: Boolean, female: Boolean, nonBinary: Boolean) {
        if (male) {
            mBinding.maleOption.background = ResourcesCompat.getDrawable(resources,R.drawable.option_button_selected,null)
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.turnipBlueBackground,null))
        } else {
            mBinding.maleOption.background = ResourcesCompat.getDrawable(resources,R.drawable.border_rounded_corder_2dp_12_grey_black,null)
        }
        if (female) {
            mBinding.femaleOption.background = ResourcesCompat.getDrawable(resources,R.drawable.option_button_selected,null)
                ?.apply { setTint(ResourcesCompat.getColor(resources,R.color.colorRedSelected,null)) }
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.colorRedBg,null))
        } else {
            mBinding.femaleOption.background = ResourcesCompat.getDrawable(resources,R.drawable.border_rounded_corder_2dp_12_grey_black,null)
        }
        if (nonBinary) {
            mBinding.nonBinaryOption.background = ResourcesCompat.getDrawable(resources,R.drawable.option_button_selected,null)
                ?.apply { setTint(ResourcesCompat.getColor(resources,R.color.colorPurpleSelected,null)) }
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.colorPurpleBg,null))
        } else {
            mBinding.nonBinaryOption.background = ResourcesCompat.getDrawable(resources,R.drawable.border_rounded_corder_2dp_12_grey_black,null)
        }
        if (male || female || nonBinary) {
            mBinding.continueButton.isEnabled = true
        } else {
            mBinding.continueButton.isEnabled = false
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.turnipYellow2,null))
        }
    }
}