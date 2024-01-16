package com.example.turnip_media_creator.view.bottomsheet

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doOnTextChanged
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_add_custom_link.*
import kotlinx.android.synthetic.main.bottomsheet_add_custom_link.add_link_button

class AddCustomLinkBottomSheet(val customLinkAddedListener: AddCustomLinkBottomSheet.OnCustomLinkAddedListener) :
    BottomSheetDialogFragment() {
    private var enteredUrl: String? = null

    companion object {
        val TAG = this.javaClass.name
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_add_custom_link, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        field_url_value.requestFocus()
        field_url_value.showKeyboard()

    }

    private fun wireListeners() {
        add_link_button.setOnClickListener {
            var fieldCustomTextValue = field_custom_text_value.text.toString()
            if (field_custom_text_value.text.toString().isEmpty()) {
                fieldCustomTextValue = "Link"
            }
            customLinkAddedListener.onCustomLinkAdded(
                CustomLinkStickerMetaData(
                    field_url_value.text.toString(),
                    fieldCustomTextValue
                )
            )
            dismiss()

        }

        field_url_value.doOnTextChanged { text, start, before, count ->

            try {
                if ((text?.get(start)?.toString() ?: " ") == " ") {
                    enteredUrl = text?.toString()?.replaceFirst(" ", "")
                    field_url_value.setText(enteredUrl)
                    field_url_value.setSelection(enteredUrl?.length ?: 0)
                } else {
                    enteredUrl = text.toString()
                }
            } catch (exception: Exception) {
                enteredUrl = text.toString()
            }
            updateButtonState()

        }
        field_custom_text_value.doOnTextChanged { _, _, _, _ ->
            updateButtonState()
        }

    }

    private fun updateButtonState() {
        add_link_button.isEnabled =
            (field_url_value.text.isNullOrEmpty()).not() && isValidLink()
    }

    private fun isValidLink(): Boolean {
        var result = false
        enteredUrl?.let {
            val input: String = it

            var reg =
                Regex("([a-zA-Z0-9]+://)?([a-zA-Z0-9_]+:[a-zA-Z0-9_]+@)?([a-zA-Z0-9.-]+\\.[A-Za-z]{2,4})(:[0-9]+)?(/.*)?")
            if (reg.containsMatchIn(input)) {
                result = true
            }
            val parts = input.split("\\s+".toRegex()).toTypedArray()
            for (item in parts) {
                if (Patterns.WEB_URL.matcher(input).matches()) {
                    result = true
                    break
                }
            }
        }

        return result

    }

    fun View.showKeyboard() {
        this.requestFocus()
        val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
    }

    interface OnCustomLinkAddedListener {
        fun onCustomLinkAdded(data: CustomLinkStickerMetaData)
    }

}