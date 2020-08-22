package gg.turnip.android.onBoarding

import android.animation.ArgbEvaluator
import android.graphics.PixelFormat
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Window
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager.widget.ViewPager
import com.rd.animation.type.AnimationType
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.R
import gg.turnip.android.util.Constants
import kotlinx.android.synthetic.main.activity_onboarding.*


class OnBoardingActivity : AppCompatActivity() {

    companion object {
        const val PAGE_COUNT = 3
        const val SCREEN_1 = 1
        const val SCREEN_2 = 2
        const val SCREEN_3 = 3
    }

    val colorList = ArrayList<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        AnalyticsApiImpl.setScreen(
            this@OnBoardingActivity, Constants.ON_BOARDING, Constants.PROP_ON_BOARDING_1
        )
        updateStatusColor(R.color.colorFirstOnBoardingEnd)
        setContentView(R.layout.activity_onboarding)
        configureOnboardingViews()
        configurePagerAdapter()
    }


    private fun configurePagerAdapter() {
        val evaluator = ArgbEvaluator()
        pager.adapter = OnBoardingAdapter(supportFragmentManager, true)
        pageindicator.setViewPager(pager)
        pager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                parentLayout.setBackgroundColor(
                    evaluator.evaluate(
                        positionOffset,
                        colorList[position],
                        colorList[if (position == 2) position else position + 1]
                    ) as Int
                )

            }

            override fun onPageSelected(position: Int) {
                pageindicator.selection = position
                when (position + 1) {
                    SCREEN_1 -> {
                        AnalyticsApiImpl.setScreen(
                            this@OnBoardingActivity, Constants.ON_BOARDING, Constants.PROP_ON_BOARDING_1
                        )
                        updateStatusColor(R.color.colorFirstOnBoardingEnd)
                    }
                    SCREEN_2 -> {
                        AnalyticsApiImpl.setScreen(
                            this@OnBoardingActivity, Constants.ON_BOARDING, Constants.PROP_ON_BOARDING_2
                        )
                        updateStatusColor(R.color.colorSecondOnBoardingEnd)
                    }
                    SCREEN_3 -> {
                        AnalyticsApiImpl.setScreen(
                            this@OnBoardingActivity, Constants.ON_BOARDING, Constants.PROP_ON_BOARDING_3
                        )
                        updateStatusColor(R.color.colorThirdOnBoardingEnd)
                    }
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
        colorList.add(ContextCompat.getColor(this, R.color.colorFirstOnBoarding))
        colorList.add(ContextCompat.getColor(this, R.color.colorSecondOnBoardingEnd))
        colorList.add(ContextCompat.getColor(this, R.color.colorThirdOnBoardingEnd))

        pageindicator.count = 3
        pageindicator.setAnimationType(AnimationType.WORM)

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


