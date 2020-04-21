package gg.turnip.streamer

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class StreamerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_streamer)
    }

    companion object {
        fun launch(activity: Activity) {
            val intent = Intent(activity, StreamerActivity::class.java)
            activity.startActivity(intent)
        }
    }
}
