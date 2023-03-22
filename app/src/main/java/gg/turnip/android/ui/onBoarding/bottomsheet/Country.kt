package gg.turnip.android.ui.onBoarding.bottomsheet

import com.google.errorprone.annotations.Keep

@Keep
data class Country(var countryName: String, var countryPhoneCode: Int, var countryNameCode: String, var isSelected:Boolean = false)
