package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import com.example.MainActivity
import com.example.R
import com.example.data.local.entity.NotificationChannelType
import com.example.data.local.entity.ReminderEntity

interface NotificationEscalationProvider {
    val channel: NotificationChannelType
    fun dispatch(context: Context, title: String, message: String, phone: String?)
}

class PushEscalationAdapter : NotificationEscalationProvider {
    override val channel = NotificationChannelType.PUSH
    override fun dispatch(context: Context, title: String, message: String, phone: String?) {
        ReminderScheduler.showLocalNotification(context, title, message, System.currentTimeMillis().toInt())
    }
}

class SmsComposerEscalationAdapter : NotificationEscalationProvider {
    override val channel = NotificationChannelType.SMS
    override fun dispatch(context: Context, title: String, message: String, phone: String?) {
        val target = phone.orEmpty().trim()
        val intent = Intent(Intent.ACTION_SENDTO, "smsto:$target".toUri()).apply {
            putExtra("sms_body", "$title\n$message")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}

class WhatsAppEscalationAdapter : NotificationEscalationProvider {
    override val channel = NotificationChannelType.WHATSAPP
    override fun dispatch(context: Context, title: String, message: String, phone: String?) {
        val digits = phone.orEmpty().filter { it.isDigit() }
        val encoded = Uri.encode("*$title*\n$message")
        val url = if (digits.isNotEmpty()) "https://wa.me/$digits?text=$encoded" else "https://wa.me/?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}

object ReminderScheduler {
    const val CHANNEL_ID = "advocatedesk_hearings"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_ID = "extra_id"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hearing & Diary Reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Alerts for upcoming court hearings and deadline tasks"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun schedule(context: Context, reminder: ReminderEntity) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, reminder.title)
            putExtra(EXTRA_BODY, "Channel: ${reminder.channel} • ${reminder.offsetType}")
            putExtra(EXTRA_ID, reminder.id.hashCode())
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val triggerAt = maxOf(reminder.triggerAtMillis, System.currentTimeMillis() + 5_000L)
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun showLocalNotification(context: Context, title: String, body: String, notificationId: Int) {
        ensureNotificationChannel(context)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notificationId, notification)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Court Hearing Reminder"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Check AdvocateDesk for today's schedule."
        val id = intent.getIntExtra(ReminderScheduler.EXTRA_ID, 1001)
        ReminderScheduler.showLocalNotification(context, title, body, id)
    }
}
