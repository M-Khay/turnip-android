package gg.turnip.streamer.ui.screenRecorder

import android.os.Bundle
import android.os.Environment
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.android.recorder_api.ScreenRecorderApi.Companion.RECORD_FOLDER
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.databinding.FragmentRecrodingListBinding
import gg.turnip.streamer.ui.RecordingListAdapter
import gg.turnip.streamer.utils.Log
import kotlinx.parcelize.Parcelize
import java.io.File
import java.text.SimpleDateFormat

class RecordingListFragment : BaseNavFragment() {

    private val mBinding by viewBinding(FragmentRecrodingListBinding::bind)

    @Parcelize
    data class RecordingListModel(val fileName: String, val timeStamp: String, val path: String) :
        Parcelable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val path = Environment.getExternalStorageDirectory()
            .toString() + File.separator + Environment.DIRECTORY_DCIM + File.separator + RECORD_FOLDER
        Log.d("Files", "Path: $path")
        val f = File(path)
        val file = f.listFiles()

        file?.let {

//        Log.d("Files", "Size: " + file.size)
            val recordingList: ArrayList<RecordingListFragment.RecordingListModel> = ArrayList()
            for (i in file.indices) {
                //here populate your listview
                if (!file[i].isHidden) {
                    val sdf = SimpleDateFormat("MM/dd/yyyy HH:mm:ss")

                    recordingList.add(
                        RecordingListFragment.RecordingListModel(
                            file[i].name,
                            sdf.format(file[i].lastModified()),
                            file[i].path
                        )
                    )
                }
            }

            if (recordingList.isEmpty() || recordingList.size == 0) {
                mBinding.emptyView.visibility = View.VISIBLE
            } else {
                mBinding.emptyView.visibility = View.GONE
            }
            showRecordingsList(recordingList)
        }
        if (file == null) {
            mBinding.emptyView.visibility = View.VISIBLE
        }


        wireClickListener()
    }

    private fun wireClickListener() {
        mBinding.btnBack.setOnClickListener {
            requireActivity().onBackPressed()
        }
    }

    private fun showRecordingsList(recordingList: List<RecordingListModel>) {
//        val recordingList = arguments?.getParcelableArrayList<RecordingListModel>("ARG_PARAM1")
        val sortedRecordingList = recordingList.sortedByDescending {  it.epochTime() }
        if (mBinding.rvRecordingList.adapter == null) {
            this.mBinding.rvRecordingList.layoutManager = LinearLayoutManager(requireContext())
            mBinding.rvRecordingList.itemAnimator = null
            val recordingListAdapter = RecordingListAdapter(
                sortedRecordingList ?: emptyList<RecordingListModel>(), requireContext()
            )
            mBinding.rvRecordingList.adapter = recordingListAdapter
        }
    }

    companion object {

        fun newInstance(fileList: ArrayList<RecordingListModel>) =
            RecordingListFragment().apply {
                arguments = Bundle().apply {
                    putParcelableArrayList("ARG_PARAM1", fileList)
                }
            }
    }
}

fun RecordingListFragment.RecordingListModel.epochTime() : Long {
    val sdf = SimpleDateFormat("MM/dd/yyyy HH:mm:ss")
    return sdf.parse(this.timeStamp).time
}