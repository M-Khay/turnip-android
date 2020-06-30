package gg.turnip.android.onBoarding

import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager.widget.ViewPager
import gg.turnip.android.MainActivity
import gg.turnip.android.R
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.activity_onboarding.*


class OnBoardingActivity : AppCompatActivity() {

    companion object {
        const val PAGE_COUNT = 3
        const val SCREEN_1 = 1
        const val SCREEN_2 = 2
        const val SCREEN_3 = 3
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }

        //will move it to splash , once logo  is done
        if (!Prefs.getBoolean(Constants.IS_FIRST_TIME_USER)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        updateStatusColor(R.color.colorFirstOnBoardingEnd)
        setContentView(R.layout.activity_onboarding)
        configureOnboardingViews()
        configurePagerAdapter()
    }


    private fun configurePagerAdapter() {
        pager.adapter = OnBoardingAdapter(supportFragmentManager, true)
        pageindicator.setViewPager(pager)
        pager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {
                //do nothing
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                //do nothing
            }

            override fun onPageSelected(position: Int) {
                when (position + 1) {
                    SCREEN_1 -> updateStatusColor(R.color.colorFirstOnBoardingEnd)
                    SCREEN_2 -> updateStatusColor(R.color.colorSecondOnBoardingEnd)
                    SCREEN_3 -> updateStatusColor(R.color.colorThirdOnBoardingEnd)
                }
                if ((pager.currentItem) < (PAGE_COUNT - 1)) {
                    pageindicator.visibility = View.VISIBLE
                } else {
                    pageindicator.visibility = View.GONE
                    //  show get started--
                }
            }
        })
    }

    private fun configureOnboardingViews() {
        /*
             setOnClickListener {

                 if (pager.currentItem < (PAGE_COUNT - 1)) {
                     pager.currentItem = (pager.currentItem + 1)
                 }
             }*/
    }

    fun updateStatusColor(@ColorRes colorId: Int) {
        try {
            window.statusBarColor = ContextCompat.getColor(this, colorId)
        } catch (e: Exception) {
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val window: Window = window
        window.setFormat(PixelFormat.RGBA_8888)
    }
}
