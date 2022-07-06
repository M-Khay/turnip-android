package gg.turnip.streamer.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.screenRecorder.RecordingListFragment
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderQuality.RecorderQualityAdapter
import kotlinx.android.synthetic.main.recording_list_view.view.*
import java.io.File

class RecordingListAdapter(private val recordingList: List<RecordingListFragment.RecordingListModel>,
                           private val context: Context) : RecyclerView.Adapter<RecordingListAdapter.DataObjectHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordingListAdapter.DataObjectHolder {
        return DataObjectHolder(
            LayoutInflater.from(context).inflate(R.layout.recording_list_view, parent, false)
        )
    }
    override fun getItemCount(): Int {
        return recordingList.size
    }




    override fun onBindViewHolder(holder: DataObjectHolder, position: Int) {
        val data =  recordingList[position]
        holder.tvName.text = data.fileName

        holder.tvTimeStamp.text = data.timeStamp
        Glide.with( context )
            .load( Uri.fromFile( File( data.path ) ) )
            .into( holder.ivThumbnail );

        holder.itemView.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(data.path))
                intent.setDataAndType(Uri.parse(data.path), "video/mp4")
                context.startActivity(intent)
            } catch (exception : ActivityNotFoundException) {
                Toast.makeText(context,"No Video Player Application installed",Toast.LENGTH_LONG).show()
            }
        }
    }



    inner class DataObjectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName = itemView.tvName!!
        val ivThumbnail = itemView.ivThumbnail!!
        val tvTimeStamp = itemView.timestamp
    }

}