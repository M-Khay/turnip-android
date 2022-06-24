package com.rooms.ui.room.chat.reactions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.chat.ui.data.UserReactionValue

class ViewAllReactionsBottomSheet : BottomSheetDialogFragment() {

    var onItemClickListener: ViewAllReactionAdapter.ItemClickListener? = null
    var adapter: ViewAllReactionAdapter? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_view_all_reactions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val userReactionList =
            arguments?.getParcelableArrayList<UserReactionValue>(REACTION_LIST_EXTRA)
        val messagePushKey = arguments?.getString(REACTION_MESSAGE_PUSH_KEY)

        userReactionList?.let {

            if (userReactionList.size > 0) {
                adapter =
                    ViewAllReactionAdapter(requireContext(), messagePushKey,
                        object : ViewAllReactionAdapter.ItemClickListener {
                            override fun removeReactionClicked(
                                pushKey: String?,
                                userReactionValue: UserReactionValue
                            ) {
                                requireActivity().runOnUiThread {
                                    userReactionList.remove(userReactionValue)
                                    adapter?.setReactionListItems(userReactionList)
                                    adapter?.notifyDataSetChanged()
                                    view.findViewById<TextView>(R.id.tv_recation_count).text =
                                        userReactionList.size.toString()
                                    onItemClickListener?.removeReactionClicked(
                                        pushKey,
                                        userReactionValue
                                    )
                                }
                            }

                        })
                adapter?.setReactionListItems(userReactionList)
                val recyclerView = view.findViewById<RecyclerView>(R.id.rv_all_reactions)
                recyclerView.layoutManager = LinearLayoutManager(requireContext())
                recyclerView.adapter = adapter
                view.findViewById<TextView>(R.id.tv_recation_count).text =
                    userReactionList.size.toString()
//                    val codepoint = userReactionList.get(0)?.reactionId?.substring(2)?.toInt(16)
//                    val ch = Character.toChars(codepoint ?: 0)
//                    view.findViewById<TextView>(R.id.iv_reaction).text = String(ch)
            }

        }

    }

    companion object {
        val REACTION_LIST_EXTRA = "reaction_list_extra"
        val REACTION_MESSAGE_PUSH_KEY = "reaction_message_push_key"
        fun newInstance(
            reactions: ArrayList<UserReactionValue>,
            onItemClickListener: ViewAllReactionAdapter.ItemClickListener,
            pushKey: String
        ): ViewAllReactionsBottomSheet {
            return ViewAllReactionsBottomSheet().apply {
                this.onItemClickListener = onItemClickListener
                arguments = Bundle().apply {
                    putParcelableArrayList(REACTION_LIST_EXTRA, reactions)
                    putString(REACTION_MESSAGE_PUSH_KEY, pushKey)
                }
            }
        }
    }
}