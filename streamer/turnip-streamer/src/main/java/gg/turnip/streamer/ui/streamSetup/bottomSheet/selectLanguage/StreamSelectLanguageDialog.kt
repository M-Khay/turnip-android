package gg.turnip.streamer.ui.streamSetup.bottomSheet.selectLanguage

import android.os.Bundle
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.BottomsheetSelectLanguageBinding
import gg.turnip.streamer.ui.streamSetup.gameSelect.Languages

class StreamSelectLanguageDialog : BottomSheetDialogFragment(R.layout.bottomsheet_select_language) {

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    val mBinding : BottomsheetSelectLanguageBinding by viewBinding(BottomsheetSelectLanguageBinding::bind)

    lateinit var languagesList: List<Languages>

    interface StreamSelectLanguageContract {
        fun setSelectedLanguage(language: Languages)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpAdapter()
    }

    private fun setUpAdapter() {
        if (this::languagesList.isInitialized.not()) {
            return
        }
        mBinding.rvLanguages.layoutManager = LinearLayoutManager(
            requireContext()
        )
        mBinding.rvLanguages.itemAnimator = null

        val positionToSelect = sharedViewModel.getSelectedLanguage()?.let {
            languagesList.indexOf(it)
        } ?: 0

        val languageAdapter =
            SelectLanguageAdapter(languagesList, requireContext(), positionToSelect) {
                sharedViewModel.setSelectedLanguage(it)
                dismiss()
            }
        mBinding.rvLanguages.adapter = languageAdapter
    }

    companion object {

        fun newInstance(
            languageList: List<Languages>
        ): StreamSelectLanguageDialog =
            StreamSelectLanguageDialog().apply {
                arguments = Bundle().apply {
                    languagesList = languageList
                }
            }
    }

}