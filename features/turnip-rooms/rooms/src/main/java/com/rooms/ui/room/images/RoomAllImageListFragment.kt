package com.rooms.ui.room.images

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.chat.FullScreenImagePreviewFragment
import com.rooms.ui.room.files.AllFilesListAdapter
import gg.turnip.chat.ui.data.FileChatMessageData
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_room_all_image_list.*
import kotlinx.android.synthetic.main.fragment_room_all_image_list.back_icon
import kotlinx.android.synthetic.main.fragment_room_files_list.*

class RoomAllImageListFragment : BaseNavFragment() , OnItemClickListener<ImageChatMessageData> {

    private val TAG = RoomAllImageListFragment::class.java.canonicalName
    private val roomImageListViewModel: RoomAllImageListViewModel by viewModels()
    private var allImageListAdapter: AllImageListAdapter? = null

    private val args: RoomAllImageListFragmentArgs by navArgs()
    private val imageList = mutableListOf<ImageChatMessageData>()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_all_image_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        back_icon.setOnClickListener { findNavController().popBackStack() }
        roomImageListViewModel.subscribeToFirebaseDB(args.roomId, args.clubId)
         val layoutManager = GridLayoutManager(requireContext(), 3)
        imageListRV.layoutManager = layoutManager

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
            imageListRV.adapter = allImageListAdapter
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
        childFragmentManager.beginTransaction().add( RoomAllImageFullscreenImageViewFragment.newInstance(data?.sender,data?.serverTimestamp,data?.imageUrl),tag).commitAllowingStateLoss()

    }
}