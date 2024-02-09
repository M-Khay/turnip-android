package com.example.turnip_media_creator.view.customTool

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.Keep
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.Profile
import com.example.turnip_media_creator.network.data.SearchProfileForTagResponse
import com.example.turnip_media_creator.network.data.asMap
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.SmartStickerForTagging
import com.example.turnip_media_creator.view.adapter.ProfileSearchListAdapter
import com.example.turnip_media_creator.view.bottomsheet.SearchProfileForTagViewModel
import com.turnipstyle.util.RandomUtils.hideKeyboard
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.state.OverlaySettings
import ly.img.android.pesdk.ui.model.data.PanelData
import ly.img.android.pesdk.ui.model.data.TitleData
import ly.img.android.pesdk.ui.model.state.UiState
import ly.img.android.pesdk.ui.panels.AbstractToolPanel
import ly.img.android.pesdk.ui.panels.StickerToolPanel
import ly.img.android.pesdk.utils.SetHardwareAnimatedViews

@Keep
class MentionToolPanel(stateHandler: ly.img.android.pesdk.backend.model.state.manager.StateHandler) : AbstractToolPanel(stateHandler) {

    var adapter: ProfileSearchListAdapter? = null

    val profileSearchViewModel: SearchProfileForTagViewModel = SearchProfileForTagViewModel(stateHandler.context)

     val overlaySettings = stateHandler[MentionSettings::class]

    companion object {
        const val TOOL_ID = "mention"

        // This is needed to load the init block
        fun initAndGetToolId(): String {
            return TOOL_ID
        }

        init {
            // Add Panel to the definition list
            UiState.addPanel(PanelData(TOOL_ID, MentionToolPanel::class.java))
            UiState.addTitle(TitleData(TOOL_ID, R.string.mention_title))
        }
    }

    override fun onAttached(context: Context, panelView: View) {
        super.onAttached(context, panelView)
        wireListeners()
        wireObservers()
        adapter = ProfileSearchListAdapter()
        val rvProfileList = panelView.findViewById<RecyclerView>(R.id.rvProfileList)
        rvProfileList.layoutManager =
            LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        rvProfileList.adapter = adapter
        adapter?.setOnProfileClickListener(onProfileIconClickListener)
        resetSearchListView()
    }

    override fun onBeforeDetach(panelView: View, revertChanges: Boolean): Int {
        hideKeyboard(stateHandler.context,panelView)
        return super.onBeforeDetach(panelView, revertChanges)
    }

    private fun wireListeners() {
        panelView.findViewById<EditText>(R.id.searchTextView).textChanges().debounce(400)
            .onEach {
                if (it.isNullOrBlank().not()) {
                    profileSearchViewModel.getProfileListForSearchText(it.toString().trim(), activity.applicationContext)
                } else {
                    resetSearchListView()
                }
            }
            .launchIn(activity.lifecycleScope)

        panelView.findViewById<TextView>(R.id.cancelSearch).setOnClickListener {
            activity.onBackPressed()
        }

        panelView.findViewById<ImageView>(R.id.clearSearch).setOnClickListener {
            resetSearchListView()
        }

    }

    private fun wireObservers() {
        profileSearchViewModel.profileList.observe(activity) { it ->
            when (it) {
                is Success<LiveEvent<SearchProfileForTagResponse>> -> {
                    val searchedProfiles = it.data.peekContent().profiles
                    if (searchedProfiles.isNotEmpty()) {
                        showFreshSearchedResultsState(searchedProfiles)
                    }
                }
                is Loading -> {
                }
                is Failed -> {
                }
                else -> {

                }
            }
        }

    }

    private val onProfileIconClickListener =
        object : OnItemClickListener<Profile> {
            override fun onItemClick(view: View?, position: Int, data: Profile) {
                val metadata = data.asMap()
                val originalImageStickerAsset = ImageStickerAsset(
                    "imgly_smart_sticker_custom_text_0",
                    ImageSource.create(SmartStickerForTagging::class.java)
                )

                hideKeyboard(stateHandler.context,panelView.findViewById(R.id.searchView))
                (UiState.getPanelData(StickerToolPanel.TOOL_ID)?.createPanel(stateHandler) as? StickerToolPanel)?.onStickerSelected(
                    ImageStickerAsset.createWithMetadata(
                        originalImageStickerAsset,
                        metadata
                    ).stickerSource
                )
            }
        }

    private fun showFreshSearchedResultsState(searchedProfiles: List<Profile>) {
        adapter?.setSearchedProfileList(searchedProfiles)
        panelView.findViewById<View>(R.id.empty_tag_search_view).visibility = View.GONE
        panelView.findViewById<View>(R.id.search_result_header).visibility = View.VISIBLE
    }

    private fun resetSearchListView() {
        val searchTextView = panelView.findViewById<EditText>(R.id.searchTextView)
        searchTextView.text.clear()
        searchTextView.requestFocus()
        searchTextView.showKeyboard()
        panelView.findViewById<View>(R.id.empty_tag_search_view).visibility = View.VISIBLE
        panelView.findViewById<View>(R.id.clearSearch).visibility = View.GONE
        panelView.findViewById<View>(R.id.search_result_header).visibility = View.GONE
        adapter?.clearSearchResults()
    }

    override fun getLayoutResource(): Int = R.layout.panel_search_profile_for_tag

    override fun getHistorySettings() = arrayOf(OverlaySettings::class.java)

    override fun createShowAnimator(panelView: View) = AnimatorSet().also {
        it.playTogether(
            ObjectAnimator.ofFloat(panelView, "alpha", 0f, 1f),
            ObjectAnimator.ofFloat(panelView, "translationY", panelView.height.toFloat(), 0f)
        )
        it.addListener(SetHardwareAnimatedViews(panelView))
        it.duration = ANIMATION_DURATION.toLong()
    }

    override fun createExitAnimator(panelView: View) = AnimatorSet().also {
        it.playTogether(
            ObjectAnimator.ofFloat(panelView, "alpha", 1f, 0f),
            ObjectAnimator.ofFloat(panelView, "translationY", 0f, panelView.height.toFloat())
        )
        it.addListener(SetHardwareAnimatedViews(panelView))
        it.duration = ANIMATION_DURATION.toLong()
    }

    override fun onDetached() {}
}

private fun EditText.showKeyboard() {
    this.requestFocus()
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
}
