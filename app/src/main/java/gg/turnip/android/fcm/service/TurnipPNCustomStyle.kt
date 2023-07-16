package gg.turnip.android.fcm.service

import android.annotation.SuppressLint
import android.content.res.Resources
import android.graphics.Color
import android.os.Build
import android.os.SystemClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.RestrictTo
import androidx.core.app.NotificationBuilderWithBuilderAccessor
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import gg.turnip.android.R
import java.text.NumberFormat

class TurnipPNCustomStyle(val user: String, person: Person) :NotificationCompat.DecoratedCustomViewStyle() {

    @SuppressLint("RestrictedApi")
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
    override fun makeContentView(builder: NotificationBuilderWithBuilderAccessor?): RemoteViews? {
        val notificationLayout = RemoteViews(user, R.layout.notification_style_small)
        return notificationLayout
    }

  /*  @Override
    private fun createRemoteViews(innerView: RemoteViews, showActions: Boolean): RemoteViews? {
        val remoteViews = applyStandardTemplate(
            true *//* showSmallIcon *//*,
            R.layout.notification_template_custom_big, false *//* fitIn1U *//*
        )
        remoteViews.removeAllViews(R.id.actions)
        var actionsVisible = false

        // In the UI contextual actions appear separately from the standard actions, so we
        // filter them out here.
//        val nonContextualActions = getNonContextualActions(mBuilder.mActions)
//        if (showActions && nonContextualActions != null) {
//            val numActions = Math.min(nonContextualActions.size, MAX_ACTION_BUTTONS)
//            if (numActions > 0) {
//                actionsVisible = true
//                for (i in 0 until numActions) {
//                    val button = generateActionButton(nonContextualActions[i])
//                    remoteViews.addView(R.id.actions, button)
//                }
//            }
//        }
        val actionVisibility = if (actionsVisible) View.VISIBLE else View.GONE
        remoteViews.setViewVisibility(R.id.actions, actionVisibility)
        remoteViews.setViewVisibility(R.id.action_divider, actionVisibility)
        buildIntoRemoteViews(remoteViews, innerView)
        return remoteViews
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
    override fun buildIntoRemoteViews(
        outerView: RemoteViews,
        innerView: RemoteViews
    ) {
        // this needs to be done fore the other calls, since otherwise we might hide the wrong
        // things if our ids collide.
        hideNormalContent(outerView)
        outerView.removeAllViews(R.id.notification_main_column)
        outerView.addView(R.id.notification_main_column, innerView.clone())
        outerView.setViewVisibility(R.id.notification_main_column, View.VISIBLE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // Adjust padding depending on font size.
            outerView.setViewPadding(
                R.id.notification_main_column_container,
                0, calculateTopPadding(), 0, 0
            )
        }
    }
*/


    @SuppressLint("RestrictedApi")
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP_PREFIX)
    override fun applyStandardTemplate(
        showSmallIcon: Boolean,
        resId: Int, fitIn1U: Boolean
    ): RemoteViews {
        val notificationLayout = RemoteViews(user, R.layout.notification_style_big)
        return notificationLayout
    }

}