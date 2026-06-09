package com.example.notificationexample.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun NotificationExampleScreen(
    hasNotificationPermission: Boolean,
    onCreateReminderClick: (String) -> Unit
) {
    var taskText by remember {
        mutableStateOf("")
    }

    var permissionGranted by remember {
        mutableStateOf(hasNotificationPermission)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
    }

    LaunchedEffect(hasNotificationPermission) {
        permissionGranted = hasNotificationPermission
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Notification Example",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter a task and create a notification reminder.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Notification status",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (permissionGranted) {
                        "Notifications are enabled."
                    } else {
                        "Notifications are disabled."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Button(
                onClick = {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Allow notifications")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = taskText,
            onValueChange = { taskText = it },
            label = {
                Text("Task")
            },
            placeholder = {
                Text("For example: Finish homework")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            minLines = 2,
            enabled = permissionGranted
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (taskText.isNotBlank()) {
                    onCreateReminderClick(taskText)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = taskText.isNotBlank() && permissionGranted
        ) {
            Text("Create reminder")
        }
    }
}