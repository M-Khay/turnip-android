package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.utils.ui.MarginItemDecoration
import kotlinx.android.synthetic.main.fragment_stream_game_select.*

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class StreamerGameSelectFragment : Fragment() {

    private lateinit var viewModel: StreamerGameSelectViewModel
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stream_game_select, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(StreamerGameSelectViewModel::class.java)

        viewModel.moodBeforeGame.observe(viewLifecycleOwner, Observer {
            if (it != null)
                showStreamOptions(it)
        })


        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            val streamDescParam = StreamDescParam(
                "PubG",
                "Hindi",
                "Solo",
                "Relaxed"
            )
            sharedViewModel.streamDescParam.postValue(streamDescParam)
            findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamDescFragment)
        }
    }


    private fun showStreamOptions(streamOptions: GameSetupStreamOptionsResponse) {
        try {
            /**
             * mood - Mood setup
             * */
            val moods = streamOptions.data.attributes.moods
            if (rvMood.adapter == null) {
                val spanCountForMood = if (moods.size > 3) (moods.size / 3).toInt() else 1
                rvMood.layoutManager = StaggeredGridLayoutManager(
                    spanCountForMood,
                    LinearLayoutManager.HORIZONTAL
                )
                rvMood.itemAnimator = null
                rvMood.adapter =
                    StreamerMoodBeforeGameAdapter(
                        moods,
                        requireContext()
                    )
                rvMood.isNestedScrollingEnabled = true

                if (moods.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/
            }

            /**
             * Team Options setup
             * */
            val teamOptions = streamOptions.data.attributes.teamOptions
            val spanCountForTeamOptions =
                if (teamOptions.size > 3) (teamOptions.size / 3).toInt() else 1
            if (rvTeamOption.adapter == null) {
                rvTeamOption.layoutManager = StaggeredGridLayoutManager(
                    spanCountForTeamOptions,
                    LinearLayoutManager.HORIZONTAL
                )
                rvTeamOption.itemAnimator = null
                rvTeamOption.adapter =
                    StreamerTeamOptionsAdapter(
                        teamOptions,
                        requireContext()
                    )
                rvTeamOption.isNestedScrollingEnabled = true

                if (teamOptions.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/
            }

            /**
             * Language setup
             * */
            val languages = streamOptions.data.attributes.languages
            val spanCountForLanguages = if (languages.size > 3) (languages.size / 3).toInt() else 1
            if (rvLanguages.adapter == null) {
                rvLanguages.layoutManager = StaggeredGridLayoutManager(
                    spanCountForLanguages,
                    LinearLayoutManager.HORIZONTAL
                )
                rvLanguages.itemAnimator = null
                rvLanguages.adapter =
                    StreamerLanguageAdapter(
                        languages,
                        requireContext()
                    )
                rvLanguages.isNestedScrollingEnabled = true

                if (languages.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/
            }

            val games = streamOptions.data.attributes.games
            if (rvGameList.adapter == null) {
                this.rvGameList.layoutManager = GridLayoutManager(
                    requireContext(),
                    2
                )
                rvGameList.itemAnimator = null
                rvGameList.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.twelve_dp).toInt()
                    )
                )
                rvGameList.adapter =
                    StreamerGameListAdapter(
                        games,
                        requireContext()
                    )
                rvGameList.isNestedScrollingEnabled = true

                if (games.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/

                if (games.size > 8) {
                    tvMoreGames.visibility = View.VISIBLE
                }
            }


        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
