package gg.turnip.streamer.ui.streamSetup.bottomSheet

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.StreamerOverlayWidgetFragment

class AdditionalPermissionRationalBottomSheet() : BottomSheetDialogFragment(R.layout.bottomsheet_additional_permission_description) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_additional_permission_description,container,false)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireContext(), theme)
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        return dialog
    }

    @SuppressLint("NewApi")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.give_access_btn).setOnClickListener {
            (parentFragment as? StreamerOverlayWidgetFragment)?.requestAdditionalPermission()
            dismiss()
        }
    }

    companion object {
        fun newInstance() : PermissionDescriptionBottomSheet{
            return PermissionDescriptionBottomSheet()
        }
    }

}