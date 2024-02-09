package gg.turnip.streamer.ui.streamSetup.gameSelect

import android.content.DialogInterface
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.FragmentStreamGameSelectBinding
import gg.turnip.streamer.ui.streamSetup.bottomSheet.StreamGameInstallDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.moreGames.StreamMoreGamesDialog
import gg.turnip.streamer.ui.streamSetup.bottomSheet.selectLanguage.StreamSelectLanguageDialog
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.InstalledAppInfo
import gg.turnip.streamer.utils.ui.MarginItemDecoration
import java.util.Locale


/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class StreamerGameSelectFragment() : BaseNavFragment() {

    private lateinit var viewModel: StreamerGameSelectViewModel
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    val mBinding : FragmentStreamGameSelectBinding by viewBinding(FragmentStreamGameSelectBinding::bind)
    private var streamDescParam = StreamDescParam()

    private val bubbleDisappearingNotificationDevices = listOf<String>("xiaomi", "oppo")
    private val dialogStreamMoreGames =
        StreamMoreGamesDialog()
    private val dialogGameNotInstalled =
        StreamGameInstallDialog()
    private var dialogSelectLanguage: StreamSelectLanguageDialog? = null

    private var streamerGameListAdapter: StreamerGameListAdapter? = null



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        logAnalytics()


        mBinding.setupFooter.findViewById<TextView>(R.id.create_bt).text = resources.getString(R.string.next_stream_info_text)


        if (bubbleDisappearingNotificationDevices.contains(Build.MANUFACTURER.toLowerCase(Locale.ROOT))){
            mBinding.notification.visibility = View.VISIBLE
        }
        configureUI()
        wireObservers()
        wireListeners()
    }

    private fun logAnalytics() {
        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.STREAM_SETUP,
            Constants.PROP_GAME_SELECTION
        )
        AnalyticsApiImpl.trackOnFirebase(requireContext(),Constants.FA_SETUP_STREAM,null)
        AnalyticsApiImpl.trackOnFacebook(requireContext(),Constants.FA_SETUP_STREAM)
    }

    private fun wireListeners() {
        mBinding.notification.setOnClickListener {

            when(Build.MANUFACTURER.toLowerCase(Locale.ROOT)){
                "oppo"->{
                    val packageName = "com.coloros.phonemanager"
                    val title = context?.getString(R.string.bubble_disappearing_title)
                    val message = context?.getString(R.string.bubble_disappearing_desc_oppo)
                    showAlertDialog(title, message,packageName)
                }
                "xiaomi"->{
                    val packageName = "com.miui.securitycenter"
                    val title = context?.getString(R.string.bubble_disappearing_title)
                    val message = context?.getString(R.string.bubble_disappearing_desc_xiaomi)
                    showAlertDialog(title, message,packageName)

                }
            }


        }

    }

    private fun showAlertDialog(title :String?,  message: String? , packageName : String) {
        val alert = android.app.AlertDialog.Builder(
            requireContext(),
            android.R.style.Theme_DeviceDefault_Light_Dialog_Alert
        )
            .setTitle(title)
            .setCancelable(true)
            .setMessage(message)
            .setNegativeButton(R.string.read_faq_text,
                DialogInterface.OnClickListener { dialog, which ->
                    findNavController().navigate(R.id.action_StreamGameSelectFragment_to_FAQFragment)
                })

            .setPositiveButton(
                R.string.enable_now_text,
                DialogInterface.OnClickListener { dialog, which ->
                    try {
                        val intent =
                            context?.packageManager?.getLaunchIntentForPackage(packageName)
                        startActivity(intent)
                    }catch (exception : java.lang.Exception){

                    }
                })
            .create()
        alert.show()

        val positiveButton = alert.getButton(DialogInterface.BUTTON_POSITIVE)
        positiveButton?.setTextColor(resources.getColor(R.color.colorTurnipGreen))
        val negativeButton = alert.getButton(DialogInterface.BUTTON_NEGATIVE)
        negativeButton?.setTextColor(resources.getColor(R.color.colorTurnipGreen))

    }



    override fun onResume() {
        super.onResume()
        App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()

    }

    private fun configureUI() {
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)

        showLoadingUI(true)  //loader

        mBinding.setupFooter.findViewById<TextView>(R.id.create_bt).setOnClickListener {
            if (InstalledAppInfo.isAppAlreadyInstalled(
                    requireContext(),
                    sharedViewModel.selectedGamePackageName.value.toString()
                )
            ) {// pass to next
                AnalyticsApiImpl.track(
                    requireContext(),
                    Constants.TRACK_CLICK_NEXT + Constants.TRACK_GAME_SELECTION
                )
                sharedViewModel.streamDescParam.postValue(streamDescParam)
                sharedViewModel.streamTitle = null
                sharedViewModel.streamDescription = null
                if (findNavController().currentDestination?.id == R.id.StreamGameSelectFragment)
                    findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamDescFragment)
            } else {
                //Game not installed
                sharedViewModel.streamDescParam.postValue(streamDescParam)
                if (!dialogGameNotInstalled.isVisible) {
                    if (findNavController().currentDestination?.id == R.id.StreamGameSelectFragment) {
                        findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamGameInstallDialog)
                    } else if (findNavController().currentDestination?.id == R.id.StreamMoreGamesDialog) {
                        findNavController().navigate(R.id.action_StreamMoreGamesDialog_to_StreamGameInstallDialog)
                    }
                }

            }

        }

        mBinding.tvMoreGames.setOnClickListener {
            AnalyticsApiImpl.track(requireContext(), Constants.TRACK_OPEN_MORE_GAMES)
            if (!dialogStreamMoreGames.isVisible && findNavController().currentDestination?.id == R.id.StreamGameSelectFragment) {
                if (findNavController().currentDestination?.id == R.id.StreamGameSelectFragment)
                    findNavController().navigate(R.id.action_StreamGameSelectFragment_to_StreamMoreGamesDialog)
            }
        }


        mBinding.languageOptions.setOnClickListener {
            dialogSelectLanguage?.show(
                childFragmentManager, tag
            )
        }
        mBinding.btnBack.setOnClickListener {
            requireActivity().onBackPressed()
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_BACK + Constants.TRACK_GAME_SELECTION
            )
        }


    }

    private fun wireObservers() {
        viewModel = ViewModelProvider(this).get(StreamerGameSelectViewModel::class.java)

        viewModel.moodBeforeGame.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            if (it != null)
                showStreamOptions(it)
        })

        sharedViewModel.selectedGameFromMoreGames.observe(viewLifecycleOwner, Observer {
            when {
                it != null -> {
                    mBinding.tvMoreGames.text =
                        it.title
                    if (it.drawableImage == null) Glide.with(this)
                        .asBitmap()
                        .load(it.iconUrl)
                        //.centerCrop()
                        .circleCrop()
                        .into(object : CustomTarget<Bitmap>() {
                            override fun onResourceReady(
                                resource: Bitmap,
                                transition: Transition<in Bitmap>?
                            ) {
                                setMoreGameDrawableIconLeft(resource)
                            }

                            override fun onLoadCleared(placeholder: Drawable?) {
                            }
                        }) else {
                        setMoreGameDrawableIconLeft(
                            Config.getCroppedBitmap(Config.getBitmapFromDrawable(it.drawableImage))!!
                        )
                    }
                    streamDescParam.game = it.title
                    sharedViewModel.selectedGamePackageName.postValue(it.packageName)
                    sharedViewModel.selectedGame.postValue(
                        it
                    )
                    streamerGameListAdapter?.unCheckGames()
                    streamerGameListAdapter?.notifyDataSetChanged()
                }
                else -> {
                    mBinding.tvMoreGames.text =
                        requireContext().resources.getString(R.string.more_games)
                    mBinding.tvMoreGames.setCompoundDrawablesWithIntrinsicBounds(
                        0,
                        0,
                        R.drawable.ic_down,
                        0
                    )

                }
            }
        })

        sharedViewModel.selectedLanguage.observe(viewLifecycleOwner, Observer<Languages> {
            mBinding.languageOptions.text = it.language
            streamDescParam.language = it.language
            AnalyticsApiImpl.track(
                requireContext(), Constants.TRACK_LANGUAGE,
                Property(Constants.LANGUAGE, it.language)
            )
        })
    }

    private fun showMoodOptions(moods: ArrayList<Moods>) {
        val layoutManager = GridLayoutManager(requireContext(), 5)
        mBinding.moodOptions.layoutManager = layoutManager
        val moodOptions = mutableListOf<StreamGameOptionsAdapter.SelectionData>()
        moods.forEach {
            moodOptions.add(
                StreamGameOptionsAdapter.SelectionData(
                    isImage = false,
                    contentText = it.emoji,
                    descText = it.text,
                    activeDrawable = 0,
                    inactiveDrawable = 0
                )
            )
        }
        if (moodOptions.isNotEmpty()) {
            onMoodSelected(("${moodOptions[0].contentText} ${moodOptions[0].descText}"))
        }
        mBinding.moodOptions.adapter = StreamGameOptionsAdapter(
            requireContext(),
            moodOptions,
            object : StreamGameOptionsAdapter.OptionClickListener {
                override fun onSelected(selectionData: StreamGameOptionsAdapter.SelectionData) {
                    onMoodSelected(("${selectionData.contentText} ${selectionData.descText}"))
                }
            },
            0
        )


    }

    private fun onMoodSelected(selection: String) {
        streamDescParam.mood = selection
        AnalyticsApiImpl.track(
            requireContext(), Constants.TRACK_MOOD,
            Property(Constants.MOOD, selection)
        )
    }

    private fun showStreamOptions(streamOptions: GameSetupStreamOptionsResponse) {
        try {
            showLoadingUI(false)  //loader
            /**
             * mood - Mood setup
             * */
            val moods = streamOptions.data.moods
            showMoodOptions(moods)

            /**
             * Team Options setup
             * */
            val teamOptions = streamOptions.data.teamOptions
            showTeamOptions(teamOptions)

            /**
             * Language setup
             * */
            val languages = streamOptions.data.languages_with_locale
            showLanguageOptions(languages)

            /**
             * Games Grid
             * */
            var games = streamOptions.data.games
            sharedViewModel.featuredGames = games
            if (games.size > 6) games =
                games.slice(0..5) as ArrayList<Games>

            //setting up more games and installed apps on top
            sharedViewModel.setMoreGamesIntersectionWithInstalledApps()

            /**
             * sharing game list so more games bottomsheet could access it
             * */
            if (mBinding.rvGameList.adapter == null) {
                mBinding.rvGameList.layoutManager = GridLayoutManager(
                    requireContext(),
                    3
                )
                mBinding.rvGameList.itemAnimator = null
                mBinding.rvGameList.addItemDecoration(
                    MarginItemDecoration(
                        resources.getDimension(R.dimen.eight_dp).toInt(), true
                    )
                )
                var positionToSelect = 0
                if (sharedViewModel.selectedGame.value != null) {
                    positionToSelect = games.indexOf(sharedViewModel.selectedGame.value!!)
                }
                streamerGameListAdapter = StreamerGameListAdapter(
                    games,
                    requireContext(),
                    positionToSelect
                )
                mBinding.rvGameList.adapter = streamerGameListAdapter
                streamerGameListAdapter?.setListener(object : StreamerGameListAdapter.GameListener {
                    override fun onClick(game: Games) {
                        //selected game
                        streamDescParam.game = game.title
                        sharedViewModel.selectedGamePackageName.postValue(game.packageName)
                        sharedViewModel.selectedGameFromMoreGames.postValue(null)
                        sharedViewModel.selectedGame.postValue(game)

                    }
                })
                mBinding.rvGameList.isNestedScrollingEnabled = true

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

    private fun showLanguageOptions(languages: List<Languages>) {
        dialogSelectLanguage =
            StreamSelectLanguageDialog.newInstance(languages)
        var positionToSelect = sharedViewModel.getSelectedLanguage()?.let {
            languages.indexOf(it)
        } ?: 0
        sharedViewModel.setSelectedLanguage(languages[positionToSelect])
    }

    private fun showTeamOptions(options: ArrayList<String>) {
        val layoutManager = GridLayoutManager(requireContext(), 5)
        mBinding.teamOptions.layoutManager = layoutManager
        val moodOptions = mutableListOf<StreamGameOptionsAdapter.SelectionData>()
        options.forEach {
            val isSolo = it.toLowerCase(Locale.getDefault()) == "solo"
            moodOptions.add(
                StreamGameOptionsAdapter.SelectionData(
                    isImage = true, contentText = "",
                    descText = it,
                    activeDrawable = if (isSolo) R.drawable.ic_solo_black else R.drawable.ic_squad_black,
                    inactiveDrawable = if (isSolo) R.drawable.ic_solo_grey else R.drawable.ic_squad_grey
                )
            )

        }
        if (moodOptions.isNotEmpty()) {
            onTeamOptionSelected(moodOptions[0].descText)
        }
        mBinding.teamOptions.adapter = StreamGameOptionsAdapter(
            requireContext(),
            moodOptions,
            object : StreamGameOptionsAdapter.OptionClickListener {
                override fun onSelected(selectionData: StreamGameOptionsAdapter.SelectionData) {
                    onTeamOptionSelected(selectionData.descText)
                }
            },
            0
        )

    }

    private fun onTeamOptionSelected(selection: String) {
        streamDescParam.team = selection
        AnalyticsApiImpl.track(
            requireContext(), Constants.TRACK_SELECT_PLAYING_WITH,
            Property(Constants.TEAM_OPTIONS, selection)
        )
    }

    private fun showLoadingUI(isLoading: Boolean) {
        with(mBinding) {
            if (isLoading) {
                llProgressBar.visibility = View.VISIBLE
                nestedScrollView.visibility = View.GONE
                setupFooter.findViewById<TextView>(R.id.create_bt).visibility = View.GONE
                btnBack.visibility = View.GONE
            } else {
                llProgressBar.visibility = View.GONE
                nestedScrollView.visibility = View.VISIBLE
                btnBack.visibility = View.VISIBLE
                setupFooter.findViewById<TextView>(R.id.create_bt).visibility =
                    View.VISIBLE
            }
        }

    }

    private fun setMoreGameDrawableIconLeft(bitmap: Bitmap) {
        val resizedBitmap = Bitmap.createScaledBitmap(
            bitmap!!, 90, 90, false
        )
        val drawable: Drawable = BitmapDrawable(resources, resizedBitmap)
        val rightArrowIcon =
            ContextCompat.getDrawable(requireContext(), R.drawable.ic_down)
        mBinding.tvMoreGames.compoundDrawablePadding = 20
        mBinding.tvMoreGames.setCompoundDrawablesWithIntrinsicBounds(
            drawable,
            null,
            rightArrowIcon,
            null
        )
    }
}
