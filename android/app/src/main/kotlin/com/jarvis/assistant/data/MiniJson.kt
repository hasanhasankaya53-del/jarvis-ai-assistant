package com.jarvis.assistant.data

/** Bağımlılıksız küçük JSON ayrıştırıcı (Android'e bağlı değil; JVM'de birim testlenir). */
object MiniJson {
    class JsonException(message: String) : Exception(message)

    private const val MAX_DEPTH = 64

    fun parse(text: String): Any? {
        val p = Parser(text)
        val v = p.value(0)
        p.skipWs()
        if (p.i != text.length) throw JsonException("JSON sonunda fazladan veri var")
        return v
    }

    /** Bir metni JSON dizgesi olarak (tırnaklı) kaçışlar. */
    fun quote(s: String): String {
        val sb = StringBuilder("\"")
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (c < ' ') sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        return sb.append('"').toString()
    }

    private class Parser(val s: String) {
        var i = 0

        fun skipWs() { while (i < s.length && s[i].isWhitespace()) i++ }

        fun value(depth: Int): Any? {
            if (depth > MAX_DEPTH) throw JsonException("JSON çok derin")
            skipWs()
            if (i >= s.length) throw JsonException("JSON beklenmedik şekilde bitti")
            return when (val c = s[i]) {
                '{' -> obj(depth)
                '[' -> arr(depth)
                '"' -> str()
                't' -> lit("true", true)
                'f' -> lit("false", false)
                'n' -> lit("null", null)
                else -> if (c == '-' || c.isDigit()) num() else throw JsonException("Beklenmeyen karakter '$c' (konum $i)")
            }
        }

        private fun lit(word: String, v: Any?): Any? {
            if (!s.startsWith(word, i)) throw JsonException("Geçersiz değer (konum $i)")
            i += word.length
            return v
        }

        private fun num(): Double {
            val st = i
            while (i < s.length && s[i] in "+-0123456789.eE") i++
            return s.substring(st, i).toDoubleOrNull() ?: throw JsonException("Geçersiz sayı (konum $st)")
        }

        private fun str(): String {
            i++ // açılış "
            val sb = StringBuilder()
            while (true) {
                if (i >= s.length) throw JsonException("Dizge kapanmadı")
                val c = s[i++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (i >= s.length) throw JsonException("Geçersiz kaçış")
                        when (val e = s[i++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 > s.length) throw JsonException("Geçersiz \\u kaçışı")
                                val cp = s.substring(i, i + 4).toIntOrNull(16) ?: throw JsonException("Geçersiz \\u kaçışı")
                                sb.append(cp.toChar()); i += 4
                            }
                            else -> throw JsonException("Bilinmeyen kaçış '\\$e'")
                        }
                    }
                    else -> sb.append(c)
                }
            }
        }

        private fun arr(depth: Int): List<Any?> {
            i++ // [
            val out = ArrayList<Any?>()
            skipWs()
            if (i < s.length && s[i] == ']') { i++; return out }
            while (true) {
                out.add(value(depth + 1))
                skipWs()
                if (i >= s.length) throw JsonException("Dizi kapanmadı")
                when (s[i++]) {
                    ',' -> continue
                    ']' -> return out
                    else -> throw JsonException("Dizide ',' veya ']' bekleniyordu")
                }
            }
        }

        private fun obj(depth: Int): Map<String, Any?> {
            i++ // {
            val out = LinkedHashMap<String, Any?>()
            skipWs()
            if (i < s.length && s[i] == '}') { i++; return out }
            while (true) {
                skipWs()
                if (i >= s.length || s[i] != '"') throw JsonException("Nesne anahtarı bekleniyordu (konum $i)")
                val k = str()
                skipWs()
                if (i >= s.length || s[i] != ':') throw JsonException("':' bekleniyordu (konum $i)")
                i++
                out[k] = value(depth + 1)
                skipWs()
                if (i >= s.length) throw JsonException("Nesne kapanmadı")
                when (s[i++]) {
                    ',' -> continue
                    '}' -> return out
                    else -> throw JsonException("Nesnede ',' veya '}' bekleniyordu")
                }
            }
        }
    }
}

internal fun Any?.asObj(): Map<*, *>? = this as? Map<*, *>
internal fun Any?.asList(): List<*>? = this as? List<*>
internal fun Map<*, *>.str(key: String): String? = this[key] as? String
internal fun Map<*, *>.bool(key: String): Boolean? = this[key] as? Boolean
