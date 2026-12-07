package com.jarvis.assistant.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafetyPolicyTest {
    private fun risk(t: ActionType, text: String = "", pkg: String = "", pw: Boolean = false) =
        SafetyPolicy.evaluate(ActionRequest(t, text, pkg, pw)).risk

    @Test fun passwordFieldIsBlocked() = assertEquals(Risk.BLOCKED, risk(ActionType.TYPE_TEXT, "Şifre", pw = true))
    @Test fun captchaIsBlocked() = assertEquals(Risk.BLOCKED, risk(ActionType.TAP, "Ben robot değilim"))
    @Test fun biometricIsBlocked() = assertEquals(Risk.BLOCKED, risk(ActionType.TAP, "Parmak izi ile doğrula"))
    @Test fun otpIsBlocked() = assertEquals(Risk.BLOCKED, risk(ActionType.TYPE_TEXT, "Doğrulama kodu"))
    @Test fun settingsPackageIsBlocked() = assertEquals(Risk.BLOCKED, risk(ActionType.TAP, "Aç", "com.android.settings"))
    @Test fun permissionDialogIsBlocked() = assertEquals(Risk.BLOCKED, risk(ActionType.TAP, "İzin ver", "com.google.android.permissioncontroller"))
    @Test fun sendIsSensitive() = assertEquals(Risk.SENSITIVE, risk(ActionType.TAP, "Gönder"))
    @Test fun payIsSensitive() = assertEquals(Risk.SENSITIVE, risk(ActionType.TAP, "ÖDEME YAP"))
    @Test fun turkishUppercaseIIsHandled() = assertEquals(Risk.SENSITIVE, risk(ActionType.TAP, "SİL"))
    @Test fun deleteEnglishIsSensitive() = assertEquals(Risk.SENSITIVE, risk(ActionType.TAP, "Delete account"))
    @Test fun bankPackageIsSensitive() = assertEquals(Risk.SENSITIVE, risk(ActionType.READ_SCREEN, "", "com.example.mybank"))
    @Test fun plainTapIsLow() = assertEquals(Risk.LOW, risk(ActionType.TAP, "Ara"))
    @Test fun scrollIsLow() = assertEquals(Risk.LOW, risk(ActionType.SWIPE, "", "com.example.news"))

    @Test fun consentRules() {
        val low = Decision(Risk.LOW, "")
        val sens = Decision(Risk.SENSITIVE, "")
        val blocked = Decision(Risk.BLOCKED, "")
        assertTrue(ConsentPolicy.mayExecute(low, scopeApproved = true, perActionApproved = false))
        assertFalse(ConsentPolicy.mayExecute(low, scopeApproved = false, perActionApproved = false))
        assertFalse(ConsentPolicy.mayExecute(sens, scopeApproved = true, perActionApproved = false))
        assertTrue(ConsentPolicy.mayExecute(sens, scopeApproved = true, perActionApproved = true))
        assertFalse(ConsentPolicy.mayExecute(sens, scopeApproved = false, perActionApproved = true))
        assertFalse(ConsentPolicy.mayExecute(blocked, scopeApproved = true, perActionApproved = true))
    }
}
