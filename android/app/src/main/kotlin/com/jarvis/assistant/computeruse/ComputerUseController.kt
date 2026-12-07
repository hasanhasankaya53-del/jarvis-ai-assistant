package com.jarvis.assistant.computeruse

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jarvis.assistant.core.AutomationGate
import com.jarvis.assistant.core.GateSnapshot

/** Uygulama genelinde tek kapı. Arayüz `state`'i izler; servis ve düğmeler buraya yazar. */
object ComputerUseController {
    private val gate = AutomationGate()

    var state: GateSnapshot by mutableStateOf(gate.snapshot())
        private set

    private fun refresh() { state = gate.snapshot() }

    fun enable() { gate.enable(); refresh() }
    fun disable() { gate.disable(); refresh() }

    /** Acil durdurma: otomasyonu keser ve erişilebilirlik servisini kapatır. */
    fun emergencyStop() {
        gate.emergencyStop()
        JarvisAccessibilityService.instance?.disableSelf()
        refresh()
    }

    fun onServiceConnected() { gate.onServiceConnected(); refresh() }
    fun onServiceDisconnected() { gate.onServiceDisconnected(); refresh() }
    /** Sistem servisi kesintiye uğrlattığında güvenli tarafta kal. */
    fun onInterrupted() { gate.emergencyStop(); refresh() }
}
