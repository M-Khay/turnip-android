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
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.InstituteInfo
import kotlinx.android.synthetic.main.bottomsheet_add_new_institute.*
import kotlinx.android.synthetic.main.bottomsheet_add_new_institute.searchTextView
import kotlinx.android.synthetic.main.fragment_add_graduation_info.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*


class AddNewInstituteBottomsheet(
    val insituteName: String,
    val newInstituteAddedListener: NewInstituteAddedListener
) :
    BottomSheetDialogFragment() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_add_new_institute, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireListener()
    }

    private fun wireListener() {
        searchTextView.textChanges().debounce(50)
            .onEach { searchText ->
                add_institute_button.isEnabled = searchText.isNullOrBlank().not()
            }
            .launchIn(lifecycleScope)

        add_institute_button.setOnClickListener {
            newInstituteAddedListener.onNewInstituteAdded(
                InstituteInfo(
                    null,
                    searchTextView.text.toString(),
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
        context?.showKeyboard(searchTextView)
        searchTextView.setText(insituteName)
        searchTextView.setSelection(insituteName.length)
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