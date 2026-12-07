package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.BuildConfig
import com.jarvis.assistant.MainViewModel
import com.jarvis.assistant.computeruse.ComputerUseController

@Composable
fun SettingsScreen(vm: MainViewModel) {
    var url by remember { mutableStateOf(vm.serverUrl) }
    var token by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saved by remember { mutableStateOf(false) }
    val cu = ComputerUseController.state

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Ayarlar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Section("Sunucu bağlantısı")
        OutlinedTextField(
            value = url, onValueChange = { url = it; saved = false }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Sunucu adresi") }, placeholder = { Text("https://... veya http://192.168.1.20:8787") }, singleLine = true,
        )
        OutlinedTextField(
            value = token, onValueChange = { token = it; saved = false }, modifier = Modifier.fillMaxWidth(),
            label = { Text(if (vm.tokenSet) "Erişim token'ı (kayıtlı; değiştirmek için yazın)" else "Erişim token'ı") },
            visualTransformation = PasswordVisualTransformation(), singleLine = true,
        )
        Button(onClick = {
            error = vm.saveSettings(url, token.takeIf { it.isNotBlank() })
            saved = error == null
            if (saved) token = ""
        }, modifier = Modifier.fillMaxWidth()) { Text("Kaydet ve bağlantıyı dene") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        if (saved) Text("Kaydedildi.", style = MaterialTheme.typography.bodySmall)
        Text("Bağlantı: ${connectionLabel(vm.connection)}")
        if (vm.tokenSet) OutlinedButton(onClick = { vm.clearToken() }) { Text("Kayıtlı token'ı sil") }

        Section("Hafıza")
        Text(
            "Hafıza sekmesi sunucudaki notları gösterir; yalnızca sizin düğmelerinizle ekler/siler. " +
                "Not: Sunucu, siz sohbette istediğinizde Jarvis'in not almasına izin veren bir araca sahiptir; " +
                "bu araç Aşama 3'te açıkça onaya bağlanacaktır.",
            style = MaterialTheme.typography.bodySmall,
        )

        Section("Ekran Yardımcısı")
        Text(
            "Varsayılan: kapalı. Şu an: " + when {
                cu.emergencyStopped -> "acil durduruldu"
                cu.canAct -> "etkin"
                cu.serviceConnected -> "izin verildi, kapalı"
                else -> "erişilebilirlik izni yok"
            } + ". Ayrıntı ve acil durdurma için \"Ekran\" sekmesine bakın.",
            style = MaterialTheme.typography.bodySmall,
        )

        Section("Güvenlik ve izinler")
        Text(
            "• Token cihazda Android Keystore ile şifreli saklanır; APK içinde anahtar yoktur.\n" +
                "• Düz http yalnızca yerel/özel ağ adreslerine izinlidir; genel adres için https gerekir.\n" +
                "• İstenen izinler: İnternet. Erişilebilirlik izni isteğe bağlıdır ve Ayarlar'dan elle verilir.",
            style = MaterialTheme.typography.bodySmall,
        )

        Section("Uygulama bilgileri")
        Text("Jarvis Android ${BuildConfig.VERSION_NAME} (Aşama 2)", style = MaterialTheme.typography.bodySmall)

        Section("Hata ayıklama")
        Text(
            "İstemci kimliği: ${vm.clientId}\nSunucu: ${vm.serverUrl.ifBlank { "(yok)" }}\n" +
                "Durum: ${connectionLabel(vm.connection)}\nBeyin: ${vm.brainName.ifBlank { "-" }}${if (vm.demoMode) " (demo)" else ""}",
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedButton(onClick = { vm.refresh() }) { Text("Bağlantıyı yeniden dene") }
    }
}

@Composable
private fun Section(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
}
