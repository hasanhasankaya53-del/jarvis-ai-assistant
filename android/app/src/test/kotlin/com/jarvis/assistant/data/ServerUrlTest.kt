package com.jarvis.assistant.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerUrlTest {
    private fun ok(s: String) = ServerUrl.validate(s) as ServerUrl.Result.Ok
    private fun bad(s: String) = ServerUrl.validate(s) is ServerUrl.Result.Error

    @Test fun httpsPublicIsOk() = assertEquals("https://jarvis.example.com", ok("https://jarvis.example.com/").url)
    @Test fun httpLanIsOkAndMarkedCleartext() { val r = ok("http://192.168.1.20:8787"); assertEquals("http://192.168.1.20:8787", r.url); assertTrue(r.isCleartext) }
    @Test fun localhostAndEmulatorAreOk() { ok("http://localhost:8787"); ok("http://10.0.2.2:8787"); ok("http://127.0.0.1:8787") }
    @Test fun tailscaleRangeIsOk() { ok("http://100.101.5.5:8787") }
    @Test fun httpPublicIsRejected() { assertTrue(bad("http://example.com")); assertTrue(bad("http://8.8.8.8:80")); assertTrue(bad("http://172.32.0.1")) }
    @Test fun invalidInputsAreRejected() {
        assertTrue(bad("")); assertTrue(bad("jarvis.local")); assertTrue(bad("ftp://x.com")); assertTrue(bad("https://user:pw@x.com")); assertTrue(bad("https://"))
    }
}
