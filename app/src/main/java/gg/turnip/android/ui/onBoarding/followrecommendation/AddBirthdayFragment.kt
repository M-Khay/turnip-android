package gg.turnip.android.ui.onBoarding.followrecommendation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.DatePicker
import android.widget.DatePicker.OnDateChangedListener
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import gg.turnip.android.R
import gg.turnip.android.databinding.FragmentAddBirthdayBinding
import gg.turnip.android.ui.onBoarding.UserOnboardingViewModel
import gg.turnip.android.util.DateTimeUtil
import gg.turnip.android.util.OnboardingUtils
import java.util.*


class AddBirthdayFragment : Fragment() {
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })

    lateinit var binding: FragmentAddBirthdayBinding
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
        setupView()
        wireListener()
        wireObserver()

        OnboardingUtils.getUserAddedBirthdayInfoOnlyOnce()?.let {
            userOnboardingViewModel.setBirthdate(it.time)
            findNavController().navigate(R.id.action_addBirthdayFragment_to_addGraduationInfoFragment)
        }
    }

    private fun wireObserver() {


    }

    val birthdateChangeListener = object : OnDateChangedListener {
        override fun onDateChanged(a: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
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

    private fun wireListener() {
        binding.backButton.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.continueButton.setOnClickListener {
            OnboardingUtils.saveUserAddedBirthdayInfo(userOnboardingViewModel.getBirthdateInEpochFormat())
            findNavController().navigate(R.id.action_addBirthdayFragment_to_addGraduationInfoFragment)
        }
    }

    private fun setupView() {
        val calendar = Calendar.getInstance()
        calendar.time = userOnboardingViewModel.getBirthdateInDateFormat()
        binding.dateTimePicker.init(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH),
            birthdateChangeListener
        )

        binding.continueButton.isEnabled = false
        binding.dateTimePicker.minDate = userOnboardingViewModel.getMinimumYearDate().time
        binding.dateTimePicker.maxDate = userOnboardingViewModel.getMaximumYearDate().time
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