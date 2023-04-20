package gg.turnip.android.ui.onBoarding.bottomsheet

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.InstituteInfo
import kotlinx.android.synthetic.main.bottomsheet_add_new_institute.*


class AddNewInstituteBottomsheet(
    val insituteName: String,
    val institutionSelectListener: AllInstitutionBottomSheet.InstitutionSelectListener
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
        add_institute_button.setOnClickListener {
            institutionSelectListener.onInstitutionSelected(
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

}