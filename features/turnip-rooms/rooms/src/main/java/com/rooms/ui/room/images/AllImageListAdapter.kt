package com.rooms.ui.room.images

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.firebaseDatabase.data.RoomChatMetaData
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.chat.ui.data.DownloadState
import gg.turnip.chat.ui.data.FileChatMessageData
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.all_file_list_item.view.*
import kotlinx.android.synthetic.main.all_image_list_item.view.*

class AllImageListAdapter: RecyclerView.Adapter<BaseViewHolder>() {

    private val imageList: MutableList<ImageChatMessageData> = mutableListOf()
    private var itemClickListener: OnItemClickListener<ImageChatMessageData>? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.all_image_list_item, parent, false)

        val viewHolder = ImageListViewHolder(
            itemView
        )

        return viewHolder

    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(imageList[position])

        holder.itemView.setOnClickListener {
            itemClickListener?.onItemClick(it,position,imageList[position])
        }
    }

    override fun getItemCount(): Int {
        return imageList.size

    }

    fun setImageList(imageList: List<ImageChatMessageData>){
        this.imageList.clear()
        this.imageList.addAll(imageList)
    }

    fun setOnItemClickListener(listener: OnItemClickListener<ImageChatMessageData>?) {
        this.itemClickListener = listener
    }

    class ImageListViewHolder(val view: View) : BaseViewHolder(view) {

        override fun bind(data: Any?) {

            if (data is ImageChatMessageData) {

                Glide.with(view.context).load(data?.imageUrl?.split("?")?.get(0))
                    .into(view!!.ivSentImage)

//                view.tvSenderName.text = data.sender
//                view.tvTimeStamp.text = DateTimeUtil.getChatMessageTimeStamp(data.serverTimestamp)

//                view.file_mime_type?.text = FileUtil.humanReadableMimeType(data.mimeType ?: "")
//                view.file_size?.text =
//                    FileUtil.humanReadableByteCountBin(data.fileSize.toLong() ?: 0L)
//                view.tv_file?.text = data?.fileName
//                view.ic_file?.setImageDrawable(
//                    FileUtil.getfileThumbnail(
//                        data?.mimeType ?: "",
//                        view.context
//                    )
//                )
//
//                // don't show download sign for my own message.
//                if (data.senderId == Prefs.getString(Constants.USER_ID))
//                    view.icDownloadFile?.visibility = View.INVISIBLE
//                else
//                    view.icDownloadFile?.visibility = View.VISIBLE
//
//                if (data.senderId != Prefs.getString(Constants.USER_ID)) {
//                    when (data.download?.downloadState) {
//                        DownloadState.DOWNLOADING.value -> {
//                            view.pbFileLoading?.visibility = View.VISIBLE
//                            view.icDownloadFile?.visibility = View.INVISIBLE
//                        }
//                        DownloadState.DOWNLOADED.value -> {
//                            view.pbFileLoading?.visibility = View.INVISIBLE
//                            view.icDownloadFile?.visibility = View.INVISIBLE
//                        }
//                        else -> {
//                            view.pbFileLoading?.visibility = View.GONE
//                        }
//                    }
//                }






            }
        }
    }

}