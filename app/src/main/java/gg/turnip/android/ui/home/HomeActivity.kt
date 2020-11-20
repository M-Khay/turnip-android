package gg.turnip.android.ui.home

import kotlinx.android.synthetic.main.activity_main.*
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import gg.turnip.android.R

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
}