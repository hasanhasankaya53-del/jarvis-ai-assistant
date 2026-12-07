package com.jarvis.assistant.data

import java.net.URI

/** Kullanıcının yazdığı sunucu adresini doğrular ve normalleştirir. */
object ServerUrl {
    sealed class Result {
        data class Ok(val url: String, val isCleartext: Boolean) : Result()
        data class Error(val message: String) : Result()
    }

    /** http yalnızca yerel/özel ağ adreslerinde kabul edilir; token açık metin gitmesin. */
    fun isPrivateHost(host: String): Boolean {
        val h = host.lowercase()
        if (h == "localhost" || h.endsWith(".local") || h == "10.0.2.2") return true
        val m = Regex("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$").matchEntire(h) ?: return false
        val o = m.groupValues.drop(1).map { it.toInt() }
        if (o.any { it > 255 }) return false
        return o[0] == 127 || o[0] == 10 ||
            (o[0] == 192 && o[1] == 168) ||
            (o[0] == 172 && o[1] in 16..31) ||
            (o[0] == 100 && o[1] in 64..127) // Tailscale/CGNAT
    }

    fun validate(input: String): Result {
        val t = input.trim()
        if (t.isEmpty()) return Result.Error("Sunucu adresi boş olamaz.")
        if (!(t.startsWith("http://", true) || t.startsWith("https://", true)))
            return Result.Error("Adres http:// veya https:// ile başlamalı.")
        val uri = try { URI(t) } catch (e: Exception) { return Result.Error("Adres geçerli değil.") }
        if (uri.userInfo != null) return Result.Error("Adreste kullanıcı adı/parola olamaz; token'ı ayrı alana yazın.")
        val host = uri.host ?: return Result.Error("Adreste sunucu adı bulunamadı.")
        val https = uri.scheme.equals("https", true)
        if (!https && !isPrivateHost(host))
            return Result.Error("Açık metin (http) yalnızca yerel ağ adresleri için kullanılabilir. Genel adres için https kullanın.")
        val port = if (uri.port != -1) ":${uri.port}" else ""
        return Result.Ok("${uri.scheme.lowercase()}://$host$port", isCleartext = !https)
    }
}
