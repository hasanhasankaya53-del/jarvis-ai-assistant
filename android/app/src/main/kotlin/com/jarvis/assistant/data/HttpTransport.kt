package com.jarvis.assistant.data

import java.net.HttpURLConnection
import java.net.URL

data class HttpResponse(val code: Int, val body: String, val headers: Map<String, String> = emptyMap())

interface HttpTransport {
    /** Ağ hatasında java.io.IOException (zaman aşımı: SocketTimeoutException) fırlatır. */
    fun request(method: String, url: String, headers: Map<String, String>, body: String?, timeoutMs: Int): HttpResponse
}

class JvmHttpTransport : HttpTransport {
    override fun request(method: String, url: String, headers: Map<String, String>, body: String?, timeoutMs: Int): HttpResponse {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.requestMethod = method
            conn.connectTimeout = minOf(timeoutMs, 10_000)
            conn.readTimeout = timeoutMs
            conn.instanceFollowRedirects = false // token başka adrese yönlenmesin
            headers.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            if (body != null) {
                conn.doOutput = true
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code >= 400) conn.errorStream else conn.inputStream
            val text = stream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
            val hs = HashMap<String, String>()
            conn.headerFields.forEach { (k, v) -> if (k != null && v.isNotEmpty()) hs[k.lowercase()] = v.first() }
            return HttpResponse(code, text, hs)
        } finally {
            conn.disconnect()
        }
    }
}
