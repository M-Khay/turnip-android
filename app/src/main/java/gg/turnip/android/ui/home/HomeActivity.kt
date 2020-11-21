package gg.turnip.android.ui.home

import android.content.Intent
import kotlinx.android.synthetic.main.activity_main.*
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.viewpager2.adapter.FragmentStateAdapter
import gg.turnip.android.R
import gg.turnip.streamer.StreamerNavHostFragment

class HomeActivity : AppCompatActivity() {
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

    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val streamerFragment = supportFragmentManager.fragments[1] as StreamerNavHostFragment
        streamerFragment.onNewIntent(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
    }
}