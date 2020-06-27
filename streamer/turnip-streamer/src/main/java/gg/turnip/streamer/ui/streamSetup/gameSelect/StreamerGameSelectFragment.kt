package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.os.Bundle
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames.StreamMoreGamesDialog
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.ui.MarginItemDecoration
import kotlinx.android.synthetic.main.bottom_buttons_layout.*
import kotlinx.android.synthetic.main.fragment_stream_game_select.*


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class StreamerGameSelectFragment : Fragment() {

    private lateinit var viewModel: StreamerGameSelectViewModel
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var streamDescParam = StreamDescParam(
        "PubG",
        "Hindi",
        "Solo",
        "Relaxed"
    )
    private val dialog =
        StreamMoreGamesDialog()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stream_game_select, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //changing status bar color
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)


        showLoadingUI(true)  //loader

        viewModel = ViewModelProvider(this).get(StreamerGameSelectViewModel::class.java)

        viewModel.moodBeforeGame.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            if (it != null)
                showStreamOptions(it)
        })

        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            sharedViewModel.streamDescParam.postValue(streamDescParam)
            findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamDescFragment)
        }

        tvMoreGames.setOnClickListener {
            if (!dialog.isVisible) dialog.show(requireActivity().supportFragmentManager, dialog.tag)
        }

        /**
         * request for medata and save it to shared viewmodel
         * */
        if (AuthUtils.isUserTokenPresent()) {
            sharedViewModel.meData(AuthUtils.getAccessToken())
        }
    }

    private fun setMoodChips(moods: ArrayList<Moods>) {
        for (moodChip in moods) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = moodChip?.emoji + " " + moodChip?.text
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    streamDescParam.mood = mChip.text.toString()
                }
            }
            chipsMood.addView(mChip)
            if (moodChip == moods[0]) {
                mChip.isChecked = true
            }

        }
    }

    private fun setTeamOptionsChips(teamOptions: ArrayList<String>) {
        for (teamOption in teamOptions) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = teamOption
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    streamDescParam.team = mChip.text.toString()
                }
            }
            chipsTeamOptions.addView(mChip)

            if (teamOption == teamOptions[0]) {
                mChip.isChecked = true
            }
        }
    }

    private fun setLanguages(languages: ArrayList<String>) {
        for (language in languages) {
            val mChip: Chip =
                layoutInflater.inflate(R.layout.item_chip, null, false) as Chip
            mChip.text = language
            val paddingDp = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 12f,
                resources.displayMetrics
            ).toInt()
            mChip.run {
                setPadding(paddingDp, 0, paddingDp, 0)
                setOnClickListener {
                    streamDescParam.language = mChip.text.toString()
                }
            }
            chipsLanguages.addView(mChip)
            if (language == languages[0]) {
                mChip.isChecked = true
            }
        }
    }

    private fun showStreamOptions(streamOptions: GameSetupStreamOptionsResponse) {
        try {
            showLoadingUI(false)  //loader

            /**
             * mood - Mood setup
             * */
            val moods = streamOptions.data.moods
            setMoodChips(moods)

            /**
             * Team Options setup
             * */
            val teamOptions = streamOptions.data.teamOptions
            setTeamOptionsChips(teamOptions)

            /**
             * Language setup
             * */
            val languages = streamOptions.data.languages
            setLanguages(languages)

            /**
             * Games Grid
             * */
            val games = streamOptions.data.games

            /**
             * sharing game list so more games bottomsheet could access it
             * */
            sharedViewModel.sharedGames.postValue(games)

            /*  var gamesToShow = games
              if (games.size > 8) {
                  //slice first 8 games
                  gamesToShow = games.slice(0..7) as ArrayList<Games>
                  tvMoreGames.visibility = View.VISIBLE
              }
  */
            if (rvGameList.adapter == null) {
                this.rvGameList.layoutManager = GridLayoutManager(
                    requireContext(),
                    3
                )
                rvGameList.itemAnimator = null
                rvGameList.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.ten_dp).toInt(), true
                    )
                )

                val streamerGameListAdapter = StreamerGameListAdapter(
                    games,
                    requireContext(),
                    requireActivity().supportFragmentManager
                )
                rvGameList.adapter = streamerGameListAdapter
                streamerGameListAdapter.setListener(object : StreamerGameListAdapter.GameListener {
                    override fun onClick(_game: Games?) {
                        //selected game
                        streamDescParam.game = _game!!.title
                        sharedViewModel.selectedGame= _game
                        sharedViewModel.selectedGamePackageName = _game?.packageName
                    }

                    override fun onGameNotInstalled(_game: Games?) {
                        sharedViewModel.gamePackageName!!.postValue(_game!!.packageName)
                    }
                })
                rvGameList.isNestedScrollingEnabled = true

                if (games.isNotEmpty()) {
                    /**
                     * show games
                     * */
                } //else /** empty state*/

            }


        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    private fun showLoadingUI(isLoading: Boolean) {
        if (isLoading) {
            llProgressBar.visibility = View.VISIBLE
            nestedScrollView.visibility = View.GONE
            btnNext.visibility = View.GONE
            btnBack.visibility = View.GONE
        } else {
            llProgressBar.visibility = View.GONE
            nestedScrollView.visibility = View.VISIBLE
            btnBack.visibility = View.VISIBLE
            btnNext.visibility = View.VISIBLE
        }

    }
}
