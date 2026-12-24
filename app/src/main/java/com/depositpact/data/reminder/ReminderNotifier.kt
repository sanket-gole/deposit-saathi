package com.depositpact.data.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.depositpact.MainActivity
import com.depositpact.R
import com.depositpact.domain.model.ReminderKind
import com.depositpact.domain.model.Rental
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class ReminderNotifier @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)

    /** Returns false if the user does not allow notifications, so that it can be tried again later. */
    fun show(rental: Rental, kind: ReminderKind, today: LocalDate): Boolean {
        val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!allowed || !manager.areNotificationsEnabled()) return false

        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.reminder_channel))
                .build(),
        )
        val body = context.getString(
            when (kind) {
                ReminderKind.WEEK_BEFORE, ReminderKind.DAY_BEFORE -> R.string.reminder_before
                ReminderKind.MOVE_OUT_DAY -> R.string.reminder_move_out_day
                ReminderKind.WEEK_AFTER -> R.string.reminder_after
            },
        )
        val days = ChronoUnit.DAYS.between(today, rental.moveOutDate).toInt()
        val title = when (kind) {
            ReminderKind.WEEK_BEFORE, ReminderKind.DAY_BEFORE ->
                context.resources.getQuantityString(R.plurals.reminder_days_left, days, days)
            ReminderKind.MOVE_OUT_DAY -> context.getString(R.string.reminder_title_move_out)
            ReminderKind.WEEK_AFTER -> context.getString(R.string.reminder_title_after)
        }
        val open = PendingIntent.getActivity(
            context,
            rental.id.hashCode(),
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_RENTAL_ID, rental.id)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        manager.notify(
            rental.id.hashCode(), // One per room: a newer reminder replaces the older one.
            NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n${rental.address}"))
                // The address stays hidden on a locked screen.
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setContentIntent(open)
                .setAutoCancel(true)
                .build(),
        )
        return true
    }

    private companion object {
        const val CHANNEL = "move_out"
    }
}
