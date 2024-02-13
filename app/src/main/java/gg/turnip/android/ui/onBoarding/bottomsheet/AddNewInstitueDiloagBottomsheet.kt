package gg.turnip.android.ui.onBoarding.bottomsheet

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.annotation.CheckResult
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.android.databinding.BottomsheetAddNewInstituteBinding
import gg.turnip.android.network.data.onboarding.InstituteInfo
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart


class AddNewInstituteBottomsheet(
    val insituteName: String,
    val newInstituteAddedListener: NewInstituteAddedListener
) :
    BottomSheetDialogFragment() {


    val mBinding : BottomsheetAddNewInstituteBinding by viewBinding(
        BottomsheetAddNewInstituteBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireListener()
    }

    private fun wireListener() {
        mBinding.searchTextView.textChanges().debounce(50)
            .onEach { searchText ->
                mBinding.addInstituteButton.isEnabled = searchText.isNullOrBlank().not()
            }
            .launchIn(lifecycleScope)

        mBinding.addInstituteButton.setOnClickListener {
            newInstituteAddedListener.onNewInstituteAdded(
                InstituteInfo(
                    null,
                    mBinding.searchTextView.text.toString(),
                    null,
                    "1 member",
                    null,
                    null
                )
            )
            dismiss()
        }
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

    private fun setupView() {
        context?.showKeyboard(mBinding.searchTextView)
        mBinding.searchTextView.setText(insituteName)
        mBinding.searchTextView.setSelection(insituteName.length)
    }

    private fun Context.showKeyboard(editText: EditText) {
        val inputMethodManager: InputMethodManager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.toggleSoftInputFromWindow(
            editText.applicationWindowToken,
            InputMethodManager.SHOW_IMPLICIT, 0
        )
        editText.requestFocus()
    }

    interface NewInstituteAddedListener {
        fun onNewInstituteAdded(instituteName: InstituteInfo)
    }

}