package gg.turnip.streamer.utils

import android.content.Context
import android.content.Intent
import android.net.Uri




object RandomUtils {

    fun launchURLinChrome(url : String?, context: Context) {
        url?.let {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(sanitiseURL(url)))
            context.startActivity(browserIntent)
        }
    }

    private fun sanitiseURL(url: String): String {
        if (!url.startsWith("http://") && !url.startsWith("https://"))  {
            return "http://$url"
        }
        return url
    }
}