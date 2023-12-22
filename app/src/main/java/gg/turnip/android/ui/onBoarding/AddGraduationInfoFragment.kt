package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.util.Constants.REFERRER_USER
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentAddGraduationInfoBinding
import gg.turnip.auth.network.data.GraduationInfo
import gg.turnip.auth.network.data.GraduationStatus
import gg.turnip.auth.network.data.Institute
import gg.turnip.android.network.data.onboarding.InstituteInfo
import gg.turnip.android.network.data.onboarding.OnboardUserResponse
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.bottomsheet.AllInstitutionBottomSheet
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.auth.util.AuthUtils
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success

class AddGraduationInfoFragment : Fragment() {

    private lateinit var binding: FragmentAddGraduationInfoBinding
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        binding = FragmentAddGraduationInfoBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        OnboardingUtils.getUserAddedGraduationInfoOnlyOnce()?.let {
            userOnboardingViewModel.setSelectedGraduationStatus(it.graduationStatus)
            userOnboardingViewModel.setSelectedInstituteName(it.institute)

        }
        wireListener()
        wireObserver()
        setupView()
    }

    private fun setupView() {
        // pre select "i m studying at"
        binding.graduatingContainer.callOnClick()
        enableContinueButtonIfApt()
        userOnboardingViewModel.getSelectedInstituteName()?.name?.let {
            setUniversitySelectedView(it)
        }
        when (userOnboardingViewModel.getSelectedGraduationStatus()) {
            GraduationStatus.STUDYING -> {
                binding.graduatingContainer.callOnClick()
            }
            GraduationStatus.GRADUATED -> {
                binding.universityContainer.callOnClick()

            }
        }
        if (OnboardingUtils.getHasUserOnboarded()) {
            binding.loginFlow.visibility = View.GONE
        }
        if(android.os.Build.VERSION.SDK_INT> android.os.Build.VERSION_CODES.O){
            binding.graduatingBackground.setBackgroundResource(R.drawable.i_m_graduating_background)
        }

        binding.loginFlow.text = TextUtil.getUnderLinedText(
            requireContext(),
            R.string.existing_user_text,
            R.string.existing_user_underline_text
        )


    }

    private fun wireListener() {
        binding.graduatingContainer.setOnClickListener {
            binding.graduatingBackground.background = null
            if(android.os.Build.VERSION.SDK_INT> android.os.Build.VERSION_CODES.O) {
                binding.graduatingBackground.background =
                    resources.getDrawable(R.drawable.i_m_graduating_background)
            }
            it.background =
                resources.getDrawable(R.drawable.square_box_background_white_border_grey)
            binding.universityContainer.background =
                resources.getDrawable(R.drawable.square_box_background_transparent_border_grey)
            userOnboardingViewModel.setSelectedGraduationStatus(GraduationStatus.STUDYING)
            enableContinueButtonIfApt()
        }

        binding.universityContainer.setOnClickListener {
            binding.graduatingBackground.background = null
            if(android.os.Build.VERSION.SDK_INT> android.os.Build.VERSION_CODES.O) {
                binding.graduatingBackground.background =
                    resources.getDrawable(R.drawable.i_graduated_background)
            }
            it.background =
                resources.getDrawable(R.drawable.square_box_background_white_border_grey)
            binding.graduatingContainer.background =
                resources.getDrawable(R.drawable.square_box_background_transparent_border_grey)
            userOnboardingViewModel.setSelectedGraduationStatus(GraduationStatus.GRADUATED)
            enableContinueButtonIfApt()

        }

        binding.institutionSelector.setOnClickListener {
            AllInstitutionBottomSheet(object : AllInstitutionBottomSheet.InstitutionSelectListener {
                override fun onInstitutionSelected(institute: InstituteInfo) {
                    userOnboardingViewModel.setSelectedInstituteName(
                        Institute(
                            institute._id,
                            institute.name,
                            null
                        )
                    )
                    userOnboardingViewModel.setSelectedInstituteName(
                        Institute(
                            institute._id,
                            institute.name,
                            null
                        )
                    )
                    OnboardingUtils.saveUserAddedGraduationInfo(
                        GraduationInfo(
                            userOnboardingViewModel.selectedInstitute!!,
                            userOnboardingViewModel.graduationStatus!!
                        )
                    )
                    setUniversitySelectedView(institute.name)
                    enableContinueButtonIfApt()
                }

            }).show(parentFragmentManager, AllInstitutionBottomSheet.TAG)
        }

        binding.continueButton.setOnClickListener {
            // If user has already onboarded call the PATCH API for existing user.
            if (OnboardingUtils.getHasUserOnboarded()) {
                userOnboardingViewModel.updateClubDetails(
                    requireContext(),
                    AuthPrefsUtil.getPrimaryClubId()
                )
            } else// onboard a new user
            {
                userOnboardingViewModel.onboardUser(requireActivity())
            }

            OnboardingUtils.saveUserAddedGraduationInfo(
                GraduationInfo(
                    userOnboardingViewModel.selectedInstitute!!,
                    userOnboardingViewModel.graduationStatus!!
                )
            )
        }

        binding.backButton.setOnClickListener {
            findNavController().popBackStack()
        }
        binding.loginFlow.setOnClickListener {
            initiateLogin(true)
        }
    }

    private fun setUniversitySelectedView(name: String) {
        binding.instituteName.text = name
        binding.institutionSelector.setBackgroundResource(R.drawable.university_selected_background)

    }

    private fun enableContinueButtonIfApt() {
        binding.continueButton.isEnabled =
            userOnboardingViewModel.getSelectedGraduationStatus()?.value?.isEmpty()?.not() ?: false
                    && userOnboardingViewModel.getSelectedInstituteName() != null
    }

    private fun wireObserver() {

        userOnboardingViewModel.clubDetailsUpdateResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ClubDetailsResponse> -> {
                    startActivity(HomeActivity.getIntent(requireActivity()))
                    requireActivity().finish()
                }
                is Loading -> {
                }
                is Failed -> {
                }
            }
        }

        userOnboardingViewModel.onboardUserResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<OnboardUserResponse> -> {
                    AuthUtils.saveAccessToken(it.data.data.accessToken)
                    OnboardingUtils.saveUserOnboardedState(it.data.data.onboarded)
                    startActivity(HomeActivity.getIntent(requireActivity()))
                    requireActivity().finish()
                }
                is Loading -> {
                }
                is Failed -> {
                }
            }
        }

    }
    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }


    companion object {
        @JvmStatic
        fun newInstance() =
            AddGraduationInfoFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}