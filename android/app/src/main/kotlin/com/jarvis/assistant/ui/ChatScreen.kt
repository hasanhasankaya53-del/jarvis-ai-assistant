package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.jarvis.assistant.Connection
import com.jarvis.assistant.MainViewModel
import com.jarvis.assistant.UiMessage
import com.jarvis.assistant.data.Role

@Composable
fun ChatScreen(vm: MainViewModel, onOpenSettings: () -> Unit) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    LaunchedEffect(vm.messages.size, vm.sending) {
        if (vm.messages.isNotEmpty()) listState.animateScrollToItem(vm.messages.lastIndex)
    }

    Column(Modifier.fillMaxSize()) {
        Header(vm)

        vm.banner?.let { msg ->
            Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(msg, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    if (vm.connection == Connection.NOT_CONFIGURED || vm.connection == Connection.UNAUTHORIZED) {
                        TextButton(onClick = onOpenSettings) { Text("Ayarlar") }
                    } else if (vm.canRetry) {
                        TextButton(onClick = { vm.retry() }) { Text("Tekrar dene") }
                    }
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (vm.messages.isEmpty() && !vm.sending) {
                Text(
                    "Merhaba, ben Jarvis. Bir şey yazın; Türkçe konuşabiliriz.",
                    modifier = Modifier.align(Alignment.Center).padding(32.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(vm.messages, key = { it.id }) { MessageBubble(it) }
                if (vm.sending) {
                    item(key = "typing") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text("  Jarvis yazıyor…", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it.take(2000) },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Mesaj yazın") },
                maxLines = 4,
                enabled = !vm.sending,
            )
            Button(
                onClick = { vm.send(input); input = "" },
                enabled = input.isNotBlank() && !vm.sending,
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Gönder") }
        }
    }
}

@Composable
private fun Header(vm: MainViewModel) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp)) {
            Box(contentAlignment = Alignment.Center) { Text("J", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold) }
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text("Jarvis", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                connectionLabel(vm.connection) + if (vm.connection == Connection.ONLINE && vm.demoMode) " · demo mod (yapay zekâ anahtarı yok)" else "",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

fun connectionLabel(c: Connection) = when (c) {
    Connection.ONLINE -> "Bağlı"
    Connection.CHECKING -> "Bağlanıyor…"
    Connection.OFFLINE -> "Sunucuya ulaşılamıyor"
    Connection.UNAUTHORIZED -> "Token reddedildi"
    Connection.NOT_CONFIGURED -> "Sunucu ayarlanmadı"
    Connection.UNKNOWN -> "Durum bilinmiyor"
}

@Composable
private fun MessageBubble(m: UiMessage) {
    val user = m.role == Role.USER
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (user) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth(0.88f),
        ) {
            Column(Modifier.padding(12.dp)) {
                SelectionContainer { Text(m.text, style = MaterialTheme.typography.bodyMedium) }
                if (m.detail.isNotBlank()) {
                    var open by remember { mutableStateOf(false) }
                    TextButton(onClick = { open = !open }) { Text(if (open) "Ayrıntıyı gizle" else "Ayrıntı") }
                    if (open) SelectionContainer { Text(m.detail, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}
