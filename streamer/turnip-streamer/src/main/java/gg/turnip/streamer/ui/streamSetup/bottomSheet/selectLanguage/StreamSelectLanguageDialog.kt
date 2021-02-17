package gg.turnip.streamer.ui.streamSetup.bottomSheet

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames.StreamMoreGamesAdapter
import gg.turnip.streamer.ui.streamSetup.gameSelect.Games
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.bottomsheet_more_games.*

class StreamSelectLanguageDialog  : BottomSheetDialogFragment() {
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_select_language, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
//        if (sharedViewModel.moreGames != null) {
//            val list =
//                sharedViewModel.moreGames
//            if (list.isNotEmpty()) showMoreGames(list) else emptyState.visibility =
//                View.VISIBLE
//        }

        rlMore.setOnClickListener {
            Log.e("-----", tvAppName.text.toString())
            tvAppName.text.apply {
                if (this.toString() == context?.resources?.getString(R.string.more)) {
                    tvAppName.text = context?.resources?.getString(R.string.less)
                    rvAllApps.visibility= View.VISIBLE
                } else {
                    tvAppName.text = context?.resources?.getString(R.string.more)
                    rvAllApps.visibility= View.GONE
                }
            }

        }

    }
}