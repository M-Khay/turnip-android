package gg.turnip.android.ui.onBoarding.bottomsheet

import android.app.Dialog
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
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApi
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.InstituteInfo
import gg.turnip.android.network.data.onboarding.InstitutionListResponse
import gg.turnip.android.ui.onBoarding.UserOnboardingViewModel
import gg.turnip.android.util.OnboardingUtils
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.android.synthetic.main.bottomsheet_all_institution_list.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*


class AllInstitutionBottomSheet(val institutionSelectListener: InstitutionSelectListener) :
    BottomSheetDialogFragment() {
    var adapter: AllInstituteListAdapter? = null
    val userOnboardingViewModel: UserOnboardingViewModel by viewModels({ requireActivity() })


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener {
            val dialog = it as BottomSheetDialog
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)?.apply {
                resources.displayMetrics.run {
                    dialog.behavior.peekHeight = (this.heightPixels * .60).toInt()
                }
                this.parent.parent.requestLayout()
                val behavior = BottomSheetBehavior.from(this)
                behavior.isFitToContents = true
                behavior.halfExpandedRatio = 0.6f
            }
        }
        return dialog
    }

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
//        userOnboardingViewModel.getInstituteList(requireActivity(), "")
    }

    private fun wireListener() {
        cancelSearch.setOnClickListener {
            dismiss()
        }
        searchTextView.textChanges().debounce(400)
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

        searchTextView.setOnEditorActionListener { v, actionId, event ->
            var handled = false
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                actionId == EditorInfo.IME_ACTION_NEXT ||
                actionId == EditorInfo.IME_ACTION_DONE
            ) {
                searchTextView.hideKeyboard()
                handled = true
            }
            handled
        }

    }

    private fun showEmptySearchView() {
        emptySearchTV.visibility = View.VISIBLE
        emptySearchIV.visibility = View.VISIBLE
        rv_institution_list.visibility = View.GONE
    }

    private fun hidEmptySearchView() {
        rv_institution_list.visibility = View.VISIBLE
        emptySearchTV.visibility = View.GONE
        emptySearchIV.visibility = View.GONE
    }

    private fun wireObserver() {
        userOnboardingViewModel.instituteListResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<InstitutionListResponse>> -> {
                    onboardingProgressBar.visibility = View.GONE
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
                                        "1 member",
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
                                    institutionSelectListener.onInstitutionSelected(data)
                                    dismiss()
                                }

                            },
                            object : AllInstituteListAdapter.OnItemClickListener<Any?> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: Any?
                                ) {
                                    AddNewInstitueDialogBox()
                                    dismiss()
                                }

                            })
                        rv_institution_list.adapter = adapter
                    }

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
        searchTextView.requestFocus()
        rv_institution_list.layoutManager = LinearLayoutManager(requireContext())
        showEmptySearchView()
    }


    fun AddNewInstitueDialogBox() {
        fragmentManager?.let {
            AddNewInstituteBottomsheet(
                searchTextView.text.toString(),
                institutionSelectListener
            ).show(
                it, AddNewInstituteBottomsheet::class.simpleName
            )
        }
        dismiss()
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

}