package gg.turnip.android.ui.onBoarding

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import gg.turnip.android.R
import gg.turnip.android.util.AppSignatureHelper
import gg.turnip.streamer.utils.Log
import io.michaelrocks.libphonenumber.android.CountryCodeToRegionCodeMap.getCountryCodeToRegionCodeMap


class UserOnBoardingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_onboarding)
        android.util.Log.d("Countrycode", getCountryCodeToRegionCodeMap().toString())
        val appSignatureHelper = AppSignatureHelper(this)
        val appSignation = appSignatureHelper.appSignatures
        Toast.makeText(this,appSignation.toString() , Toast.LENGTH_LONG).show()
        Log.d("AppSignature", appSignation.toString())
    }
}