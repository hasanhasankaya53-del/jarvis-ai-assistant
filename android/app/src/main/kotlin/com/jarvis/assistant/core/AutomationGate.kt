package com.jarvis.assistant.core

data class GateSnapshot(
    val userEnabled: Boolean,
    val serviceConnected: Boolean,
    val emergencyStopped: Boolean,
) {
    /** Otomasyon yalnızca üç koşul birlikte sağlanırsa çalışabilir. */
    val canAct: Boolean get() = userEnabled && serviceConnected && !emergencyStopped
}

/** Varsayılan KAPALI. Uygulama yeniden başlarsa tekrar kapalıdır (kalıcı saklanmaz). */
class AutomationGate {
    @Volatile private var userEnabled = false
    @Volatile private var serviceConnected = false
    @Volatile private var emergencyStopped = false

    fun snapshot() = GateSnapshot(userEnabled, serviceConnected, emergencyStopped)

    fun enable() { if (serviceConnected) { userEnabled = true; emergencyStopped = false } }
    fun disable() { userEnabled = false }
    fun emergencyStop() { emergencyStopped = true; userEnabled = false }

    fun onServiceConnected() { serviceConnected = true }
    /** Erişilebilirlik izni kalkarsa otomasyon güvenle sonlanır. */
    fun onServiceDisconnected() { serviceConnected = false; userEnabled = false }
}
