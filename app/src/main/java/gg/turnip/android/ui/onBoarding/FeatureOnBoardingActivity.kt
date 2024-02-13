package gg.turnip.android.ui.onBoarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.viewpager.widget.ViewPager
import com.rd.animation.type.AnimationType
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.android.R
import gg.turnip.android.databinding.ActivityFeatureOnboardingBinding
import gg.turnip.android.ui.home.HomeActivity
import gg.turnip.android.util.Constants
import gg.turnip.auth.util.Prefs
import gg.turnip.streamer.utils.Constants.NEW_FEATURE_NUMBER


class FeatureOnBoardingActivity : AppCompatActivity() {

    companion object {
        const val PAGE_COUNT = 3
        const val SCREEN_1 = 1
        const val SCREEN_2 = 2
        const val SCREEN_3 = 3

        fun isNewFeatureOnboardingRequired(): Boolean = Prefs.getBoolean(NEW_FEATURE_NUMBER)
    }

    lateinit var mBinding : ActivityFeatureOnboardingBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AnalyticsApiImpl.setScreen(
            this@FeatureOnBoardingActivity, Constants.ON_BOARDING, Constants.PROP_ON_BOARDING_1)
        updateStatusColor(R.color.colorSelected)
        mBinding = DataBindingUtil.setContentView(this,R.layout.activity_feature_onboarding)
        setContentView(R.layout.activity_feature_onboarding)
        initialise()
        mBinding.btnGetStarted.setOnClickListener {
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
                mBinding.btnGetStarted.text = resources.getString(R.string.get_started)
                configureGeneralOnboardingViews()
            }
            Prefs.getBoolean(NEW_FEATURE_NUMBER) -> {
                mBinding.btnGetStarted.text = resources.getString(R.string.try_it)
                configureFeatureOnboardingViews()
            }
            else -> {

            }
        }
    }

    private fun configureFeatureOnboardingViews() {
        mBinding.pager.visibility = View.GONE
        mBinding.pageindicator.visibility = View.GONE
        val fragmentTransaction = supportFragmentManager.beginTransaction()
        fragmentTransaction.add(
            R.id.feature_fragment_container,
            NewFeatureOnboardingFragment()
        )
        fragmentTransaction.commit()
    }


    private fun configurePagerAdapter() {
        mBinding.pager.adapter = OnBoardingAdapter(supportFragmentManager, true)
        mBinding.pageindicator.setViewPager(mBinding.pager)
        mBinding.pager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {

            }

            override fun onPageSelected(position: Int) {
                mBinding.pageindicator.selection = position
                when (position + 1) {
                    SCREEN_1 -> {
                        AnalyticsApiImpl.setScreen(
                            this@FeatureOnBoardingActivity,
                            Constants.ON_BOARDING,
                            Constants.PROP_ON_BOARDING_1
                        )
                        updateStatusColor(R.color.colorSelected)
                        updateBackgroundColor(R.drawable.onboarding_background)

                    }
                    SCREEN_2 -> {
                        AnalyticsApiImpl.setScreen(
                            this@FeatureOnBoardingActivity,
                            Constants.ON_BOARDING,
                            Constants.PROP_ON_BOARDING_2
                        )
                        updateStatusColor(R.color.colorSelected)
                        updateBackgroundColor(R.drawable.onboarding_background)

                    }
                    SCREEN_3 -> {
                        AnalyticsApiImpl.setScreen(
                            this@FeatureOnBoardingActivity,
                            Constants.ON_BOARDING,
                            Constants.PROP_ON_BOARDING_3
                        )
                        updateStatusColor(R.color.colorPrimaryDark)
                        updateBackgroundColor(R.drawable.onboarding_background_screen3)
                    }
                }
            }
        })
    }


    private fun configureGeneralOnboardingViews() {
        mBinding.featureFragmentContainer.visibility = View.GONE
        configurePagerAdapter()

        mBinding.pageindicator.count = 3
        mBinding.pageindicator.setAnimationType(AnimationType.WORM)

    }

    fun updateStatusColor(@ColorRes colorId: Int) {
        try {
            window.statusBarColor = ContextCompat.getColor(this, colorId)
        } catch (e: Exception) {
        }
    }

    private fun updateBackgroundColor(onboardingBackground: Int) {
        mBinding.parentLayout.setBackgroundResource(onboardingBackground)
    }



}


