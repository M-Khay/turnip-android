package com.rooms.ui.room.discussion

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.database.ChatMessages
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.service.RoomService
import kotlinx.android.synthetic.main.fragment_chat_details.*


class ChatDetailsFragment : Fragment() {

    var chatsListAdapter = ChatsListAdapter(emptyList<ChatMessages>().toMutableList())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_chat_details, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        chat.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        chat.adapter = chatsListAdapter
        setupObserver()
        wireListener()

    }

    private fun wireListener() {
        submit_btn.setOnClickListener {
            if (!TextUtils.isEmpty(chat_text.text)) {
                val messageData = Bundle()
                messageData.putString(RoomService.MESSAGE_KEY, chat_text.text.toString())
                requireActivity().startService(Intent(context, RoomService::class.java).apply {
                    action = RoomService.ChatAction.SEND_MESSAGE.name
                }.putExtras(messageData))
            }
        }
    }

    private fun setupObserver() {
        TurnipRoomDatabaseClient.instance.chatMessageDao().getAllMessages()
            .observe(viewLifecycleOwner, Observer<List<ChatMessages>>() {
                it?.let {
                    chatsListAdapter.updateChatList(it)
                    chat.scrollToPosition(it.size - 1)
                }
            })
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            ChatDetailsFragment()
    }
}