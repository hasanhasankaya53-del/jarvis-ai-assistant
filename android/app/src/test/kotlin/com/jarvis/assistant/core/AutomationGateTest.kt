package com.jarvis.assistant.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomationGateTest {
    @Test fun defaultsToOff() = assertFalse(AutomationGate().snapshot().canAct)

    @Test fun cannotEnableWithoutService() {
        val g = AutomationGate(); g.enable()
        assertFalse(g.snapshot().userEnabled)
    }

    @Test fun enableWithServiceAllowsActing() {
        val g = AutomationGate(); g.onServiceConnected(); g.enable()
        assertTrue(g.snapshot().canAct)
    }

    @Test fun emergencyStopDisablesAndBlocks() {
        val g = AutomationGate(); g.onServiceConnected(); g.enable(); g.emergencyStop()
        val s = g.snapshot()
        assertFalse(s.canAct); assertFalse(s.userEnabled); assertTrue(s.emergencyStopped)
    }

    @Test fun permissionRevokedEndsAutomation() {
        val g = AutomationGate(); g.onServiceConnected(); g.enable(); g.onServiceDisconnected()
        assertFalse(g.snapshot().canAct); assertFalse(g.snapshot().userEnabled)
    }

    @Test fun reEnableAfterStopRequiresExplicitEnable() {
        val g = AutomationGate(); g.onServiceConnected(); g.enable(); g.emergencyStop()
        assertFalse(g.snapshot().canAct)
        g.enable()
        assertTrue(g.snapshot().canAct)
    }
}
