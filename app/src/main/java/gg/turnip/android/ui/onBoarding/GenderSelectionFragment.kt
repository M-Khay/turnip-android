package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.navigation.fragment.findNavController
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentGenderSelectionBinding
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.MainAppModuleEventTracker
import gg.turnip.android.util.OnboardingUtils


class GenderSelectionFragment : Fragment() {

    var pageViewTimeStamp: Long? = null

    private lateinit var mBinding : FragmentGenderSelectionBinding
    private var selectedOption = ""
    private var syncImmediately : Boolean = false

    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    var dismissReason : String? = null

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
        Log.d(TAG, "onViewCreated: ")

        if (syncImmediately) {
            mBinding.backButton.visibility = View.GONE
        }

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
        mBinding.backButton.setOnClickListener {
            dismissReason = "dismiss_page"
            findNavController().popBackStack()
        }

        onGenderOptionClicked(userOnboardingViewModel.genderSelected == "male",userOnboardingViewModel.genderSelected == "female",userOnboardingViewModel.genderSelected == "non-binary")
        trackPageViewEvent(AnalyticsConstants.TRACK_GENDER_ONBOARDING_PAGE)

    }

    override fun onStop() {
        super.onStop()
        val extraProperties = mutableMapOf<String,String>().apply {
            put("gender",userOnboardingViewModel.genderSelected)
            put("dismiss_trigger",getDismissTrigger())

        }
        trackPageViewEventDuration(AnalyticsConstants.TRACK_VIEW_GENDER_ONBOARDING_PAGE,extraProperties)
    }

    private fun getDismissTrigger(): String {
        return dismissReason ?: if (requireActivity().lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED)) "hardware_back" else "dismiss_app"
    }

    fun trackPageViewEvent(pageType:String){
        pageViewTimeStamp = System.currentTimeMillis()
        MainAppModuleEventTracker(requireContext()).trackPageViewEvent(pageType,System.currentTimeMillis())
    }

    fun trackPageViewEventDuration(pageType: String, extraProperties: Map<String, String>? = null) {
        MainAppModuleEventTracker(requireContext()).trackPageViewDuration(
            pageType,
            pageViewTimeStamp,
            extraProperties
        )
    }
    private fun onFinalOptionSelected(selectedOption: String) {
        OnboardingUtils.saveGenderUpdated(selectedOption)
        userOnboardingViewModel.genderSelected = selectedOption
        if (syncImmediately) {
            userOnboardingViewModel.updateUserGender()
            (requireActivity() as? UserOnBoardingActivity)?.onGenderAdded()
        } else {
            if (OnboardingUtils.getHasUserOnboarded()) {
                userOnboardingViewModel.updateUserGender()
            }
            findNavController().navigate(R.id.action_genderSelection_to_addProfilePictureFragment)
        }
        dismissReason = "click_continue"
    }


    private fun onGenderOptionClicked(male: Boolean, female: Boolean, nonBinary: Boolean) {
        val typefaceRubikMedium = ResourcesCompat.getFont(requireContext(),R.font.rubik_medium)
        val typefaceRubikRegular = ResourcesCompat.getFont(requireContext(),R.font.rubik_regular)
        val colourWhite = ResourcesCompat.getColor(resources,R.color.colorWhite,null)
        val colourBlack = ResourcesCompat.getColor(resources,R.color.turnipMainBlack,null)
        val drawable = ResourcesCompat.getDrawable(resources,R.drawable.background__rounded_corners_white_fill_8dp,null)!!

        if (male) {
            mBinding.maleOption.isSelected = true
            mBinding.textMale.typeface = typefaceRubikMedium
            mBinding.textMale.setTextColor(colourWhite)
            mBinding.textMale.compoundDrawables[0]?.setTint(colourWhite)
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources, R.color.turnipBlueBackground,null))
            drawable.setTint(ResourcesCompat.getColor(resources,R.color.colorBlueSelected,null))
            mBinding.textMale.background = drawable
            mBinding.illustrationRightTop.setImageResource(R.drawable.male_illustration)
            mBinding.illustrationLeftBottom.setImageResource(R.drawable.male_illustration)
        } else {
            mBinding.textMale.typeface = typefaceRubikRegular
            mBinding.maleOption.isSelected = false
            mBinding.textMale.setTextColor(colourBlack)
            mBinding.textMale.compoundDrawables[0]?.setTint(colourBlack)
            mBinding.textMale.background = null
        }
        if (female) {
            mBinding.femaleOption.isSelected = true
            mBinding.femaleText.typeface = typefaceRubikMedium
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.colorRedBg,null))
            mBinding.femaleText.setTextColor(colourWhite)
            mBinding.femaleText.compoundDrawables[0]?.setTint(colourWhite)
            drawable.setTint(ResourcesCompat.getColor(resources,R.color.colorRedSelected,null))
            mBinding.femaleText.background = drawable
            mBinding.illustrationRightTop.setImageResource(R.drawable.female_illustration_default)
            mBinding.illustrationLeftBottom.setImageResource(R.drawable.female_illustration_default)
        } else {
            mBinding.femaleText.typeface = typefaceRubikRegular
            mBinding.femaleOption.isSelected = false
            mBinding.femaleText.setTextColor(colourBlack)
            mBinding.femaleText.compoundDrawables[0]?.setTint(colourBlack)
            mBinding.femaleText.background = null
        }
        if (nonBinary) {
            mBinding.nonBinaryOption.isSelected = true
            mBinding.nonBinaryText.typeface = typefaceRubikMedium
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.colorPurpleBg,null))
            mBinding.nonBinaryText.setTextColor(ResourcesCompat.getColor(resources,R.color.colorWhite,null))
            mBinding.nonBinaryText.compoundDrawables[0]?.setTint(colourWhite)
            drawable.setTint(ResourcesCompat.getColor(resources,R.color.colorPurpleSelected,null))
            mBinding.nonBinaryText.background = drawable
            mBinding.illustrationRightTop.setImageResource(R.drawable.non_binary_illustration_default)
            mBinding.illustrationLeftBottom.setImageResource(R.drawable.non_binary_illustration_default)
        } else {
            mBinding.nonBinaryText.typeface = typefaceRubikRegular
            mBinding.nonBinaryOption.isSelected = false
            mBinding.nonBinaryText.setTextColor(ResourcesCompat.getColor(resources,R.color.turnipMainBlack,null))
            mBinding.nonBinaryText.compoundDrawables[0]?.setTint(colourBlack)
            mBinding.nonBinaryText.background = null
        }

        if (male || female || nonBinary) {
            mBinding.continueButton.isEnabled = true
            mBinding.illustrationRightBottom.visibility = View.GONE
        } else {
            mBinding.continueButton.isEnabled = false
            mBinding.illustrationRightBottom.visibility = View.VISIBLE
            mBinding.illustrationRightTop.setImageResource(R.drawable.male_illustration)
            mBinding.illustrationLeftBottom.setImageResource(R.drawable.female_illustration_default)
            mBinding.illustrationRightBottom.setImageResource(R.drawable.non_binary_illustration_default)
            mBinding.parentContainer.setBackgroundColor(ResourcesCompat.getColor(resources,R.color.turnipYellow2,null))
        }
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }

    companion object {
        val TAG = GenderSelectionFragment::class.java.name

        @JvmStatic
        fun newInstance(
            syncImmediately: Boolean
        ) = GenderSelectionFragment().apply {
            this.syncImmediately = syncImmediately
        }
    }
}