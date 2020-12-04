package gg.turnip.android.ui.onBoarding

import android.animation.ArgbEvaluator
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.viewpager.widget.ViewPager
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rd.animation.type.AnimationType
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import gg.turnip.android.R
import gg.turnip.android.`attribution-partner`.AttributionApiImpl
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.activity_onboarding.*
import kotlinx.android.synthetic.main.onboarding_bottom_layout.*


class OnBoardingActivity : AppCompatActivity() {

    companion object {
        const val PAGE_COUNT = 3
        const val SCREEN_1 = 1
        const val SCREEN_2 = 2
        const val SCREEN_3 = 3

        // increment this number everytime you want to show onboarding screen/screen's for a new feature.
        const val NEW_FEATURE_NUMBER = "4"

        fun isNewFeatureOnboardingRequired(): Boolean = Prefs.getBoolean(NEW_FEATURE_NUMBER)
    }


    val colorList = ArrayList<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AnalyticsApiImpl.setScreen(
            this@OnBoardingActivity, Constants.ON_BOARDING, Constants.PROP_ON_BOARDING_1
        )
        updateStatusColor(R.color.colorSelected)
        setContentView(R.layout.activity_onboarding)
        initialise()

        btnGetStarted.setOnClickListener {
            Prefs.putBoolean(gg.turnip.streamer.utils.Constants.IS_FIRST_TIME_USER, false)
            Prefs.putBoolean(NEW_FEATURE_NUMBER, false)
            AnalyticsApiImpl.track(
                this,
                gg.turnip.android.util.Constants.TRACK_COMPLETE_ON_BOARDING
            )
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
    }

    private fun initialise() {
        when {
            Prefs.getBoolean(gg.turnip.streamer.utils.Constants.IS_FIRST_TIME_USER) -> {
                btnGetStarted.text = resources.getString(R.string.get_started)
                configureGeneralOnboardingViews()
            }
            Prefs.getBoolean(NEW_FEATURE_NUMBER) -> {
                btnGetStarted.text = resources.getString(R.string.try_it)
                configureFeatureOnboardingViews()
            }
            else -> {

            }
        }
    }

    private fun configureFeatureOnboardingViews() {
        pager.visibility = View.GONE
        pageindicator.visibility = View.GONE
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.add(
            R.id.feature_fragment_container,
            NewFeatureOnboardingFragment()
        )
        fragmentTransaction.commit()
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
                            this@OnBoardingActivity,
                            Constants.ON_BOARDING,
                            Constants.PROP_ON_BOARDING_1
                        )
                        updateStatusColor(R.color.colorSelected)
                    }
                    SCREEN_2 -> {
                        AnalyticsApiImpl.setScreen(
                            this@OnBoardingActivity,
                            Constants.ON_BOARDING,
                            Constants.PROP_ON_BOARDING_2
                        )
                        updateStatusColor(R.color.colorSelected)
                    }
                    SCREEN_3 -> {
                        AnalyticsApiImpl.setScreen(
                            this@OnBoardingActivity,
                            Constants.ON_BOARDING,
                            Constants.PROP_ON_BOARDING_3
                        )
                        updateStatusColor(R.color.colorSelected)
                    }
                }
            }
        })
    }

    private fun configureGeneralOnboardingViews() {
        feature_fragment_container.visibility = View.GONE
        configurePagerAdapter()
        colorList.add(ContextCompat.getColor(this, R.color.colorSelected))
        colorList.add(ContextCompat.getColor(this, R.color.colorSelected))
        colorList.add(ContextCompat.getColor(this, R.color.colorSelected))

        pageindicator.count = 3
        pageindicator.setAnimationType(AnimationType.WORM)

    }

    fun updateStatusColor(@ColorRes colorId: Int) {
        try {
            window.statusBarColor = ContextCompat.getColor(this, colorId)
        } catch (e: Exception) {
        }
    }


}


