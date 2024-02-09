package gg.turnip.streamer.ui.user.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.streamer.R
import gg.turnip.streamer.databinding.DeleteAccountConfirmationBottomSheetBinding

class DeleteAccountConfirmationBottomSheet : BottomSheetDialogFragment() {

    var onDeleteClickListener: OnClickListener? = null
    var onCancelClickListener: OnClickListener? = null

    val mBinding : DeleteAccountConfirmationBottomSheetBinding by viewBinding(
        DeleteAccountConfirmationBottomSheetBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.delete_account_confirmation_bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        mBinding.deleteButton.setOnClickListener {
            this.isCancelable = false;
            mBinding.deleteButton.isClickable = false
            mBinding.cancelButton.isClickable = false

            onDeleteClickListener?.onClick(it)

        }
        mBinding.cancelButton.setOnClickListener {
            onCancelClickListener?.onClick(it)
            dismiss()
        }
    }

    private fun setupUI() {
        val userProfileImage = AuthPrefsUtil.getPrimaryClubIcon()
        val userProfileName = AuthPrefsUtil.getPrimaryClubName()

        Glide.with(requireContext()).load(userProfileImage)
            .transform(CenterCrop(), RoundedCorners(56))
            .error(
                Glide.with(requireContext()).load(R.drawable.ic_turnip_icon_rounded)
                    .transform(CenterCrop(), RoundedCorners(56))
            )
            .into(mBinding.profilePicture)
        mBinding.profileName.text = userProfileName

    }

    companion object {
        fun newInstance(
            onDeleteClickListener: OnClickListener,
            onCancelClickListener: OnClickListener
        ) = DeleteAccountConfirmationBottomSheet().apply {
            this.onCancelClickListener = onCancelClickListener
            this.onDeleteClickListener = onDeleteClickListener
        }
    }


}