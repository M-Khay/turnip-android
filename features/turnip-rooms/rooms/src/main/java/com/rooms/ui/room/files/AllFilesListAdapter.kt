package com.rooms.ui.room.files

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.ui.main.BaseViewHolder
import gg.turnip.chat.ui.data.DownloadState
import gg.turnip.chat.ui.data.FileChatMessageData
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.realtime.firebaseDatabase.data.VideoChatMessageData
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.all_file_list_item.view.*

class AllFilesListAdapter : RecyclerView.Adapter<BaseViewHolder>() {

    private val filesList: MutableList<FileChatMessageData> = mutableListOf()
    private var itemClickListener: OnItemClickListener<FileChatMessageData>? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.all_file_list_item, parent, false)

       val viewHolder = FilesListViewHolder(
            itemView
        )

        return viewHolder

    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(filesList[position])

        holder.itemView.setOnClickListener {
            itemClickListener?.onItemClick(it,position,filesList[position])
        }
    }

    override fun getItemCount(): Int {
        return filesList.size

    }

    fun setFileList(fileList: List<FileChatMessageData>){
        this.filesList.clear()
        this.filesList.addAll(fileList)
    }

    fun setOnItemClickListener(listener: OnItemClickListener<FileChatMessageData>?) {
        this.itemClickListener = listener
    }

    class FilesListViewHolder(val view: View) : BaseViewHolder(view) {

        override fun bind(data: Any?) {

            if (data is FileChatMessageData) {

                view.file_mime_type?.text = FileUtil.humanReadableMimeType(data.mimeType ?: "")
                view.file_size?.text =
                    FileUtil.humanReadableByteCountBin(data.fileSize.toLong() ?: 0L)
                view.tv_file?.text = data?.fileName
                view.ic_file?.setImageDrawable(
                    FileUtil.getfileThumbnail(
                        data?.mimeType ?: "",
                        view.context
                    )
                )

                // don't show download sign for my own message.
                if (data.senderId == Prefs.getString(Constants.USER_ID))
                    view.icDownloadFile?.visibility = View.INVISIBLE
                else
                    view.icDownloadFile?.visibility = View.VISIBLE

                if (data.senderId != Prefs.getString(Constants.USER_ID)) {
                    when (data.download?.downloadState) {
                        DownloadState.DOWNLOADING.value -> {
                            view.pbFileLoading?.visibility = View.VISIBLE
                            view.icDownloadFile?.visibility = View.INVISIBLE
                        }
                        DownloadState.DOWNLOADED.value -> {
                            view.pbFileLoading?.visibility = View.INVISIBLE
                            view.icDownloadFile?.visibility = View.INVISIBLE
                        }
                        else -> {
                            view.pbFileLoading?.visibility = View.GONE
                        }
                    }
                }






            }
        }
    }



}