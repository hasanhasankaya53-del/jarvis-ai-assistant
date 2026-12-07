package com.jarvis.assistant.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MiniJsonTest {
    private fun fails(s: String): Boolean = try { MiniJson.parse(s); false } catch (e: MiniJson.JsonException) { true }

    @Test fun parsesObjectAndArray() {
        val v = MiniJson.parse("""{"a":1,"b":[true,false,null,"x"],"c":{"d":"e"}}""").asObj()!!
        assertEquals(1.0, v["a"])
        assertEquals(listOf(true, false, null, "x"), v["b"].asList())
        assertEquals("e", v["c"].asObj()!!.str("d"))
    }
    @Test fun parsesEscapesAndUnicode() {
        assertEquals("a\"b\\c\nd\u00e7", MiniJson.parse("\"a\\\"b\\\\c\\nd\\u00e7\""))
        assertEquals("Şİğ", MiniJson.parse("\"Şİğ\""))
    }
    @Test fun parsesNumbers() {
        assertEquals(-12.5, MiniJson.parse("-12.5"))
        assertEquals(1000.0, MiniJson.parse("1e3"))
    }
    @Test fun rejectsBrokenInput() {
        assertTrue(fails("{"))
        assertTrue(fails("""{"a":}"""))
        assertTrue(fails("[1,]"))
        assertTrue(fails("\"açık"))
        assertTrue(fails("{} x"))
        assertTrue(fails(""))
    }
    @Test fun rejectsTooDeepNesting() = assertTrue(fails("[".repeat(200) + "]".repeat(200)))
    @Test fun quoteRoundTrips() {
        val s = "Merhaba \"dünya\"\n\\ \u0001 ç"
        assertEquals(s, MiniJson.parse(MiniJson.quote(s)))
    }
}
