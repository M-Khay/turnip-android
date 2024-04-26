package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import android.widget.DatePicker.OnDateChangedListener
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.turnipstyle.util.TextUtil
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentAddBirthdayBinding
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.DateTimeUtil
import gg.turnip.android.util.MainAppModuleEventTracker
import gg.turnip.android.util.OnboardingUtils
import java.util.Calendar


class AddBirthdayFragment : Fragment() {
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    lateinit var binding: FragmentAddBirthdayBinding
    var pageViewTimeStamp: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentAddBirthdayBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    findNavController().popBackStack()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        
        setupView()
        wireListener()
        wireObserver()

        OnboardingUtils.getUserAddedBirthdayInfoOnlyOnce()?.let {
            userOnboardingViewModel.setBirthdate(it.time)
            try {
                findNavController().navigate(R.id.addGraduationInfoFragment)
            } catch (e: Exception) {
                Log.e(TAG, "onViewCreated: ", e)
            }
        }
        trackPageViewEvent(AnalyticsConstants.TRACK_BIRTHDAY_ONBOARDING_PAGE)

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
    private fun wireObserver() {


    }

    val birthdateChangeListener = object : OnDateChangedListener {
        override fun onDateChanged(a: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
            userOnboardingViewModel.defaultBirthdateUsed = false
            binding.selectedBirthDate.text =
                DateTimeUtil.getFormattedDateForBirthday(year, month, dayOfMonth)
            binding.continueButton.isEnabled = true
            userOnboardingViewModel.setBirthdate(
                DateTimeUtil.getFormattedDateForBirthday(
                    year,
                    month,
                    dayOfMonth
                )
            )
        }

    }

    override fun onStop() {
        super.onStop()
        val extraProperties = mutableMapOf<String,String>().apply {
            put("default_birth_date",userOnboardingViewModel.defaultBirthdateUsed.toString())
        }
        trackPageViewEventDuration(AnalyticsConstants.TRACK_VIEW_BIRTHDAY_ONBOARDING_PAGE,extraProperties)
    }
    private fun wireListener() {
        binding.backButton.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.continueButton.setOnClickListener {
            OnboardingUtils.saveUserAddedBirthdayInfo(userOnboardingViewModel.getBirthdateInEpochFormat())
            if (findNavController().currentDestination?.id == R.id.addBirthdayFragment)
                findNavController().navigate(R.id.action_addBirthdayFragment_to_addGraduationInfoFragment)
        }
    }

    private fun setupView() {
        val calendar = Calendar.getInstance()
        calendar.time = userOnboardingViewModel.getBirthdateInDateFormat()

        if (android.os.Build.VERSION.SDK_INT > android.os.Build.VERSION_CODES.O) {
            binding.addBirthdayBackground.setBackgroundResource(R.drawable.add_birthday_background)
        }
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
        binding.selectedBirthDate.text =
            DateTimeUtil.getFormattedDateForBirthday(year, month, dayOfMonth)
        binding.continueButton.isEnabled = true
        binding.dateTimePicker.init(
            year, month, dayOfMonth,
            birthdateChangeListener
        )
        binding.dateTimePicker.minDate = userOnboardingViewModel.getMinimumYearDate().time
        binding.dateTimePicker.maxDate = userOnboardingViewModel.getMaximumYearDate().time
        if (OnboardingUtils.getHasUserOnboarded()) {
            binding.backButton.visibility = View.GONE
        }
    }

    private fun initiateLogin(isLoggingIn: Boolean) {
        gg.turnip.android.ui.bottomsheet.SignInDialogFragment(requireActivity()).showDialog(false)
    }

    companion object {
        val TAG = AddBirthdayFragment::class.java.name

        @JvmStatic
        fun newInstance() =
            AddBirthdayFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }
}