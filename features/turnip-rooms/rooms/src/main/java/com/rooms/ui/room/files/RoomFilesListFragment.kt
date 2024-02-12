package com.rooms.ui.room.files

import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.anggrayudi.storage.file.mimeType
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomFilesListBinding
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.ui.BaseNavFragment
import com.rooms.util.RoomPermissionUtil
import com.rooms.worker.FileDownloadWorker
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.Prefs
import gg.turnip.chat.ui.data.Download
import gg.turnip.chat.ui.data.DownloadState
import gg.turnip.chat.ui.data.FileChatMessageData
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.RealtimeDatabaseManager
import gg.turnip.streamer.utils.Constants
import kotlinx.coroutines.async
import java.io.File


class RoomFilesListFragment : BaseNavFragment(), OnItemClickListener<FileChatMessageData> {

    private val roomFilesListViewModel: RoomFilesListViewModel by viewModels()
    val args: RoomFilesListFragmentArgs by navArgs()
    private var allFilesListAdapter: AllFilesListAdapter? = null
    val combinedFileList = mutableListOf<FileChatMessageData>()

    private val fileList = mutableListOf<FileChatMessageData>()
    private val videoFileList: MutableList<FileChatMessageData> = mutableListOf()

    private val binding : FragmentRoomFilesListBinding by viewBinding(FragmentRoomFilesListBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_files_list, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        binding.filesListRV.layoutManager = LinearLayoutManager(requireContext())
        binding.backIcon.setOnClickListener { findNavController().popBackStack() }
        roomFilesListViewModel.subscribeToFirebaseDB(args.roomId, args.clubId)

    }

    private fun wireObserver() {
        TurnipRoomDatabaseClient.instance.chatFilesSavedDao()
            .getAllFilesObserver(args.roomId)
            .observe(viewLifecycleOwner) {
                synchronized(fileList) {
                    it.forEach { chatFileSaved ->
                        val item = combinedFileList.find { chatFileSaved.pushKey == it.pushKey }
                        item?.download =
                            Download(chatFileSaved.downloadState, chatFileSaved.localUri)
                    }
                    populateFileList()
                }
            }

        roomFilesListViewModel.filesChatFirebaseData.observe(
            viewLifecycleOwner,
            Observer { firebaseFileList ->
                Log.d(RealtimeDatabaseManager.TAG, "fileChatFirebaseData: ${firebaseFileList.size}")
                synchronized(fileList) {
                    fileList.clear()
                    fileList.addAll(firebaseFileList)
                    val result = viewLifecycleOwner.lifecycleScope.async {
                        val result = TurnipRoomDatabaseClient.instance.chatFilesSavedDao()
                            .getAllFile(args.roomId)
                        result.forEach { chatFileSaved ->
                            val item =
                                fileList.find { fileList -> chatFileSaved.pushKey == fileList.pushKey }
                            item?.download =
                                Download(chatFileSaved.downloadState, chatFileSaved.localUri)
                        }

                        val duplicateItems = fileList.filter { it.fileUrl == "" }
                        fileList -= duplicateItems

                        val unsupportedFiles = fileList.filter { it.pushKey == "" }
                        fileList -= unsupportedFiles

                        fileList.sortByDescending { it.serverTimestamp }

                        requireActivity().runOnUiThread {
                            populateFileList()
                        }
                    }
                }

            })
        roomFilesListViewModel.videoFilesChatFirebaseData.observe(
            viewLifecycleOwner,
            Observer { firebaseFileList ->
                Log.d(RealtimeDatabaseManager.TAG, "fileChatFirebaseData: ${firebaseFileList.size}")
                synchronized(fileList) {
                    videoFileList.clear()
                    videoFileList.addAll(firebaseFileList)
                    val result = viewLifecycleOwner.lifecycleScope.async {
                        val result = TurnipRoomDatabaseClient.instance.chatFilesSavedDao()
                            .getAllFile(args.roomId)
                        result.forEach { chatFileSaved ->
                            val item =
                                videoFileList.find { fileList -> chatFileSaved.pushKey == fileList.pushKey }
                            item?.download =
                                Download(chatFileSaved.downloadState, chatFileSaved.localUri)
                        }

                        val duplicateItems = videoFileList.filter { it.fileUrl == "" }
                        videoFileList -= duplicateItems

                        val unsupportedFiles = videoFileList.filter { it.pushKey == "" }
                        videoFileList -= unsupportedFiles

                        videoFileList.sortByDescending { it.serverTimestamp }

                        requireActivity().runOnUiThread {
                            populateFileList()
                        }
                    }
                }

            })

    }

    private fun populateFileList() {
        combinedFileList.clear()
        combinedFileList.addAll(fileList)
        combinedFileList.addAll(videoFileList)
        combinedFileList.sortByDescending { it.serverTimestamp }
        if (allFilesListAdapter == null) {
            allFilesListAdapter = AllFilesListAdapter()
            allFilesListAdapter?.setOnItemClickListener(this)
            allFilesListAdapter?.setFileList(combinedFileList)
            binding.filesListRV.adapter = allFilesListAdapter
            allFilesListAdapter?.notifyDataSetChanged()
        } else {

            allFilesListAdapter?.setFileList(combinedFileList)
            allFilesListAdapter?.notifyDataSetChanged()


        }
    }

    override fun onDestroy() {
        super.onDestroy()
        roomFilesListViewModel.unsubscribeToFirebaseDB(args.roomId, args.clubId)
    }


    override fun onItemClick(view: View?, position: Int, data: FileChatMessageData?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getChatMessage(
                args.roomId,
                args.clubId,
                data?.pushKey
            ) {
                it.result?.getValue(RoomChatMessage::class.java)?.let {
                    if (data?.senderId == Prefs.getString(Constants.USER_ID)) {

                        val i = Intent(Intent.ACTION_VIEW)
                        val file = File(it.objectProperties?.localUri)
                        val uri = FileProvider.getUriForFile(
                            requireContext(),
                            "gg.turnip.android.fileprovider",
                            file
                        )
                        
                        i.setDataAndType(uri, file.mimeType)
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        val pm: PackageManager = requireContext().packageManager
                        val info: ResolveInfo? =
                            pm.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
                        if (info != null) {
                            startActivity(i)
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Cannot find application to open file",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        if (data?.download != null && data.download?.downloadState == DownloadState.DOWNLOADED.value) {
                            val i = Intent(Intent.ACTION_VIEW)
                            val file = File(data.download?.fileSavedUri)
                            val uri = FileProvider.getUriForFile(
                                requireContext(),
                                "gg.turnip.android.fileprovider",
                                file
                            )
                            i.setDataAndType(uri, file.mimeType)
                            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            val pm: PackageManager = requireContext().packageManager
                            val info: ResolveInfo? =
                                pm.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY)
                            if (info != null) {
                                startActivity(i)
                            } else {
                                Toast.makeText(
                                    requireContext(),
                                    "Cannot find application to open file",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else
                            onDownloadClicked(it)
                    }
                }
            }

    }

    fun onDownloadClicked(data: RoomChatMessage?) {
        if (RoomPermissionUtil.checkFileReadWritePermission(requireContext())) {
            RoomPermissionUtil.requestFileReadWritePermission(
                this,
                "We require read external permission to download file"
            )
        } else {
            val workManager = WorkManager.getInstance(requireContext())
            val workManagerData: Data.Builder = Data.Builder()
            workManagerData.putString("room_id", args.roomId)
            workManagerData.putString("club_id", args.clubId)
            workManagerData.putString("object_key", data?.objectKey)
            workManagerData.putString("push_key", data?.pushKey)
            workManagerData.putString("chat_message_type", data?.type)
            val workRequest = OneTimeWorkRequest.Builder(FileDownloadWorker::class.java)
                .setInputData(workManagerData.build())
                .build()
            workManager.getWorkInfoByIdLiveData(workRequest.id)
                .observe(this.viewLifecycleOwner) { workInfo: WorkInfo? ->
                    if (workInfo != null) {
                        val progress = workInfo.progress
                        val type = progress.getString(FileDownloadWorker.ARG_WORK_TYPE)
                        val value = progress.getInt(FileDownloadWorker.ARG_PROGRESS, 0)
                        Log.d("WorkerProgress", " Type $type and progress $value ")
                        when (type) {
                            "file" -> {
                                if (value == 100)
                                    Toast.makeText(
                                        requireContext(),
                                        "File saved in Download's folder.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                            "image" -> {
                                if (value == 100)
                                    Toast.makeText(
                                        requireContext(),
                                        "Image saved to gallery",
                                        Toast.LENGTH_SHORT
                                    ).show()
                            }
                        }
                    }
                }
            workManager.enqueue(workRequest)
        }
    }
}