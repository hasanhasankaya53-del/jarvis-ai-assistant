package com.jarvis.assistant.data

import java.io.IOException
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class Fake(val handler: (String, String, Map<String, String>, String?) -> HttpResponse) : HttpTransport {
    val calls = ArrayList<List<Any?>>()
    override fun request(method: String, url: String, headers: Map<String, String>, body: String?, timeoutMs: Int): HttpResponse {
        calls.add(listOf(method, url, headers, body))
        return handler(method, url, headers, body)
    }
}

class JarvisApiTest {
    private val stateJson = """{"messages":[{"role":"user","text":"Merhaba","device":"telefon","at":"t1"},
      {"role":"assistant","text":"Selam!","at":"t2","reply":{"detay":"Ayrıntı"}}],"mock":true,"beyin":{"ad":"Demo"},"model":"m1"}"""

    private fun api(f: Fake, token: String = "tok") = JarvisApi("http://192.168.1.2:8787", token, "android-1", f)
    private fun err(block: () -> Unit): ApiException = try { block(); throw AssertionError("ApiException bekleniyordu") } catch (e: ApiException) { e }

    @Test fun stateParsesMessagesAndFlags() {
        val s = api(Fake { _, _, _, _ -> HttpResponse(200, stateJson) }).state()
        assertEquals(2, s.messages.size)
        assertEquals(Role.ASSISTANT, s.messages[1].role)
        assertEquals("Ayrıntı", s.messages[1].detail)
        assertTrue(s.demoMode); assertEquals("Demo", s.brainName); assertEquals("m1", s.model)
    }
    @Test fun tokenGoesInHeaderOnlyNeverInUrl() {
        val f = Fake { _, _, _, _ -> HttpResponse(200, stateJson) }
        api(f, "gizli-token").state()
        val url = f.calls[0][1] as String
        @Suppress("UNCHECKED_CAST") val h = f.calls[0][2] as Map<String, String>
        assertEquals("gizli-token", h["x-jarvis-token"]); assertFalse(url.contains("gizli-token"))
    }
    @Test fun blankTokenSendsNoHeader() {
        val f = Fake { _, _, _, _ -> HttpResponse(200, stateJson) }
        api(f, "").state()
        @Suppress("UNCHECKED_CAST") assertNull((f.calls[0][2] as Map<String, String>)["x-jarvis-token"])
    }
    @Test fun chatPostsThenReadsLastAssistantReply() {
        val f = Fake { m, u, _, _ -> if (m == "POST" && u.endsWith("/api/chat")) HttpResponse(200, """{"ok":true,"scenes":1}""") else HttpResponse(200, stateJson) }
        val r = api(f).chat("Merhaba \"Jarvis\"")
        assertEquals("Selam!", r.reply.text)
        val body = f.calls[0][3] as String
        assertTrue(body.contains("\"device\":\"telefon\"")); assertTrue(body.contains("\\\"Jarvis\\\""))
    }
    @Test fun chatEmptyIsRejectedWithoutNetwork() {
        val f = Fake { _, _, _, _ -> HttpResponse(200, "{}") }
        assertEquals(ErrorKind.BAD_REQUEST, err { api(f).chat("   ") }.kind); assertEquals(0, f.calls.size)
    }
    @Test fun meetingFlagIsHandled() {
        val r = api(Fake { _, _, _, _ -> HttpResponse(200, """{"ok":true,"toplanti":true}""") }).chat("Kabul edeyim mi?")
        assertTrue(r.meeting)
    }
    @Test fun statusCodesMapToKinds() {
        fun kind(code: Int, body: String = "{}", h: Map<String, String> = emptyMap()) =
            err { api(Fake { _, _, _, _ -> HttpResponse(code, body, h) }).state() }
        assertEquals(ErrorKind.UNAUTHORIZED, kind(401).kind)
        assertEquals(ErrorKind.BUSY, kind(409).kind)
        assertEquals(ErrorKind.SERVER, kind(500).kind)
        assertEquals(ErrorKind.BAD_REQUEST, kind(400, """{"error":"boş mesaj"}""").kind)
        val rl = kind(429, "{}", mapOf("retry-after" to "7")); assertEquals(ErrorKind.RATE_LIMITED, rl.kind); assertEquals(7, rl.retryAfterSec)
        assertTrue(rl.retryable); assertFalse(kind(401).retryable)
    }
    @Test fun networkAndTimeoutErrorsAreMapped() {
        assertEquals(ErrorKind.NETWORK, err { api(Fake { _, _, _, _ -> throw IOException("x") }).state() }.kind)
        assertEquals(ErrorKind.TIMEOUT, err { api(Fake { _, _, _, _ -> throw SocketTimeoutException() }).state() }.kind)
    }
    @Test fun garbageResponseIsBadResponseNotCrash() {
        assertEquals(ErrorKind.BAD_RESPONSE, err { api(Fake { _, _, _, _ -> HttpResponse(200, "<html>") }).state() }.kind)
    }
    @Test fun invalidBaseUrlFailsEarly() {
        assertEquals(ErrorKind.NOT_CONFIGURED, err { JarvisApi("http://evil.com", "t", "c", Fake { _, _, _, _ -> HttpResponse(200, "{}") }) }.kind)
    }
    @Test fun memoryListAddDelete() {
        val mem = """{"profile":{"text":"P"},"memory":[{"id":"ab12","text":"Çay sever","at":"t"}],"item":{}}"""
        val f = Fake { _, _, _, _ -> HttpResponse(200, mem) }
        val a = api(f)
        assertEquals("Çay sever", a.profile().memory[0].text)
        assertEquals(1, a.addMemory("Çay sever").size)
        assertEquals(1, a.deleteMemory("ab12").size)
        assertEquals("DELETE", f.calls[2][0]); assertTrue((f.calls[2][1] as String).endsWith("/api/memory/ab12"))
    }
    @Test fun deleteRejectsPathTricks() {
        val f = Fake { _, _, _, _ -> HttpResponse(200, "{}") }
        try { api(f).deleteMemory("../x"); throw AssertionError("istisna bekleniyordu") } catch (e: IllegalArgumentException) { }
        assertEquals(0, f.calls.size)
    }
}
