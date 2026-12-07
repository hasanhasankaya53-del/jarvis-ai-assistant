package com.jarvis.assistant.core

import java.util.Locale

enum class ActionType { READ_SCREEN, TAP, SWIPE, TYPE_TEXT, BACK, HOME }

/** LOW: görev kapsamı onaylıysa yapılabilir. SENSITIVE: her seferinde ayrı açık onay. BLOCKED: asla. */
enum class Risk { LOW, SENSITIVE, BLOCKED }

data class ActionRequest(
    val type: ActionType,
    val targetText: String = "",
    val appPackage: String = "",
    val isPasswordField: Boolean = false,
)

data class Decision(val risk: Risk, val reason: String)

/** Eylem yürütülmeden ÖNCE çağrılır. Android'e bağlı değildir; birim testlerle doğrulanır. */
object SafetyPolicy {
    private val TR: Locale = Locale.forLanguageTag("tr-TR")

    // Atlatılmaz: CAPTCHA, biyometri, doğrulama kodu
    private val blockedWords = listOf(
        "captcha", "ben robot değilim", "i'm not a robot", "i am not a robot",
        "parmak izi", "yüz tanıma", "face id", "biyometrik", "fingerprint",
        "doğrulama kodu", "tek kullanımlık", "otp", "2fa", "güvenlik kodu",
    )

    // Otomasyon izin ekranlarında / ayarlarda / kurulumda çalışmaz
    private val blockedPackagePrefixes = listOf(
        "com.android.permissioncontroller", "com.google.android.permissioncontroller",
        "com.android.packageinstaller", "com.google.android.packageinstaller",
        "com.android.settings", "com.miui.securitycenter", "com.android.vending",
    )

    private val sensitivePackageHints = listOf("bank", "wallet", "paypal", "finans", "kredi", "pay")

    private val sensitiveWords = listOf(
        "öde", "ödeme", "satın", "sipariş", "gönder", "sil", "kaldır", "yayımla", "yayınla",
        "paylaş", "aktar", "havale", "şifre", "parola", "hesabı", "onayla",
        "buy", "purchase", "checkout", "pay", "send", "delete", "remove", "publish", "post",
        "share", "transfer", "password", "confirm",
    )

    private fun norm(s: String) = s.lowercase(TR).trim()

    fun evaluate(a: ActionRequest): Decision {
        val target = norm(a.targetText)
        val pkg = a.appPackage.lowercase(Locale.ROOT)

        if (a.isPasswordField && a.type == ActionType.TYPE_TEXT)
            return Decision(Risk.BLOCKED, "Şifre alanına yazılmaz.")
        if (blockedPackagePrefixes.any { pkg.startsWith(it) })
            return Decision(Risk.BLOCKED, "Sistem izin/ayar/kurulum ekranlarında otomasyon yapılmaz.")
        blockedWords.firstOrNull { target.contains(it) }?.let {
            return Decision(Risk.BLOCKED, "Güvenlik doğrulaması algılandı ('$it'); kontrol kullanıcıya bırakılır.")
        }
        if (sensitivePackageHints.any { pkg.contains(it) })
            return Decision(Risk.SENSITIVE, "Ödeme/banka uygulaması: her eylem için onay gerekir.")
        sensitiveWords.firstOrNull { target.contains(it) }?.let {
            return Decision(Risk.SENSITIVE, "Hassas eylem ('$it'): onay gerekir.")
        }
        return Decision(Risk.LOW, "Düşük risk.")
    }
}

object ConsentPolicy {
    /**
     * @param scopeApproved kullanıcı görevin kapsamını (uygulama/eylemler/veriler) onayladı mı
     * @param perActionApproved bu TEK eylem için açık onay verildi mi (yeniden kullanılamaz)
     */
    fun mayExecute(d: Decision, scopeApproved: Boolean, perActionApproved: Boolean): Boolean = when (d.risk) {
        Risk.BLOCKED -> false
        Risk.SENSITIVE -> scopeApproved && perActionApproved
        Risk.LOW -> scopeApproved
    }
}
