package com.rooms.ui.zap

import android.app.Activity
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toFile
import androidx.fragment.app.viewModels
import androidx.work.*
import com.anggrayudi.storage.file.mimeType
import com.esafirm.imagepicker.model.Image
import com.example.turnip_media_creator.api.MediaCreatorAPI
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.zap.home.HomeZapSharedViewModel
import com.rooms.ui.zap.worker.UploadZapWorker
import com.rooms.util.RoomMediaUtil
import com.rooms.util.StorageUtils
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Log
import java.io.File

open class BaseZapFragment : BaseNavFragment() {

    val homeZapSharedViewModel: HomeZapSharedViewModel by viewModels()
//  var selectedMedia: Image? = null
    var selectedZapId: String? = null
    var forceRefresh: Boolean = false
    var isLoadingMoreZaps: Boolean = false


    val intentLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when(result.resultCode){
               Activity.RESULT_OK->{
                   val uri = result.data?.getParcelableExtra<Uri>("uri")
                   Log.d(TAG, "uri: $uri")
                   uri?.let {
////                       selectedMedia = Image(StorageUtils.getImageIdForPath(it), "zaps_file", it)
                       onImageSelected(uri)
                   }
                }
                Activity.RESULT_CANCELED->{
                    selectedZapId= null
                }
            }
        }

    fun launchZapMediaCreator() {
        TurnipPlatformApiImpl.getApp().getAPI(MediaCreatorAPI::class.java)
            ?.launchZapMediaCreator(intentLauncher, requireActivity())
    }

    fun onImageSelected(selectedMediaUri : Uri) {

//        val file = StorageUtils.copyFileIntoFilesDir(requireContext(), selectedMedia?.uri!!)
//        val file = selectedMedia?.uri?.toFile()
        val mimeTypes = listOf(
            "video/mp4",
            "video/quicktime",
            "video/x-msvideo",
            "video/x-ms-wmv"
        )
        val workManager = WorkManager.getInstance(requireContext())
//      RoomMediaUtil.getFileMimeType(selectedMedia?.uri,requireContext())

        val workManagerData: Data.Builder = Data.Builder()
//        if (mimeTypes.contains(selectedMedia?.mimeType)) {
//            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "video")
//            workManagerData.putString("image_uri", selectedMedia?.path)
//        } else {
            workManagerData.putString(UploadZapWorker.CONTENT_TYPE, "image")
            workManagerData.putString("image_uri", selectedMediaUri.toString())
//        }
        workManagerData.putString("club_id", AuthPrefsUtil.getPrimaryClubId())
        if (selectedZapId == null) {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap")
        } else {
            workManagerData.putString(UploadZapWorker.ARG_WORK_TYPE, "post_zap_back")
            workManagerData.putString(UploadZapWorker.PARENT_ZAP_ID, selectedZapId)
            selectedZapId = null
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED).build()

        val workRequest = OneTimeWorkRequest.Builder(UploadZapWorker::class.java)
            .setInputData(workManagerData.build())
            .setConstraints(constraints)
            .build()

        workManager.getWorkInfoByIdLiveData(workRequest.id)
            .observe(this.viewLifecycleOwner) { workInfo ->
                Log.d(TAG, "uploadZap $workInfo ")
                if (workInfo != null) {
                    val progress = workInfo.progress
                    val value = progress.getInt(UploadZapWorker.ARG_PROGRESS, 0)
                    val postedZapID = progress.getString(UploadZapWorker.POSTED_ZAP_ID)
                    Log.d("PostedZapDetails", "$value $postedZapID")
                    if (value == 100) {
                        homeZapSharedViewModel.saveLastPostedZapId(postedZapID)
                        postedZapID?.let {
                            onZapUploaded(it)
                        }
                    }
                }
            }
        workManager.enqueue(workRequest)
    }

    open fun onZapUploaded(postedZapID: String) {
        //define in the respective class
    }

    companion object {
        const val TAG = "BaseZapFragment"
    }

}