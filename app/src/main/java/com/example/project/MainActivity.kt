package com.example.project

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.example.project.ui.theme.ProjectTheme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        createNotificationChannel(this)
        
        setContent {
            val dataStore = remember { DataStoreManager(applicationContext) }
            val isDarkMode by dataStore.darkModeFlow.collectAsState(initial = true)

            ProjectTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var currentStep by remember { mutableStateOf("splash") }

                    when (currentStep) {
                        "splash" -> {
                            SplashScreen {
                                currentStep = "login"
                            }
                        }
                        "login" -> {
                            LoginScreen {
                                currentStep = "home"
                            }
                        }
                        "home" -> {
                            HomeScreen()
                        }
                    }
                }
            }
        }
    }
}

fun createNotificationChannel(context: android.content.Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            "pill_channel",
            "Pill Reminder",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }
}
