package gg.turnip.auth.network.data

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.android.parcel.Parcelize
import java.io.Serializable

@Keep
@Parcelize
data class UserInterestObject(
    val _id: String,
    var name: String,
    val bgColor: String,
    val imageUrl: String,
    var isSelected:Boolean = false
): Parcelable, Serializable