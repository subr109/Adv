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
        val text = if (title.isNotBlank()) "*$title*\n$message" else message
        WhatsAppHearingReminderHelper.openWhatsApp(context, phone.orEmpty(), text)
    }
}

object ReminderScheduler {
    const val CHANNEL_ID = "advocatedesk_hearings"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_ID = "extra_id"
    const val EXTRA_WA_PHONE = "extra_wa_phone"
    const val EXTRA_WA_MESSAGE = "extra_wa_message"
    const val EXTRA_WA_APP_PREF = "extra_wa_app_pref"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hearing & Diary Reminders",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Alerts for upcoming court hearings and 2-day WhatsApp client notices"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun schedule(
        context: Context,
        reminder: ReminderEntity,
        whatsappPhone: String = "",
        whatsappMessage: String = "",
        appPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    ) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, reminder.title)
            putExtra(
                EXTRA_BODY,
                if (whatsappMessage.isNotBlank()) {
                    "Tap to send pre-filled WhatsApp hearing notice to client."
                } else {
                    "Channel: ${reminder.channel} • ${reminder.offsetType}"
                },
            )
            putExtra(EXTRA_ID, reminder.id.hashCode())
            if (whatsappMessage.isNotBlank()) {
                putExtra(EXTRA_WA_PHONE, whatsappPhone)
                putExtra(EXTRA_WA_MESSAGE, whatsappMessage)
                putExtra(EXTRA_WA_APP_PREF, appPreference.name)
            }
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

    fun cancel(context: Context, reminderId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching { alarmManager.cancel(pi) }
    }

    fun showLocalNotification(
        context: Context,
        title: String,
        body: String,
        notificationId: Int,
        whatsappPhone: String = "",
        whatsappMessage: String = "",
        appPreference: WhatsAppAppPreference = WhatsAppAppPreference.AUTO,
    ) {
        ensureNotificationChannel(context)
        val defaultContentIntent = if (whatsappMessage.isNotBlank()) {
            WhatsAppHearingReminderHelper.buildWhatsAppIntent(context, whatsappPhone, whatsappMessage, appPreference)
        } else {
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notificationId,
            defaultContentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)

        if (whatsappMessage.isNotBlank()) {
            val waIntent = WhatsAppHearingReminderHelper.buildWhatsAppIntent(
                context = context,
                phone = whatsappPhone,
                message = whatsappMessage,
                appPreference = appPreference,
            )
            val waPi = PendingIntent.getActivity(
                context,
                notificationId + 1,
                waIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(
                R.mipmap.ic_launcher,
                "Send on WhatsApp",
                waPi,
            )
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notificationId, builder.build())
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Court Hearing Reminder"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: "Check AdvocateDesk for today's schedule."
        val id = intent.getIntExtra(ReminderScheduler.EXTRA_ID, 1001)
        val waPhone = intent.getStringExtra(ReminderScheduler.EXTRA_WA_PHONE).orEmpty()
        val waMessage = intent.getStringExtra(ReminderScheduler.EXTRA_WA_MESSAGE).orEmpty()
        val waPref = intent.getStringExtra(ReminderScheduler.EXTRA_WA_APP_PREF)?.let {
            runCatching { WhatsAppAppPreference.valueOf(it) }.getOrNull()
        } ?: WhatsAppAppPreference.AUTO
        ReminderScheduler.showLocalNotification(
            context = context,
            title = title,
            body = body,
            notificationId = id,
            whatsappPhone = waPhone,
            whatsappMessage = waMessage,
            appPreference = waPref,
        )
    }
}
