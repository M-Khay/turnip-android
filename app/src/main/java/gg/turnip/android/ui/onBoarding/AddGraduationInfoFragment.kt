package gg.turnip.android.ui.onBoarding

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.annotation.CheckResult
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.appsflyer.AppsFlyerLib
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.remote.data.MeResponse
import com.turnipstyle.util.RandomUtils.clickWithDebounce
import com.turnipstyle.util.RandomUtils.hideKeyboard
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.android.databinding.FragmentAddGraduationInfoBinding
import gg.turnip.android.network.data.onboarding.InstituteInfo
import gg.turnip.android.network.data.onboarding.InstitutionListResponse
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.ui.onBoarding.bottomsheet.AddNewInstituteBottomsheet
import gg.turnip.android.ui.onBoarding.bottomsheet.AllInstituteListAdapter
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.MainAppModuleEventTracker
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.auth.network.data.GraduationInfo
import gg.turnip.auth.network.data.Institute
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart

class AddGraduationInfoFragment : Fragment() {

    private lateinit var binding: FragmentAddGraduationInfoBinding
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })
    var adapter: AllInstituteListAdapter? = null
    var pageViewTimeStamp: Long? = null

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
        trackPageViewEvent(AnalyticsConstants.TRACK_INSTITUTE_ONBOARDING_PAGE)

    }

    override fun onStop() {
        super.onStop()
        val extraProperties = mutableMapOf<String,String>().apply {
            put("custom_institute",userOnboardingViewModel.addCustomInstitute.toString())
            put("dismiss_trigger",getDismissTrigger())
        }
        trackPageViewEventDuration(AnalyticsConstants.TRACK_VIEW_INSTITUTE_ONBOARDING_PAGE,extraProperties)
    }

    private fun getDismissTrigger(): String {
        return if (graduationInfoAdded) "click_continue" else if (requireActivity().lifecycle.currentState.isAtLeast(
                Lifecycle.State.RESUMED)) "click_back" else "dismiss_app"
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

    private fun setupView() {
        binding.searchTextView.showKeyboard()
        showEmptySearchView()
        userOnboardingViewModel.getSelectedInstituteName()?.name?.let {
        }

        binding.rvInstitutionList.layoutManager = LinearLayoutManager(requireContext())

    }

    private fun wireListener() {
        binding.clearSearch.setOnClickListener {
            binding.searchTextView.text.clear()
        }
        binding.addSchoolContainer.setOnClickListener {
            AddNewInstitueDialogBox()
        }

        binding.continueButton.clickWithDebounce(4000) {
            binding.continueButton.isEnabled = false
            hideKeyboard(requireContext(), binding.searchTextView)
            onboardUser()
        }

        binding.backButton.setOnClickListener {
            resetSelectedInstitute()
            findNavController().popBackStack()
        }
    }

    private fun onboardUser() {
        // If user has already onboarded call the PATCH API for existing user.
        if (OnboardingUtils.getHasUserOnboarded()) {
            userOnboardingViewModel.updateClubDetails(
                requireContext(),
                AuthPrefsUtil.getPrimaryClubId()
            )
        } else {
            userOnboardingViewModel.onboardUser(requireActivity())
        }

        OnboardingUtils.saveUserAddedGraduationInfo(
            GraduationInfo(
                userOnboardingViewModel.selectedInstitute!!,
                userOnboardingViewModel.graduationStatus!!
            )
        )
    }

    var graduationInfoAdded = false

    private fun enableContinueButtonIfApt() {
        binding.continueButtonContainer.visibility =
            if (userOnboardingViewModel.getSelectedGraduationStatus()?.value?.isEmpty()
                    ?.not() == true
                && userOnboardingViewModel.getSelectedInstituteName() != null
            ) View.VISIBLE else View.GONE
    }

    private fun wireObserver() {

        binding.searchTextView.textChanges().debounce(400)
            .onEach { searchText ->
                if (searchText.isNullOrBlank().not()) {
                    userOnboardingViewModel.getInstituteList(
                        requireActivity(),
                        searchText.toString()
                    )
                } else {
                    showEmptySearchView()
                }
            }
            .launchIn(lifecycleScope)

        binding.searchTextView.setOnEditorActionListener { v, actionId, event ->
            var handled = false
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                actionId == EditorInfo.IME_ACTION_NEXT ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                binding.searchTextView.hideKeyboard()
                handled = true
            }
            handled
        }

        userOnboardingViewModel.clubDetailsUpdateResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<ClubDetailsResponse> -> {
                    graduationInfoAdded = true
                    startActivity(HomeActivity.getIntent(requireActivity()))
                    requireActivity().finish()
                }
                is Loading -> {
                }
                is Failed -> {
                }

                else -> {}
            }
        }

        userOnboardingViewModel.onboardUserResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<MeResponse> -> {
                    binding.progressBar.visibility= View.GONE
                    AppsFlyerLib.getInstance().logEvent(requireContext(), "af_profile_creation", null);
                    graduationInfoAdded = true
                    (requireActivity() as? UserOnBoardingActivity)?.let { onboardingActivity ->
                        onboardingActivity.saveMeData(it.data)
                        onboardingActivity.logRegistrationEvent = true

                    }
                }
                is Loading -> {
                    binding.progressBar.visibility= View.VISIBLE
                }
                is Failed -> {
                    binding.continueButton.isEnabled = true
                }

                else -> {

                }
            }
        }

        userOnboardingViewModel.instituteListResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<InstitutionListResponse>> -> {
                    binding.progressBar.visibility= View.GONE

                    val instituteList = it.data.getContentIfNotHandled()?.institute?.toMutableList()
                    instituteList?.let {
                        hidEmptySearchView()
                        OnboardingUtils.getUserAddedGraduationInfo()?.institute?.let { institue ->
                            if (institue.instituteId.isNullOrEmpty())
                                instituteList.add(
                                    0,
                                    InstituteInfo(
                                        institue.instituteId,
                                        institue.name,
                                        null,
                                        "1",
                                        null,
                                        null
                                    )
                                )
                        }
                        adapter = AllInstituteListAdapter(
                            requireContext(),
                            instituteList,
                            OnboardingUtils.getUserAddedGraduationInfo()?.institute,
                            object : AllInstituteListAdapter.OnItemClickListener<InstituteInfo> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: InstituteInfo
                                ) {
                                    onInstituteSelected(data)
                                }
                            })
                        binding.rvInstitutionList.adapter = adapter
                    }

                }
                is Loading -> {
                    binding.progressBar.visibility= View.VISIBLE
                }

                is Failed -> {

                }

                else -> {}
            }
        }

    }

    val newInstituteAddedListener = object : AddNewInstituteBottomsheet.NewInstituteAddedListener {
        override fun onNewInstituteAdded(institute: InstituteInfo) {
            userOnboardingViewModel.addCustomInstitute = true
            onInstituteSelected(institute)
            onboardUser()
        }

    }


    fun onInstituteSelected(institute: InstituteInfo) {
        userOnboardingViewModel.setSelectedInstituteName(
            Institute(
                institute._id,
                institute.name,
                null,
                null
            )
        )
        OnboardingUtils.saveUserAddedGraduationInfo(
            GraduationInfo(
                userOnboardingViewModel.selectedInstitute,
                userOnboardingViewModel.graduationStatus
            )
        )
        adapter?.updateSelectedInstitute(institute)
        enableContinueButtonIfApt()
    }

    fun resetSelectedInstitute(){
        userOnboardingViewModel.setSelectedInstituteName(null)
        adapter?.updateSelectedInstitute(null)
        OnboardingUtils.clearUserAddedGraduationInfo()
        enableContinueButtonIfApt()
    }


    private fun showEmptySearchView() {
        binding.emptyCollegeSearchResultIv.visibility = View.VISIBLE
        binding.rvInstitutionList.visibility = View.GONE
        binding.continueButtonContainer.visibility = View.GONE
        binding.addSchoolContainer.visibility = View.GONE
        binding.searchResultHeader.visibility = View.GONE
        binding.clearSearch.visibility = View.GONE
    }

    private fun hidEmptySearchView() {
        enableContinueButtonIfApt()
        binding.addSchoolContainer.visibility = View.VISIBLE
        binding.searchResultHeader.visibility = View.VISIBLE
        binding.rvInstitutionList.visibility = View.VISIBLE
        binding.clearSearch.visibility = View.VISIBLE
        binding.emptyCollegeSearchResultIv.visibility = View.GONE
    }

    @ExperimentalCoroutinesApi
    @CheckResult
    fun EditText.textChanges(): Flow<CharSequence?> {
        return callbackFlow<CharSequence?> {
            val listener = object : TextWatcher {
                override fun afterTextChanged(s: Editable?) = Unit
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) = Unit

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    resetSelectedInstitute()
                    trySend(s)
                }
            }
            addTextChangedListener(listener)
            awaitClose { removeTextChangedListener(listener) }
        }.onStart { }
    }

    private fun EditText.hideKeyboard(
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(AnalyticsApi::class.java)?.track(
            context,
            Constants.Analytics.REPLY_TO_CHAT
        )
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as
                InputMethodManager
        imm.hideSoftInputFromWindow(this.windowToken, 0)
    }

    fun AddNewInstitueDialogBox() {
        fragmentManager?.let {
            AddNewInstituteBottomsheet(
                binding.searchTextView.text.toString(),
                newInstituteAddedListener
            ).show(
                it, AddNewInstituteBottomsheet::class.simpleName
            )
        }
    }

    fun View.showKeyboard() {
        this.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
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