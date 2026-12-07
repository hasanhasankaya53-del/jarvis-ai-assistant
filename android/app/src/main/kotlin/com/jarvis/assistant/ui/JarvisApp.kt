package com.jarvis.assistant.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jarvis.assistant.MainViewModel

enum class Screen(val label: String, val icon: String) {
    CHAT("Sohbet", "💬"),
    MEMORY("Hafıza", "🧠"),
    ASSISTANT("Ekran", "📱"),
    SETTINGS("Ayarlar", "⚙️"),
}

@Composable
fun JarvisApp(vm: MainViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(Screen.CHAT) }

    // Geri tuşu: önce ana ekrana (Sohbet) döner, sonra uygulamadan çıkar.
    BackHandler(enabled = screen != Screen.CHAT) { screen = Screen.CHAT }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.values().forEach { s ->
                    NavigationBarItem(
                        selected = screen == s,
                        onClick = { screen = s },
                        icon = { Text(s.icon) },
                        label = { Text(s.label) },
                    )
                }
            }
        },
    ) { inner ->
        Box(Modifier.padding(inner)) {
            when (screen) {
                Screen.CHAT -> ChatScreen(vm, onOpenSettings = { screen = Screen.SETTINGS })
                Screen.MEMORY -> MemoryScreen(vm)
                Screen.ASSISTANT -> ComputerUseScreen()
                Screen.SETTINGS -> SettingsScreen(vm)
            }
        }
    }
}
