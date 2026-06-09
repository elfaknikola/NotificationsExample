package com.example.notificationexample

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.notificationexample.screens.NotificationExampleScreen

const val ACTION_TASK_DONE = "com.example.notificationexample.ACTION_TASK_DONE"
const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

private const val TASK_CHANNEL_ID = "task_reminders"
private const val TASK_NOTIFICATION_ID = 1001

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        createTaskNotificationChannel()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotificationExampleScreen(
                        hasNotificationPermission = hasNotificationPermission(),
                        onCreateReminderClick = { taskText ->
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    this,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                Toast.makeText(
                                    this,
                                    "Notification permission is not granted.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                            else
                                showTaskNotification(taskText)
                        }
                    )
                }
            }
        }
    }

    fun hasNotificationPermission(): Boolean {
        val hasRuntimePermission =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

        val notificationsEnabled =
            NotificationManagerCompat.from(this).areNotificationsEnabled()

        return hasRuntimePermission && notificationsEnabled
    }

    private fun createTaskNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                TASK_CHANNEL_ID,
                "Task reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications that remind the user about unfinished tasks"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    private fun showTaskNotification(taskText: String) {
        createTaskNotificationChannel()

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val openAppPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val taskDoneIntent = Intent(this, NotificationActionReceiver::class.java).apply {
            action = ACTION_TASK_DONE
            putExtra(EXTRA_NOTIFICATION_ID, TASK_NOTIFICATION_ID)
        }

        val taskDonePendingIntent = PendingIntent.getBroadcast(
            this,
            1,
            taskDoneIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, TASK_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_task_done_notification)
            .setContentTitle("Task reminder")
            .setContentText(taskText)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Don't forget to finish:\n\n$taskText")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openAppPendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(
                R.drawable.ic_task_done_notification,
                "Done",
                taskDonePendingIntent
            )
            .build()

        NotificationManagerCompat.from(this)
            .notify(TASK_NOTIFICATION_ID, notification)

        Toast.makeText(
            this,
            "Reminder created.",
            Toast.LENGTH_SHORT
        ).show()
    }
}