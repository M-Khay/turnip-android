package com.rooms.ui.zap.invite

import android.app.Activity
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.example.rooms_ui.R.drawable
import com.example.rooms_ui.databinding.FragmentInviteContactsBinding
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.network.data.zap.invite.InviteContactListResponse
import com.rooms.network.data.zap.invite.InviteContactListResponseBody
import com.rooms.network.data.zap.invite.MarkInvitedRequest
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.util.Analytics
import com.turnipstyle.util.TextUtil.textChanges
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


class InviteContactsFragment : BaseNavFragment() {

    private val inviteContactsViewModel: InviteContactsViewModel by viewModels()
    private var inviteContactListAdapter: InviteContactListAdapter? = null

    private val binding : FragmentInviteContactsBinding by viewBinding(FragmentInviteContactsBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        inviteContactsViewModel.getInviteContactList(requireContext())
        wireListener()
        wireObserver()
    }

    override fun onResume() {
        super.onResume()
        logPageViewEvent()
    }

    private fun setupView(inviteContactListResponseBody: InviteContactListResponseBody) {
        binding.inviteContactsRV.layoutManager = LinearLayoutManager(
            requireContext(),
            RecyclerView.VERTICAL, false
        )
        view?.findViewById<TextView>(R.id.user_name)?.text = "Invite all friends"
        view?.findViewById<TextView>(R.id.user_subtext)?.text = "We will send an invite to all your contacts"
        view?.findViewById<ImageView>(R.id.user_profile_pic)?.setImageResource(drawable.ic_invite_all)
        view?.findViewById<View>(R.id.sendInviteToAll)?.visibility = View.VISIBLE
        view?.findViewById<View>(R.id.sendInvite)?.visibility = View.INVISIBLE
        view?.findViewById<View>(R.id.sendInviteToAll)?.setOnClickListener {
            ZapEventTrackerHelper(requireContext()).trackInviteAll("click_invite_all")

            InviteAllConfirmationDialog(requireContext()).showDialog(object :
                InviteAllConfirmationDialog.InviteAllConfirmationDialogListener {
                override fun onInviteAllButtonClicked() {
                    inviteContactsViewModel.inviteAllContacts(requireContext())
                    val li = layoutInflater
                    val view: View = li.inflate(
                        R.layout.turnip_custom_toast_layout,
                        null
                    )
                    view.findViewById<ImageView>(R.id.toastIV).setImageResource(R.drawable.ic_check_sign_green)
                    view.findViewById<TextView>(R.id.toastTV).text = "Invite sent to all your contacts"
                    Config.showCustomToastWithView(view,context!!)
                    ZapEventTrackerHelper(requireContext()).trackInviteAll("click_invite_all_confirm")

                }

                override fun onCancelButtonClicked() {

                }
            })
        }

        if((inviteContactListResponseBody.inviteRedeemedCount ?: 0) > 0){
            binding.inviteContactsSubTitle.visibility = View.VISIBLE
            binding.inviteContactsSubTitle.text= resources.getString(R.string.invite_accepted_counter_text,inviteContactListResponseBody.inviteRedeemedCount)
        }


    }

    override fun onPause() {
        super.onPause()
        pageViewTimeStamp?.let {
            ZapEventTrackerHelper(requireContext()).trackPageViewDurationWithCount(
                eventName = Analytics.TRACK_VIEW_INVITE_PAGE,
                startTime = pageViewTimeStamp,
                null
            )
        }
    }

    private fun wireListener() {
        binding.backIcon.setOnClickListener {
            onBackPressed()
        }
        binding.searchTextView?.textChanges()?.debounce(400)
            ?.onEach { searchedText ->
                if (searchedText.isNullOrBlank().not()) {
                    binding.seperator.visibility = View.GONE
                    binding.inviteFooter.visibility = View.GONE
                    binding.searchResultHeader.visibility = View.VISIBLE
                    binding.clearSearch.visibility = View.VISIBLE
                    //inviteAll?.visibility = View.GONE

                    val inviteContacts = inviteContactsViewModel.receivedInviteContactList
                    val searchedInviteContacts: MutableList<InviteContactList> =
                        emptyList<InviteContactList>().toMutableList()
                    inviteContacts?.forEachIndexed { index, contact ->
                        if (contact.name.contains(searchedText!!,true)) {
                            searchedInviteContacts.add(contact)
                        }
                    }
                    if (searchedInviteContacts.isEmpty()) {
                        binding.inviteContactsRV.visibility = View.GONE
                        binding.emptyResultsView.visibility = View.VISIBLE
                        binding.internetError.visibility = View.GONE
                    } else {
                        binding.emptyResultsView.visibility = View.GONE
                        binding.inviteContactsRV.visibility = View.VISIBLE
                    }

                    inviteContactListAdapter?.setSearchedInviteContactList(searchedInviteContacts)

                } else {
                    removeSearchedResultView()
                }
            }
            ?.launchIn(lifecycleScope)

        binding.copyContainer.setOnClickListener {
            copyLink()
        }

        binding.shareToContainer.setOnClickListener {
            openShareSheet()
        }

        binding.instagramContainer.setOnClickListener {
            openSocialApp(ShareSourceType.INSTAGRAM)
        }

        binding.whatsappContainer.setOnClickListener {
            openSocialApp(ShareSourceType.WHATSAPP)
        }

        binding.messengerContainer.setOnClickListener {
            openSocialApp(ShareSourceType.MESSENGER)
        }

        binding.snapchatContainer.setOnClickListener {
            openSocialApp(ShareSourceType.SNAPCHAT)
        }

        /*instaStorieContainer.setOnClickListener {
            shareStory()
        }
        */
        binding.messageContainer.setOnClickListener {
            sendSMSInvite(null)
        }

        binding.clearSearch.setOnClickListener {
            removeSearchedResultView()
        }
    }

    private fun removeSearchedResultView() {
        binding.inviteContactsRV.visibility = View.VISIBLE
        inviteContactsViewModel.receivedInviteContactList?.toMutableList()
            ?.let { inviteContactListAdapter?.setSearchedInviteContactList(it) }
        binding.emptyResultsView.visibility = View.GONE
        binding.searchResultHeader.visibility = View.GONE
        binding.clearSearch.visibility = View.GONE
        //inviteAll?.visibility = View.VISIBLE
        binding.seperator.visibility = View.VISIBLE
        binding.inviteFooter.visibility = View.VISIBLE
        binding.searchTextView.text.clear()

    }

    private fun wireObserver() {
        inviteContactsViewModel.inviteContactList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<InviteContactListResponse>> -> {
                    binding.loadingView.rootView.visibility = View.GONE
                    binding.internetError.visibility = View.GONE
                    val data = it.data.getContentIfNotHandled()
                    data?.data?.let {
                        setupView(it)
                        inviteContactsViewModel.setInviteText(it.inviteText,it.inviteLink)
                        inviteContactsViewModel.receivedInviteContactList = it.contacts
                        // set invite contact list to adapter.
                        inviteContactListAdapter = InviteContactListAdapter(
                            it.contacts.toMutableList(),
                            object : OnItemClickListener<InviteContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: InviteContactList
                                ) {
                                    inviteContactsViewModel.markInvited(
                                        requireContext(),
                                        MarkInvitedRequest(
                                            "initiated", data.phoneNumber
                                        )
                                    )
                                    sendWhatsAppInvite(data)
                                    ZapEventTrackerHelper(requireContext()).trackClickInvite(data.name,data.phoneNumber,"invite")
                                }

                            },
                            object : OnItemClickListener<InviteContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: InviteContactList
                                ) {
                                    inviteContactsViewModel.followRecommendedProfile(data.myFollowState,data.private,data.profileId, requireContext())
                                    ZapEventTrackerHelper(requireContext()).trackClickInvite(data.name,data.phoneNumber,"following")

                                }

                            })
                        binding.inviteContactsRV.adapter = inviteContactListAdapter

                    }
                }
                is Loading -> {
                    binding.loadingView.rootView.visibility = View.VISIBLE

                }

                is Failed -> {
                    binding.loadingView.rootView.visibility = View.GONE
                    binding.internetError.visibility = View.VISIBLE
                }

                else -> {}
            }
        }

        inviteContactsViewModel._followRecommendedProfileResponse.observe(viewLifecycleOwner) {
            when (it) {
                is InviteContactList -> {
                        inviteContactListAdapter?.updateFollowStateForProfile(it?.profileId,it?.myFollowState)
                }

            }
        }
    }

    private fun sendWhatsAppInvite(data: InviteContactList) {
        val smsNumber = data.phoneNumber.removePrefix("+") //without '+'
        try {
            val sendIntent = Intent("android.intent.action.MAIN")
            sendIntent.action = Intent.ACTION_SEND
            sendIntent.type = "text/plain"
            sendIntent.putExtra(Intent.EXTRA_TEXT, inviteContactsViewModel.getInviteText(ShareSourceType.WHATSAPP))
            sendIntent.putExtra("jid", "$smsNumber@s.whatsapp.net")
            sendIntent.setPackage("com.whatsapp")
            startActivity(sendIntent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error\n$e", Toast.LENGTH_SHORT).show()
        }
    }


    private fun openSocialApp(shareSourceType: ShareSourceType) {
        ZapEventTrackerHelper(requireContext()).trackInviteViaPlatform(shareSourceType.appName)

        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.setType("text/plain");
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                inviteContactsViewModel.getInviteText(shareSourceType)
            )
            shareIntent.setPackage(shareSourceType.value)
            startActivity(shareIntent)
        } catch (e: Exception) {

            val appPackageName: String = shareSourceType.value

            try {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("market://details?id=$appPackageName")
                    )
                )
            } catch (anfe: ActivityNotFoundException) {
                startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=${shareSourceType.value}")
                    )
                )
            }
        }
    }

    private fun sendSMSInvite(data: InviteContactList?) {
        val uri: Uri = Uri.parse("smsto:")
        val it = Intent(Intent.ACTION_SENDTO, uri)
        it.putExtra(
            "sms_body",
            inviteContactsViewModel.getInviteText(ShareSourceType.SMS)
        )
        requireContext().startActivity(it)
        ZapEventTrackerHelper(requireContext()).trackInviteViaPlatform("sms")

    }

    private fun copyLink() {
        binding.copyContainer.isEnabled = false
        binding.copyIV.setImageResource(R.drawable.ic_link_copied)
        binding.copyTV.text = "Copied"
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("label", inviteContactsViewModel.getInviteText(ShareSourceType.COPY_LINK))
        clipBoard.setPrimaryClip(clipData)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
//            openShareSheet()
        }
        ZapEventTrackerHelper(requireContext()).trackInviteViaPlatform("copy_link")

    }

    private fun shareToInstaStory() {
        val feedIntent = Intent(Intent.ACTION_SEND)
        feedIntent.type = "image/*"
//        feedIntent.putExtra(Intent.EXTRA_STREAM, uri)
        feedIntent.setPackage("com.instagram.android");
        val intent = Intent("com.instagram.share.ADD_TO_STORY")
        val sourceApplication = "569783073972784" // This is your application's FB ID
        intent.putExtra("source_application", sourceApplication)
//        val backgroundAssetUri =   Uri.parse("android.resource://gg.turnip.android/drawable/audio_room_ghost")
//        intent.setDataAndType(backgroundAssetUri, "image/*")
        intent.setPackage("com.instagram.android");
        intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
        val activity: Activity? = activity

        val chooserIntent = Intent.createChooser(feedIntent, "instagram")
        chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf<Intent>(intent))
        startActivity(chooserIntent)
//        if (activity!!.packageManager.resolveActivity(intent, 0) != null) {
//            activity.startActivityForResult(intent, 0)
//        }
    }

    private fun shareStory() {
        val sticker = BitmapFactory.decodeResource(
            resources,
            R.drawable.ic_invite_all
        )
        val savedImageURL: String = MediaStore.Images.Media.insertImage(
            requireContext().contentResolver,
            sticker,
            "test_image",
            "image_description"
        )
        val savedImageURI = Uri.parse(savedImageURL)

        val storiesIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
            type = "image/jpeg"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            setPackage("com.instagram.android")
            putExtra("interactive_asset_uri", savedImageURI)
            putExtra(Intent.EXTRA_TEXT, "Helloo")
            putExtra("content_url", "something");
            putExtra("image_description", "something");
//            putExtra("top_background_color", "#8250E1");
            putExtra("bottom_background_color", "#11151A")
        }

        requireContext().grantUriPermission(
            "com.instagram.android",
            savedImageURI,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        this.startActivity(storiesIntent)
    }


    private fun openShareSheet() {
        ZapEventTrackerHelper(requireContext()).trackInviteViaPlatform("native_share_platform")

        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, inviteContactsViewModel.getInviteText(ShareSourceType.SHARE_TO))
            type = "text/plain"
        }

        val pi = PendingIntent.getBroadcast(
            requireContext(), 666,
            Intent(requireContext(), MyBroadCastReveicer::class.java),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val shareIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            Intent.createChooser(sendIntent, null, pi.intentSender)
        } else {
            Intent.createChooser(sendIntent, null)
        }
        startActivity(shareIntent)
    }

    private fun logPageViewEvent() {
        pageViewTimeStamp = System.currentTimeMillis()
        ZapEventTrackerHelper(requireContext()).trackPageViewEvent(pageType = "invite_page")
    }


    companion object {
        @JvmStatic
        fun newInstance() = InviteContactsFragment()
    }

    enum class ShareSourceType(val appName:String,val value: String,val turnipId:Int) {
        SHARE_TO("share_sheet","share_sheet",0),
        COPY_LINK("copy link","copy_link",1),
        WHATSAPP("whatsapp","com.whatsapp",2),
        INSTAGRAM("instagram","com.instagram.android",3),
        SNAPCHAT("snapchat","com.snapchat.android",4),
        MESSENGER("messenger","com.facebook.orca",5),
        SMS("sms","Mobile SMS",6),
        INSTAGRAM_STORY("instagram","com.instagram.android",7),
        WHATSAPP_STORY("whatsapp","com.whatsapp",8),
        PROFILE_PAGE("turnip profile page","gg.turnip.android",10),

    }
}