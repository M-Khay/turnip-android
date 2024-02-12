package com.rooms.ui.room.images

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.databinding.FragmentRoomAllImageListBinding
import com.rooms.ui.BaseNavFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.streamer.utils.Log

class RoomAllImageListFragment : BaseNavFragment() , OnItemClickListener<ImageChatMessageData> {

    private val TAG = RoomAllImageListFragment::class.java.canonicalName
    private val roomImageListViewModel: RoomAllImageListViewModel by viewModels()
    private var allImageListAdapter: AllImageListAdapter? = null

    private val args: RoomAllImageListFragmentArgs by navArgs()
    private val imageList = mutableListOf<ImageChatMessageData>()

    private val binding : FragmentRoomAllImageListBinding by viewBinding(FragmentRoomAllImageListBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        binding.backIcon.setOnClickListener { findNavController().popBackStack() }
        roomImageListViewModel.subscribeToFirebaseDB(args.roomId, args.clubId)
         val layoutManager = GridLayoutManager(requireContext(), 3)
        binding.imageListRV.layoutManager = layoutManager

    }

    private fun wireObserver() {
        roomImageListViewModel.imageChatFirebaseData.observe(viewLifecycleOwner)
        { firebaseImageList ->
            imageList.clear()
            imageList.addAll(firebaseImageList)
            Log.d(TAG, firebaseImageList.size.toString())
            val duplicateItems = imageList.filter { it.imageUrl == "" }
            imageList -= duplicateItems

//            val unsupportedFiles= imageList.filter { it.=="" }
//            fileList-=unsupportedFiles

            imageList.sortByDescending { it.serverTimestamp }

            requireActivity().runOnUiThread {
                populateImageList(imageList.toList())
            }
        }
    }


    private fun populateImageList(imageList: List<ImageChatMessageData>) {

        if (allImageListAdapter == null) {
            allImageListAdapter = AllImageListAdapter()
            allImageListAdapter?.setOnItemClickListener(this)
            allImageListAdapter?.setImageList(imageList)
            binding.imageListRV.adapter = allImageListAdapter
            allImageListAdapter?.notifyDataSetChanged()
        } else {

            allImageListAdapter?.setImageList(imageList)
            allImageListAdapter?.notifyDataSetChanged()


        }
    }

    override fun onDestroy() {
        super.onDestroy()
        roomImageListViewModel.unsubscribeToFirebaseDB(args.roomId, args.clubId)
    }


    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            RoomAllImageListFragment().apply {

            }
    }

    override fun onItemClick(view: View?, position: Int, data: ImageChatMessageData?) {

        childFragmentManager.beginTransaction().add( RoomAllImageFullscreenImageViewFragment.newInstance(imageList,args.clubId,args.roomId,position),tag).commitAllowingStateLoss()

    }
}