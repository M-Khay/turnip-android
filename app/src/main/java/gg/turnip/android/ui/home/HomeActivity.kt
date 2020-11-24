package gg.turnip.android.ui.home

import android.content.Intent
import kotlinx.android.synthetic.main.activity_main.*
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.rooms.network.remote.data.MeResponse
import gg.turnip.android.R
import gg.turnip.api.StreamerApi
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success

class HomeActivity : AppCompatActivity() {
    private val viewModel : HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        wireObserver()
        val adapter = HomeActivityAdapter(this)
        viewPager!!.adapter = adapter
        bottomNavigationMenu.itemIconTintList = null
        bottomNavigationMenu.setOnNavigationItemSelectedListener {

            when (it.itemId) {
                R.id.navigation_room -> {
                    viewPager.setCurrentItem(0, false)
                    return@setOnNavigationItemSelectedListener true

                }
                R.id.navigation_streamer -> {
                    viewPager.setCurrentItem(1, false)
                    return@setOnNavigationItemSelectedListener true
                }
            }
            false
        }

        //Open streamer page
        if (TurnipPlatformApiImpl.getApp()
                .getAPI(StreamerApi::class.java)?.isStreamerFlow(intent) == true
        ) {
            viewPager.currentItem = 2
        }

    }

    private fun wireObserver() {
        viewModel.meResponse.observe(this, Observer {
            onMeDataReceived(it)
        })
    }

    private fun onMeDataReceived(it: StatefulResult<MeResponse>) {
        when(it) {
            is Success<MeResponse> -> {
                refreshView()
            }
        }
    }

    private fun refreshView() {

    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val streamerFragment = when(viewPager.currentItem) {
            1 -> supportFragmentManager.findFragmentByTag("f" + viewPager.currentItem) as StreamerNavHostFragment
            else -> null
        }
        streamerFragment?.onNewIntent(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SignInActivity.RC_SIGN_IN) {
            val token = data?.getStringExtra(SignInActivity.ACCESS_TOKEN)
            token?.let {
                val type = data.getStringExtra("type")
                if (type == SignInActivity.GOOGLE_SIGN_IN) {
                    onGoogleAccessToken(it)
                } else if (type == SignInActivity.FB_SIGN_IN) {
                    onFBAccessToken(it)
                }
            }
        }
    }

    private fun onFBAccessToken(token: String) {
        viewModel.syncFBAccessToken(token,this)
    }

    private fun onGoogleAccessToken(token: String) {
        viewModel.syncGoogleAccessToken(token,this)
    }

    companion object {
        const val TAG = "HomeActivity"
    }
}