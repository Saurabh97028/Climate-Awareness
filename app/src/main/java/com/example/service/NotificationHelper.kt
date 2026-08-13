package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.data.ClimateRepository

class NotificationHelper(private val context: Context) {

    private val channelId = "climate_awareness_channel"
    private val emergencyChannelId = "climate_emergency_alerts_channel"
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Climate Awareness Daily Updates"
            val descriptionText = "Daily climate facts and green tips notifications"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            notificationManager.createNotificationChannel(channel)

            // High Priority Emergency Alert Channel
            val emergencyName = "🚨 Climate Emergency Alerts (Admin)"
            val emergencyDesc = "High-priority severe weather and disaster warning notifications"
            val emergencyChannel = NotificationChannel(emergencyChannelId, emergencyName, NotificationManager.IMPORTANCE_HIGH).apply {
                description = emergencyDesc
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
            }
            notificationManager.createNotificationChannel(emergencyChannel)
        }
    }

    fun sendTestFactNotification() {
        val repo = ClimateRepository(context)
        val fact = repo.getRandomFact()
        sendNotification("Daily Climate Fact: ${fact.category}", fact.fact, 1001)
    }

    fun sendTestTipNotification() {
        val repo = ClimateRepository(context)
        val tip = repo.getRandomTip()
        sendNotification("Daily Green Tip: ${tip.category}", tip.tip, 1002)
    }

    fun sendEmergencyAlert(title: String, message: String, notificationId: Int = System.currentTimeMillis().toInt()) {
        val builder = NotificationCompat.Builder(context, emergencyChannelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("🚨 $title")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText("⚠️ URGENT ADVISORY:\n$message"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    }

    private fun sendNotification(title: String, message: String, notificationId: Int) {
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    }
}

