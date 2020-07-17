package gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import kotlinx.android.synthetic.main.bottomsheet_more_games.*

class StreamMoreGamesDialog : BottomSheetDialogFragment() {
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_more_games, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
            if (sharedViewModel.featuredGames != null) {
                val list = sharedViewModel.featuredGames.slice(6 until sharedViewModel.featuredGames.size)
                Log.e("---", list.size.toString()+"---"+list.toString())
                if (list.isNotEmpty()) showMoreGames(list as ArrayList<Games>) else emptyState.visibility =
                    View.VISIBLE
            }


        /* if (installedApps.isNotEmpty()) showMoreGames(installedApps) else emptyState.visibility =
             View.VISIBLE*/
    }

    private fun showMoreGames(list: ArrayList<Games>) {
        if (rvMoreGames.adapter == null) {
            rvMoreGames.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvMoreGames.itemAnimator = null
            rvMoreGames.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext()
                ) {
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.gamePackageNameFromInstalledApps.postValue(it.packageName)
                    dismiss()
                }
            rvMoreGames.isNestedScrollingEnabled = true

            if (list.isNotEmpty()) {
                /**
                 * show network Recommendations
                 * */
            } //else /** empty state*/

        }

    }

/* private fun showMoreGames(list: ArrayList<StreamInstalledApp>) {
        if (rvMoreGames.adapter == null) {
            rvMoreGames.layoutManager = LinearLayoutManager(
                requireContext()
            )
            rvMoreGames.itemAnimator = null
            rvMoreGames.adapter =
                StreamMoreGamesAdapter(
                    list,
                    requireContext()
                ) {
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.gamePackageNameFromInstalledApps.postValue(it.packageName)
                    dismiss()
                }
            rvMoreGames.isNestedScrollingEnabled = true

            if (list.isNotEmpty()) {

            }

        }

    }*/
}

