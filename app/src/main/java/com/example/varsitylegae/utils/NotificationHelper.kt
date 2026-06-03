package com.example.varsitylegae.utils

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.example.varsitylegae.R

object NotificationHelper {
    private const val SYNC_CHANNEL_ID = "sync_channel"
    private const val ALERT_CHANNEL_ID = "property_alerts"

    fun showSyncNotification(context: Context, title: String, message: String) {
        showNotification(context, SYNC_CHANNEL_ID, "Sync Status", title, message, "varsitylegae://mylistings")
    }

    fun showPropertyAlert(context: Context, propertyName: String, price: Double) {
        showNotification(
            context,
            ALERT_CHANNEL_ID,
            "Property Alerts",
            "New Property Match!",
            "$propertyName is now available for BWP $price",
            "varsitylegae://home"
        )
    }

    private fun showNotification(
        context: Context,
        channelId: String,
        channelName: String,
        title: String,
        message: String,
        deepLink: String
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(Intent.ACTION_VIEW, deepLink.toUri()).apply {
            `package` = context.packageName
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            (System.currentTimeMillis() % 10000).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}
