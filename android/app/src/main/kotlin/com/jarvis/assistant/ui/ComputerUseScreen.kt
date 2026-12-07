package com.jarvis.assistant.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.computeruse.ComputerUseController

@Composable
fun ComputerUseScreen() {
    val context = LocalContext.current
    val state = ComputerUseController.state
    var showConsent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Jarvis · Ekran Yardımcısı", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

        Text(
            "Bu özellik isteğe bağlıdır ve varsayılan olarak KAPALIDIR. Açıldığında Jarvis, yalnızca sizin verdiğiniz " +
                "görev kapsamında ekrandaki öğelere dokunabilir, kaydırabilir ve metin yazabilir. " +
                "Şifre, ödeme, mesaj gönderme, silme ve yayımlama gibi işlemlerden önce her seferinde sizden onay ister. " +
                "CAPTCHA, biyometrik doğrulama ve güvenlik uyarılarını atlatmaz.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "Not: Bu sürüm (Aşama 1) yalnızca iskelettir; ekranı okumaz ve hiçbir eylem yapmaz.",
            style = MaterialTheme.typography.bodySmall,
        )

        Text(
            when {
                state.emergencyStopped -> "Durum: ACİL DURDURULDU"
                state.canAct -> "Durum: Etkin"
                state.serviceConnected -> "Durum: İzin verildi, özellik kapalı"
                else -> "Durum: Erişilebilirlik izni verilmedi"
            },
            style = MaterialTheme.typography.titleMedium,
        )

        if (!state.serviceConnected) {
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Erişilebilirlik ayarlarını aç") }
            Text(
                "Ayarlar'da Jarvis'i bulup açın. Android 13+ ve MIUI'de APK'yı kendiniz kurduysanız, önce " +
                    "Uygulama bilgisi > ⋮ > \"Kısıtlı ayara izin ver\" gerekebilir.",
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Ekran yardımcısını etkinleştir")
            Switch(
                checked = state.userEnabled,
                enabled = state.serviceConnected,
                onCheckedChange = { on -> if (on) showConsent = true else ComputerUseController.disable() },
            )
        }

        Button(
            onClick = { ComputerUseController.emergencyStop() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB00020)),
        ) { Text("ACİL DURDUR", fontWeight = FontWeight.Bold) }
    }

    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            title = { Text("Ekran yardımcısı etkinleştirilsin mi?") },
            text = {
                Text(
                    "Jarvis, görev verdiğinizde ekrandaki erişilebilir öğeleri görebilecek ve sınırlı eylemler " +
                        "yapabilecek. Hassas işlemlerde her seferinde sorar. İstediğiniz an ACİL DURDUR ile keser, " +
                        "Ayarlar'dan izni kaldırabilirsiniz.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showConsent = false; ComputerUseController.enable() }) { Text("Kabul ediyorum") }
            },
            dismissButton = { TextButton(onClick = { showConsent = false }) { Text("Vazgeç") } },
        )
    }
}
