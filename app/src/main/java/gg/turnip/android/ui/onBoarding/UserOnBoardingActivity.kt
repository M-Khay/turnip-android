package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.android.R
import io.michaelrocks.libphonenumber.android.CountryCodeToRegionCodeMap.getCountryCodeToRegionCodeMap

class UserOnBoardingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_onboarding)
        android.util.Log.d("Countrycode", getCountryCodeToRegionCodeMap().toString())
    }
}