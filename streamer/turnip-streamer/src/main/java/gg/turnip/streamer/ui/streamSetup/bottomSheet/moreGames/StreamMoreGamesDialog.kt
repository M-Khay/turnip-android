package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.BottomsheetMoreGamesBinding
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games

import gg.turnip.streamer.utils.Constants

import gg.turnip.streamer.utils.Log


class StreamMoreGamesDialog : BottomSheetDialogFragment() {

    val mBinding : BottomsheetMoreGamesBinding by viewBinding(BottomsheetMoreGamesBinding::bind)
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (sharedViewModel.moreGames != null) {
            val list =
                sharedViewModel.moreGames
            if (list.isNotEmpty()) showMoreGames(list) else mBinding.emptyState.visibility =
                View.VISIBLE
        }

        mBinding.rlMore.setOnClickListener {
            Log.e("-----", mBinding.tvAppName.text.toString())
            mBinding.tvAppName.text.apply {
                if (this.toString() == context?.resources?.getString(R.string.more)) {
                    mBinding.tvAppName.text = context?.resources?.getString(R.string.less)
                    showAllApps(sharedViewModel.allInstalledApps())
                    mBinding.rvAllApps.visibility= View.VISIBLE
                } else {
                    mBinding.tvAppName.text = context?.resources?.getString(R.string.more)
                    mBinding.rvAllApps.visibility= View.GONE
                }
            }

        }

    }

    private fun showMoreGames(list: ArrayList<Games>) {
        if (mBinding.rvMoreGames.adapter == null) {
            mBinding.rvMoreGames.layoutManager = LinearLayoutManager(
                requireContext()
            )
            mBinding.rvMoreGames.itemAnimator = null

            mBinding.rvMoreGames.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext(),
                    sharedViewModel.selectedGameFromMoreGames.value
                ) {
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.selectedGameFromMoreGames.postValue(it)
                    dismiss()
                }
            mBinding.rvMoreGames.isNestedScrollingEnabled = true

        }

    }


    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        AnalyticsApiImpl.track(requireContext(), Constants.TRACK_CLOSE_MORE_GAMES)
    }

    private fun showAllApps(list: ArrayList<Games>) {
        if (mBinding.rvAllApps.adapter == null) {
            mBinding.rvAllApps.layoutManager = LinearLayoutManager(
                requireContext()
            )
            mBinding.rvAllApps.itemAnimator = null

            mBinding.rvAllApps.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext(),
                    sharedViewModel.selectedGameFromMoreGames.value
                ) {
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.selectedGameFromMoreGames.postValue(it)
                    dismiss()
                }
            mBinding.rvAllApps.isNestedScrollingEnabled = true

        }
}
}

