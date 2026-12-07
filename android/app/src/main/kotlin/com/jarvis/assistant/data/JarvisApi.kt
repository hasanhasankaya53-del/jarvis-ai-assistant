package com.jarvis.assistant.data

import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Jarvis sunucusu istemcisi. Bloklayıcıdır: arayüz iş parçacığından değil (Dispatchers.IO) çağrılmalıdır.
 * Token yalnızca `x-jarvis-token` başlığında gider; URL'ye yazılmaz, hiçbir yere loglanmaz.
 */
class JarvisApi(
    baseUrl: String,
    private val token: String,
    private val clientId: String,
    private val http: HttpTransport = JvmHttpTransport(),
) {
    private val base: String = when (val v = ServerUrl.validate(baseUrl)) {
        is ServerUrl.Result.Ok -> v.url
        is ServerUrl.Result.Error -> throw ApiException(ErrorKind.NOT_CONFIGURED, v.message)
    }

    private fun headers(json: Boolean): Map<String, String> {
        val h = LinkedHashMap<String, String>()
        h["accept"] = "application/json"
        if (json) h["content-type"] = "application/json; charset=utf-8"
        if (token.isNotBlank()) h["x-jarvis-token"] = token
        return h
    }

    private fun call(method: String, path: String, body: String? = null, timeoutMs: Int = 15_000): HttpResponse {
        val res = try {
            http.request(method, base + path, headers(body != null), body, timeoutMs)
        } catch (e: SocketTimeoutException) {
            throw ApiException(ErrorKind.TIMEOUT, "Sunucu zamanında yanıt vermedi.")
        } catch (e: IOException) {
            throw ApiException(ErrorKind.NETWORK, "Sunucuya ulaşılamıyor. Adresi ve ağ bağlantısını kontrol edin.")
        }
        if (res.code in 200..299) return res
        val serverMsg = try { MiniJson.parse(res.body).asObj()?.str("error") } catch (e: Exception) { null }
        throw when (res.code) {
            401 -> ApiException(ErrorKind.UNAUTHORIZED, "Token reddedildi. Ayarlar'dan token'ı kontrol edin.")
            409 -> ApiException(ErrorKind.BUSY, serverMsg ?: "Jarvis şu an başka bir cevabı hazırlıyor.")
            429 -> ApiException(ErrorKind.RATE_LIMITED, serverMsg ?: "Çok fazla istek. Biraz bekleyin.", res.headers["retry-after"]?.toIntOrNull())
            in 400..499 -> ApiException(ErrorKind.BAD_REQUEST, serverMsg ?: "İstek reddedildi (${res.code}).")
            else -> ApiException(ErrorKind.SERVER, serverMsg ?: "Sunucu hatası (${res.code}).")
        }
    }

    private fun parseObj(res: HttpResponse): Map<*, *> =
        try { MiniJson.parse(res.body).asObj() } catch (e: MiniJson.JsonException) { null }
            ?: throw ApiException(ErrorKind.BAD_RESPONSE, "Sunucudan beklenmeyen yanıt geldi.")

    fun health(): Boolean = try { call("GET", "/healthz").code == 200 } catch (e: ApiException) { false }

    fun state(): ServerState {
        val o = parseObj(call("GET", "/api/state"))
        val msgs = (o["messages"].asList() ?: emptyList<Any?>()).mapNotNull { parseMessage(it) }
        val brain = o["beyin"].asObj()
        return ServerState(
            messages = msgs,
            demoMode = o.bool("mock") ?: false,
            brainName = brain?.str("ad") ?: "",
            model = o.str("model") ?: "",
        )
    }

    private fun parseMessage(any: Any?): ChatMessage? {
        val m = any.asObj() ?: return null
        val role = when (m.str("role")) { "user" -> Role.USER; "assistant" -> Role.ASSISTANT; else -> return null }
        val detail = m["reply"].asObj()?.str("detay") ?: ""
        return ChatMessage(role, m.str("text") ?: "", detail, m.str("at") ?: "")
    }

    /** Mesajı gönderir; sunucu cevabı bitirince geçmişten son Jarvis cevabını döndürür. */
    fun chat(text: String): ChatResult {
        val t = text.trim()
        if (t.isEmpty()) throw ApiException(ErrorKind.BAD_REQUEST, "Mesaj boş olamaz.")
        val body = "{\"text\":${MiniJson.quote(t.take(2000))},\"client\":${MiniJson.quote(clientId)},\"device\":\"telefon\"}"
        val resp = parseObj(call("POST", "/api/chat", body, timeoutMs = 120_000))
        if (resp.bool("toplanti") == true) {
            return ChatResult(
                ChatMessage(Role.ASSISTANT, "Bu bir karar sorusu; Jarvis ve Friday tartışmayı sunucuda yürütüyor. Bu sürüm tartışmayı Android'de göstermiyor."),
                meeting = true,
            )
        }
        val last = state().messages.lastOrNull { it.role == Role.ASSISTANT }
            ?: throw ApiException(ErrorKind.BAD_RESPONSE, "Jarvis cevabı alınamadı.")
        return ChatResult(last)
    }

    private fun memoryList(o: Map<*, *>): List<MemoryItem> =
        (o["memory"].asList() ?: emptyList<Any?>()).mapNotNull {
            val m = it.asObj() ?: return@mapNotNull null
            MemoryItem(m.str("id") ?: return@mapNotNull null, m.str("text") ?: "", m.str("at") ?: "")
        }

    fun profile(): ProfileData {
        val o = parseObj(call("GET", "/api/profile"))
        return ProfileData(o["profile"].asObj()?.str("text") ?: "", memoryList(o))
    }

    /** Yalnızca kullanıcının açık eylemiyle çağrılmalıdır. */
    fun addMemory(text: String): List<MemoryItem> =
        memoryList(parseObj(call("POST", "/api/memory", "{\"text\":${MiniJson.quote(text.trim())}}")))

    fun deleteMemory(id: String): List<MemoryItem> {
        require(Regex("^[A-Za-z0-9-]{1,40}$").matches(id)) { "geçersiz not kimliği" }
        return memoryList(parseObj(call("DELETE", "/api/memory/$id")))
    }
}
