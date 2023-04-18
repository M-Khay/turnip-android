package gg.turnip.android.ui.onBoarding.bottomsheet

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.annotation.CheckResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.InstituteInfo
import gg.turnip.android.network.data.onboarding.InstitutionListResponse
import gg.turnip.android.ui.onBoarding.UserOnboardingViewModel
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.bottomsheet_all_institution_list.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*

class AllInstitutionBottomSheet(val institutionSelectListener: InstitutionSelectListener) :
    BottomSheetDialogFragment() {
    var adapter: AllInstituteListAdapter? = null
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })


    companion object {
        val TAG = AllInstitutionBottomSheet::javaClass.name
    }

    interface InstitutionSelectListener {
        fun onInstitutionSelected(instituteName: InstituteInfo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_all_institution_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireObserver()
        wireListener()
        userOnboardingViewModel.getInstituteList(requireContext(), "")
    }

    private fun wireListener() {
        searchTextView.textChanges().debounce(400)
            .onEach { searchText ->
                if (searchText.isNullOrBlank().not()) {
                    userOnboardingViewModel.getInstituteList(
                        requireContext(),
                        searchText.toString()
                    )
                }
            }
            .launchIn(lifecycleScope)
    }

    private fun wireObserver() {
        userOnboardingViewModel.instituteListResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<InstitutionListResponse> -> {
                    onboardingProgressBar.visibility = View.GONE
                    adapter = AllInstituteListAdapter(
                        requireContext(),
                        it.data.institute,
                        OnboardingUtils.getUserAddedGraduationInfo()?.institute,
                        object : AllInstituteListAdapter.OnItemClickListener<InstituteInfo> {
                            override fun onItemClick(
                                view: View?,
                                position: Int,
                                data: InstituteInfo
                            ) {
                                institutionSelectListener.onInstitutionSelected(data)
                                dismiss()
                            }

                        })
                    rv_institution_list.adapter = adapter
                }
                is Loading -> {
                    onboardingProgressBar.visibility = View.VISIBLE
                }

                is Failed -> {
                    onboardingProgressBar.visibility = View.GONE

                }

            }
        }
    }

    private fun setupView() {
        rv_institution_list.layoutManager = LinearLayoutManager(requireContext())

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
                    trySend(s)
                }
            }
            addTextChangedListener(listener)
            awaitClose { removeTextChangedListener(listener) }
        }.onStart { }
    }

}