package com.jarvis.assistant.computeruse

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

/**
 * Aşama 1 iskeleti: ekranı OKUMAZ, hiçbir eylem YAPMAZ.
 * Yalnızca kullanıcı Ayarlar > Erişilebilirlik'ten elle açarsa bağlanır.
 */
class JarvisAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        ComputerUseController.onServiceConnected()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Aşama 1: bilerek boş.
    }

    override fun onInterrupt() {
        ComputerUseController.onInterrupted()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        ComputerUseController.onServiceDisconnected()
        return super.onUnbind(intent)
    }

    companion object {
        @Volatile var instance: JarvisAccessibilityService? = null
    }
}
