package com.industry.assistant

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.industry.assistant.data.database.ChatDatabase
import com.industry.assistant.data.preferences.SettingsRepository
import com.industry.assistant.service.VoiceService
import com.industry.assistant.ui.chat.ChatScreen
import com.industry.assistant.ui.chat.ChatViewModel
import com.industry.assistant.ui.settings.SettingsScreen
import com.industry.assistant.ui.settings.SettingsViewModel
import com.industry.assistant.ui.theme.IndustryServiceAssistantTheme

class MainActivity : ComponentActivity() {
    
    private lateinit var database: ChatDatabase
    private lateinit var settingsRepository: SettingsRepository
    private lateinit var voiceService: VoiceService

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            Toast.makeText(this, "需要录音权限才能使用语音功能", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = Room.databaseBuilder(
            applicationContext,
            ChatDatabase::class.java,
            "chat_database"
        ).build()

        settingsRepository = SettingsRepository(applicationContext)
        voiceService = VoiceService(applicationContext)

        checkAudioPermission()

        setContent {
            val navController = rememberNavController()
            val themeMode by settingsRepository.themeMode.collectAsState(initial = "light")
            val darkTheme = themeMode == "dark"

            IndustryServiceAssistantTheme(darkTheme = darkTheme) {
                NavHost(
                    navController = navController,
                    startDestination = "chat"
                ) {
                    composable("chat") {
                        val chatViewModel: ChatViewModel by viewModels {
                            ChatViewModelFactory(database, settingsRepository, voiceService)
                        }
                        ChatScreen(
                            viewModel = chatViewModel,
                            onNavigateToSettings = {
                                navController.navigate("settings")
                            }
                        )
                    }

                    composable("settings") {
                        val settingsViewModel: SettingsViewModel by viewModels {
                            SettingsViewModelFactory(database, settingsRepository)
                        }
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }

    private fun checkAudioPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
}

class ChatViewModelFactory(
    private val database: ChatDatabase,
    private val settingsRepository: SettingsRepository,
    private val voiceService: VoiceService
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(com.industry.assistant.ui.chat.ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return com.industry.assistant.ui.chat.ChatViewModel(database, settingsRepository, voiceService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class SettingsViewModelFactory(
    private val database: ChatDatabase,
    private val settingsRepository: SettingsRepository
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(com.industry.assistant.ui.settings.SettingsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return com.industry.assistant.ui.settings.SettingsViewModel(settingsRepository, database) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
