package com.rooms.ui.zap.invite

import android.app.Activity
import android.app.PendingIntent
import android.content.*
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
import com.example.rooms_ui.R.*
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.network.data.zap.invite.InviteContactListResponse
import com.rooms.network.data.zap.invite.MarkInvitedRequest
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Config
import gg.turnip.streamer.utils.LiveEvent
import kotlinx.android.synthetic.main.fragment_invite_contacts.*
import kotlinx.android.synthetic.main.invite_contact_list_row_item.view.*
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach


class InviteContactsFragment : BaseNavFragment() {

    private val inviteContactsViewModel: InviteContactsViewModel by viewModels()
    private var inviteContactListAdapter: InviteContactListAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_invite_contacts, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireListener()
        wireObserver()
    }

    private fun setupView() {
        inviteContactsViewModel.getInviteContactList(requireContext())
        inviteContactsViewModel.setInviteText()
        inviteContactsRV.layoutManager = LinearLayoutManager(
            requireContext(),
            RecyclerView.VERTICAL, false
        )
        view?.user_name?.text = "Invite all friends"
        view?.user_subtext?.text = "We will send an invite to all your contacts"
        view?.user_profile_pic?.setImageResource(drawable.ic_invite_all)
        view?.sendInviteToAll?.visibility = View.VISIBLE
        view?.sendInvite?.visibility = View.INVISIBLE
        view?.sendInviteToAll?.setOnClickListener {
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

                }

                override fun onCancelButtonClicked() {

                }
            })
        }
    }

    private fun wireListener() {
        back_icon.setOnClickListener {
            onBackPressed()
        }
        searchTextView?.textChanges()?.debounce(400)
            ?.onEach { searchedText ->
                if (searchedText.isNullOrBlank().not()) {
                    val inviteContacts = inviteContactsViewModel.receivedInviteContactList
                    val searchedInviteContacts: MutableList<InviteContactList> =
                        emptyList<InviteContactList>().toMutableList()
                    inviteContacts?.forEachIndexed { index, contact ->
                        if (contact.name.contains(searchedText!!,true)) {
                            searchedInviteContacts.add(contact)
                        }
                    }
                    seperator.visibility = View.GONE
                    invite_footer.visibility = View.GONE
                    searchResultHeader.visibility = View.VISIBLE

                    if (searchedInviteContacts.isEmpty()) {
                        empty_results_view?.visibility = View.VISIBLE
                        inviteAll?.visibility = View.GONE
                        internetError.visibility = View.GONE
                    } else {
                        empty_results_view?.visibility = View.GONE
                        inviteAll?.visibility = View.GONE
                    }

                    inviteContactListAdapter?.setSearchedInviteContactList(searchedInviteContacts)

                } else {
                    removeSearchedResultView()
                }
            }
            ?.launchIn(lifecycleScope)

        copyContainer.setOnClickListener {
            copyLink()
        }

        shareToContainer.setOnClickListener {
            openShareSheet()
        }

        instagramContainer.setOnClickListener {
            openSocialApp(SharableAppName.INSTAGRAM)
        }

        whatsappContainer.setOnClickListener {
            openSocialApp(SharableAppName.WHATSAPP)
        }

        messengerContainer.setOnClickListener {
            openSocialApp(SharableAppName.MESSENGER)
        }

        snapchatContainer.setOnClickListener {
            openSocialApp(SharableAppName.SNAPCHAT)
        }

        /*instaStorieContainer.setOnClickListener {
            shareStory()
        }
        */
        messageContainer.setOnClickListener {
            sendSMSInvite(null)
        }

    }

    private fun removeSearchedResultView() {
        inviteContactsViewModel.receivedInviteContactList?.toMutableList()
            ?.let { inviteContactListAdapter?.setSearchedInviteContactList(it) }
        empty_results_view?.visibility = View.GONE
        searchResultHeader.visibility = View.GONE
        inviteAll?.visibility = View.VISIBLE
        seperator.visibility = View.VISIBLE
        invite_footer.visibility = View.VISIBLE
    }

    private fun wireObserver() {
        inviteContactsViewModel.inviteContactList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<InviteContactListResponse>> -> {
                    loading_view.visibility = View.GONE
                    internetError.visibility = View.GONE
                    val data = it.data.getContentIfNotHandled()
                    data?.data?.let {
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

                                }

                            },
                            object : OnItemClickListener<InviteContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: InviteContactList
                                ) {
                                    inviteContactsViewModel.followRecommendedProfile(data.myFollowState,data.private,data.profileId, requireContext())

                                }

                            })
                        inviteContactsRV.adapter = inviteContactListAdapter

                    }
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE

                }

                is Failed -> {
                    loading_view.visibility = View.GONE
                    internetError.visibility = View.VISIBLE
                }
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
            sendIntent.putExtra(Intent.EXTRA_TEXT, inviteContactsViewModel.getInviteText())
            sendIntent.putExtra("jid", "$smsNumber@s.whatsapp.net")
            sendIntent.setPackage("com.whatsapp")
            startActivity(sendIntent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error\n$e", Toast.LENGTH_SHORT).show()
        }
    }


    private fun openSocialApp(sharableAppName: SharableAppName) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.setType("text/plain");
            shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                inviteContactsViewModel.getInviteText()
            )
            shareIntent.setPackage(sharableAppName.value)
            startActivity(shareIntent)
        } catch (e: Exception) {

            val appPackageName: String = sharableAppName.value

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
                        Uri.parse("https://play.google.com/store/apps/details?id=${sharableAppName.value}")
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
            inviteContactsViewModel.getInviteText()
        )
        requireContext().startActivity(it)
    }

    private fun copyLink() {
        copyContainer.isEnabled = false
        copyIV.setImageResource(R.drawable.ic_link_copied)
        copyTV.text = "Copied"
        val clipBoard = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText("label", inviteContactsViewModel.getInviteText())
        clipBoard.setPrimaryClip(clipData)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
//            openShareSheet()
        }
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
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, inviteContactsViewModel.getInviteText())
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

    companion object {
        @JvmStatic
        fun newInstance() = InviteContactsFragment()
    }

    enum class SharableAppName(val value: String) {
        INSTAGRAM("com.instagram.android"),
        WHATSAPP("com.whatsapp"),
        SNAPCHAT("com.snapchat.android"),
        MESSENGER("com.facebook.orca"),
    }
}