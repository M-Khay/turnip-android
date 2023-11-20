package com.rooms.ui.zap.invite

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.Intent.EXTRA_CHOSEN_COMPONENT
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.amulyakhare.textdrawable.TextDrawable
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.zap.invite.InviteContactList
import com.rooms.network.data.zap.invite.InviteContactListResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.turnipstyle.util.TextUtil.textChanges
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_invite_contacts.*
import kotlinx.android.synthetic.main.invite_contact_list_row_item.view.*
import kotlinx.android.synthetic.main.item_poll_view.view.*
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
        inviteContactsRV.layoutManager = LinearLayoutManager(
            requireContext(),
            RecyclerView.VERTICAL, false
        )
        view?.user_name?.text = "Invite all friends"
        view?.user_subtext?.text = "We will send an invite to all your contacts"
        view?.user_profile_pic?.setImageResource(R.drawable.ic_invite_all)

        view?.sendInvite?.setOnClickListener {

        }
    }

    private fun wireListener() {
        searchTextView?.textChanges()?.debounce(400)
            ?.onEach {searchedText ->
                if (searchedText.isNullOrBlank().not()) {
                   val inviteContacts =   inviteContactsViewModel.receivedInviteContactList
                    val searchedInviteContacts :MutableList<InviteContactList> = emptyList<InviteContactList>().toMutableList()
                    inviteContacts?.forEachIndexed { index, contact ->
                      if(contact.name.contains(searchedText!!)){
                          searchedInviteContacts.add(contact)
                      }
                    }

                    if (searchedInviteContacts.isEmpty()) {
                        empty_results_view?.visibility = View.VISIBLE
                    } else {
                        empty_results_view?.visibility = View.GONE
                    }

                    inviteContactListAdapter?.setSearchedInviteContactList(searchedInviteContacts)

                } else {
                    removeSearchedResultView()
                }
            }
            ?.launchIn(lifecycleScope)
    }

    private fun removeSearchedResultView() {
        inviteContactsViewModel.receivedInviteContactList?.toMutableList()
            ?.let { inviteContactListAdapter?.setSearchedInviteContactList(it) }
        empty_results_view?.visibility = View.GONE
    }

    private fun wireObserver() {
        inviteContactsViewModel.inviteContactList.observe(viewLifecycleOwner) {
            when (it) {
                is Success<LiveEvent<InviteContactListResponse>> -> {
                    val data = it.data.getContentIfNotHandled()
                    data?.data?.let {
                        inviteContactsViewModel.receivedInviteContactList = it.contacts
                        // send contact list to adapter.
                        inviteContactListAdapter = InviteContactListAdapter(
                            it.contacts.toMutableList(),
                            object : OnItemClickListener<InviteContactList> {
                                override fun onItemClick(
                                    view: View?,
                                    position: Int,
                                    data: InviteContactList
                                ) {
//                                    sendWhatsAppInvite(data)
//                                    sendSMSInvite(data)
//                                    openSocialApp(SharableAppName.MESSENGER)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                                        openShareSheet()
                                    }
                                }

                            })
                        inviteContactsRV.adapter = inviteContactListAdapter

                    }
                }
                is Loading -> {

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
            sendIntent.putExtra(Intent.EXTRA_TEXT, "This is my text to send.")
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
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Hello, Turnip Tech mission accomplished, encrypted message ahead from source code.") // set uri
            shareIntent.setPackage(sharableAppName.value)
            startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Error\n$e", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendSMSInvite(data: InviteContactList?) {
        val uri: Uri = Uri.parse("smsto:")
        val it = Intent(Intent.ACTION_SENDTO, uri)
        it.putExtra("sms_body", "Hello, Turnip Tech mission accomplished, encrypted message ahead from source code.")
        requireContext().startActivity(it)
    }

    @RequiresApi(Build.VERSION_CODES.LOLLIPOP_MR1)
    private fun openShareSheet(){
        val sendIntent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "This is my text to send.")
            type = "text/plain"
        }
        val pi = PendingIntent.getBroadcast(
            requireContext(), 666,
            Intent(requireContext(), MyBroadCastReveicer::class.java),
            PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

//        val shareIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
        val shareIntent = Intent.createChooser(sendIntent, null,pi.intentSender)
//        } else {
//            Intent.createChooser(sendIntent, null)
//        }
        startActivity(shareIntent)

    }

    companion object {
        @JvmStatic
        fun newInstance() = InviteContactsFragment()
    }

    enum class SharableAppName(val value : String){
        INSTAGRAM("com.instagram.android"),
        WHATSAPP("com.whatsapp"),
        SNAPCHAT("com.snapchat.android"),
        MESSENGER("com.facebook.orca"),
    }
}