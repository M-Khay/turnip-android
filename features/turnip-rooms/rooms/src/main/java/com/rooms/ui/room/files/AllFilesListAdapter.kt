package com.rooms.ui.room.files

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.AllFileListItemBinding
import com.turnipstyle.adapter.BaseViewHolder
import gg.turnip.auth.util.Prefs
import gg.turnip.chat.ui.data.DownloadState
import gg.turnip.chat.ui.data.FileChatMessageData
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.streamer.utils.Constants

class AllFilesListAdapter : RecyclerView.Adapter<BaseViewHolder>() {

    private val filesList: MutableList<FileChatMessageData> = mutableListOf()
    private var itemClickListener: OnItemClickListener<FileChatMessageData>? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {

        return FilesListViewHolder(
             DataBindingUtil.inflate(
                 LayoutInflater.from(parent.context),
                 R.layout.all_file_list_item,
                 parent,
                 false
             )
         )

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

    class FilesListViewHolder(val view: AllFileListItemBinding) : BaseViewHolder(view.root) {

        override fun bind(data: Any?) {

            if (data is FileChatMessageData) {

                view.fileMimeType?.text = FileUtil.humanReadableMimeType(data.mimeType ?: "")
                view.fileSize?.text =
                    FileUtil.humanReadableByteCountBin(data.fileSize.toLong() ?: 0L)
                view.tvFile?.text = data?.fileName
                view.icFile?.setImageDrawable(
                    FileUtil.getfileThumbnail(
                        data?.mimeType ?: "",
                        view.root.context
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