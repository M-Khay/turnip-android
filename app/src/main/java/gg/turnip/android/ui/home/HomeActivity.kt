package gg.turnip.android.ui.home

import android.content.Intent
import kotlinx.android.synthetic.main.activity_main.*
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import gg.turnip.android.R
import gg.turnip.api.StreamerApi
import gg.turnip.platform.TurnipActivity
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.StreamerNavHostFragment

class HomeActivity : AppCompatActivity(), TurnipActivity {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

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

    override fun toggleBottomNavigationViewVisibility(visibility: Boolean) {
        bottomNavigationMenu.visibility = if (visibility) View.VISIBLE else View.GONE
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
    }
}