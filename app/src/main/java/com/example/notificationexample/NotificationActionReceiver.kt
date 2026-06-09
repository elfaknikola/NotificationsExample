package com.example.notificationexample

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat



class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_TASK_DONE) {
            val notificationId = intent.getIntExtra(
                EXTRA_NOTIFICATION_ID,
                1001
            )

            NotificationManagerCompat.from(context).cancel(notificationId)

            Toast.makeText(
                context,
                "Task marked as done.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}