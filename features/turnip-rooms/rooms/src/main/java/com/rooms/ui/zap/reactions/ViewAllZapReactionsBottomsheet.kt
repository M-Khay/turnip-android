package com.rooms.ui.zap.reactions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.zap.UsersZapReaction
import com.rooms.ui.room.chat.reactions.ViewAllReactionsBottomSheet
import gg.turnip.chat.ui.data.UserReactionValue

class ViewAllZapReactionsBottomsheet : BottomSheetDialogFragment() {

    var onItemClickListener: ViewAllZapReactionAdapter.ItemClickListener? = null
    var adapter: ViewAllZapReactionAdapter? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_view_all_zap_reactions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val userReactionList =
            arguments?.getParcelableArrayList<UsersZapReaction>(REACTION_LIST_EXTRA)
        val zapId = arguments?.getString(REACTION_ZAP_ID)

        userReactionList?.let {

            if (userReactionList.size > 0) {
                adapter =
                    ViewAllZapReactionAdapter(requireContext(),
                        zapId,
                        object : ViewAllZapReactionAdapter.ItemClickListener {
                            override fun removeReactionClicked(
                                zapId: String?,
                                userZapReaction: UsersZapReaction
                            ) {
                                requireActivity().runOnUiThread {
                                    userReactionList.remove(userZapReaction)
                                    adapter?.setReactionListItems(userReactionList)
                                    adapter?.notifyDataSetChanged()
//                                    view.findViewById<TextView>(R.id.tv_recation_count).text =
//                                        userReactionList.size.toString()
                                    onItemClickListener?.removeReactionClicked(zapId,
                                        userZapReaction
                                    )
                                    dismiss()
                                }
                            }

                            override fun onProfileClick(profileId: String) {
                                onItemClickListener?.onProfileClick(
                                    profileId
                                )
                            }

                        })
                adapter?.setReactionListItems(userReactionList)
                val recyclerView = view.findViewById<RecyclerView>(R.id.rv_all_reactions)
                recyclerView.layoutManager = LinearLayoutManager(requireContext())
                recyclerView.adapter = adapter
//                view.findViewById<TextView>(R.id.tv_recation_count).text =
//                    userReactionList.size.toString()
//                    val codepoint = userReactionList.get(0)?.reactionId?.substring(2)?.toInt(16)
//                    val ch = Character.toChars(codepoint ?: 0)
//                    view.findViewById<TextView>(R.id.iv_reaction).text = String(ch)
            }

        }

    }

    companion object {
        val REACTION_LIST_EXTRA = "reaction_list_extra"
        val REACTION_ZAP_ID = "reaction_zap_id"
        fun newInstance(
            zapId: String?,
            reactions: ArrayList<UsersZapReaction>,
            onItemClickListener: ViewAllZapReactionAdapter.ItemClickListener
        ): ViewAllZapReactionsBottomsheet {
            return ViewAllZapReactionsBottomsheet().apply {
                this.onItemClickListener = onItemClickListener
                arguments = Bundle().apply {
                    putParcelableArrayList(REACTION_LIST_EXTRA, reactions)
                    putString(REACTION_ZAP_ID, zapId)
                }
            }
        }
    }

}
