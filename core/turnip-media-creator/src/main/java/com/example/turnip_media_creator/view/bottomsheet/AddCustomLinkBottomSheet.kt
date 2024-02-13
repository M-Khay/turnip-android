package com.example.turnip_media_creator.view.bottomsheet

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.widget.doOnTextChanged
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.example.turnip_media_creator.databinding.BottomsheetAddCustomLinkBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddCustomLinkBottomSheet(val customLinkAddedListener: OnCustomLinkAddedListener) :
    BottomSheetDialogFragment(R.layout.bottomsheet_add_custom_link) {

    private var enteredUrl: String? = null

    val mBinding : BottomsheetAddCustomLinkBinding by viewBinding(BottomsheetAddCustomLinkBinding::bind)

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
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        mBinding.fieldUrlValue.requestFocus()
        mBinding.fieldUrlValue.showKeyboard()

    }

    private fun wireListeners() {
        mBinding.addLinkButton.setOnClickListener {
            var fieldCustomTextValue = mBinding.fieldCustomTextValue.text.toString()
            if (mBinding.fieldCustomTextValue.text.toString().isEmpty()) {
                fieldCustomTextValue = "Link"
            }
            customLinkAddedListener.onCustomLinkAdded(
                CustomLinkStickerMetaData(
                    mBinding.fieldUrlValue.text.toString(),
                    fieldCustomTextValue
                )
            )
            dismiss()

        }

        mBinding.fieldUrlValue.doOnTextChanged { text, start, before, count ->

            try {
                if ((text?.get(start)?.toString() ?: " ") == " ") {
                    enteredUrl = text?.toString()?.replaceFirst(" ", "")
                    mBinding.fieldUrlValue.setText(enteredUrl)
                    mBinding.fieldUrlValue.setSelection(enteredUrl?.length ?: 0)
                } else {
                    enteredUrl = text.toString()
                }
            } catch (exception: Exception) {
                enteredUrl = text.toString()
            }
            updateButtonState()

        }
        mBinding.fieldCustomTextValue.doOnTextChanged { _, _, _, _ ->
            updateButtonState()
        }

    }

    private fun updateButtonState() {
        mBinding.addLinkButton.isEnabled =
            (mBinding.fieldUrlValue.text.isNullOrEmpty()).not() && isValidLink()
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