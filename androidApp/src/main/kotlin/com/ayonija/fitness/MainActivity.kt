package com.ayonija.fitness

import android.Manifest
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.ayonija.fitness.core.database.initAndroidDatabase
import com.ayonija.fitness.feature.reminders.initAndroidReminders

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        initAndroidDatabase(applicationContext)
        val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
        initAndroidReminders(applicationContext) { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
