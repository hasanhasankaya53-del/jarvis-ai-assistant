package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.jarvis.assistant.MainViewModel
import com.jarvis.assistant.data.MemoryItem

@Composable
fun MemoryScreen(vm: MainViewModel) {
    var note by remember { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<MemoryItem?>(null) }

    LaunchedEffect(Unit) { vm.loadMemory() }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Hafıza", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Burada sunucudaki kalıcı notlar listelenir. Bu uygulama not yalnızca siz \"Ekle\" düğmesine bastığınızda ekler " +
                "ve yalnızca onayınızla siler.",
            style = MaterialTheme.typography.bodySmall,
        )

        Row(verticalAlignment = Alignment.Bottom) {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(300) },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Yeni not (en çok 300 karakter)") },
                maxLines = 3,
            )
            Button(
                onClick = { vm.addMemory(note); note = "" },
                enabled = note.isNotBlank(),
                modifier = Modifier.padding(start = 8.dp),
            ) { Text("Ekle") }
        }

        vm.memoryError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { vm.loadMemory() }) { Text("Tekrar dene") }
        }
        if (vm.memoryLoading) Text("Yükleniyor…", style = MaterialTheme.typography.bodySmall)
        if (!vm.memoryLoading && vm.memoryError == null && vm.memory.isEmpty()) Text("Henüz kayıtlı not yok.")

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vm.memory, key = { it.id }) { item ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(item.text, modifier = Modifier.weight(1f))
                    TextButton(onClick = { toDelete = item }) { Text("Sil") }
                }
            }
        }
    }

    toDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Not silinsin mi?") },
            text = { Text(item.text) },
            confirmButton = { TextButton(onClick = { vm.deleteMemory(item.id); toDelete = null }) { Text("Sil") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Vazgeç") } },
        )
    }
}
