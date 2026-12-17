package ucak.ai

/*
 * Küçük, bağımlılıksız JSON okuyucu/yazıcı. Alan katmanının hiçbir kütüphaneye (kotlinx.serialization, org.json)
 * bağlanmaması için yazıldı; Android'de ve masaüstü JVM'de aynı kod çalışır.
 * Okuma sonucu: Map<String, Any?>, List<Any?>, String, Double, Boolean ya da null.
 */
class JsonHatasi(mesaj: String) : Exception(mesaj)

fun jsonAyristir(metin: String): Any? = JsonAyristirici(metin).ayristir()

fun jsonYaz(deger: Any?): String = when (deger) {
    null -> "null"
    is String -> "\"" + kacis(deger) + "\""
    is Boolean, is Int, is Long -> deger.toString()
    is Double -> if (deger == deger.toLong().toDouble()) deger.toLong().toString() else deger.toString()
    is Map<*, *> -> deger.entries.joinToString(",", "{", "}") { jsonYaz(it.key.toString()) + ":" + jsonYaz(it.value) }
    is List<*> -> deger.joinToString(",", "[", "]") { jsonYaz(it) }
    else -> throw JsonHatasi("Desteklenmeyen tür: ${deger::class.simpleName}")
}

private fun kacis(s: String): String {
    val sb = StringBuilder()
    for (c in s) when {
        c == '"' -> sb.append("\\\"")
        c == '\\' -> sb.append("\\\\")
        c == '\n' -> sb.append("\\n")
        c == '\r' -> sb.append("\\r")
        c == '\t' -> sb.append("\\t")
        c < ' ' -> sb.append("\\u%04x".format(c.code))
        else -> sb.append(c)
    }
    return sb.toString()
}

private class JsonAyristirici(private val s: String) {
    private var i = 0

    fun ayristir(): Any? {
        val d = deger()
        bosluk()
        if (i != s.length) hata("Fazladan karakter")
        return d
    }

    private fun hata(mesaj: String): Nothing = throw JsonHatasi("$mesaj (konum $i)")
    private fun bosluk() { while (i < s.length && s[i].isWhitespace()) i++ }

    private fun deger(): Any? {
        bosluk()
        if (i >= s.length) hata("Beklenmeyen son")
        return when (s[i]) {
            '{' -> nesne()
            '[' -> dizi()
            '"' -> metin()
            't' -> sabit("true", true)
            'f' -> sabit("false", false)
            'n' -> sabit("null", null)
            else -> sayi()
        }
    }

    private fun sabit(ad: String, deger: Any?): Any? {
        if (!s.startsWith(ad, i)) hata("Geçersiz değer")
        i += ad.length
        return deger
    }

    private fun nesne(): Map<String, Any?> {
        val sonuc = LinkedHashMap<String, Any?>()
        i++
        bosluk()
        if (i < s.length && s[i] == '}') { i++; return sonuc }
        while (true) {
            bosluk()
            if (i >= s.length || s[i] != '"') hata("Anahtar bekleniyordu")
            val anahtar = metin()
            bosluk()
            if (i >= s.length || s[i] != ':') hata("':' bekleniyordu")
            i++
            sonuc[anahtar] = deger()
            bosluk()
            if (i >= s.length) hata("Beklenmeyen son")
            when (s[i]) {
                ',' -> i++
                '}' -> { i++; return sonuc }
                else -> hata("',' veya '}' bekleniyordu")
            }
        }
    }

    private fun dizi(): List<Any?> {
        val sonuc = mutableListOf<Any?>()
        i++
        bosluk()
        if (i < s.length && s[i] == ']') { i++; return sonuc }
        while (true) {
            sonuc.add(deger())
            bosluk()
            if (i >= s.length) hata("Beklenmeyen son")
            when (s[i]) {
                ',' -> i++
                ']' -> { i++; return sonuc }
                else -> hata("',' veya ']' bekleniyordu")
            }
        }
    }

    private fun metin(): String {
        i++                                                        // açılış tırnağı
        val sb = StringBuilder()
        while (true) {
            if (i >= s.length) hata("Kapanmamış metin")
            val c = s[i++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (i >= s.length) hata("Kapanmamış kaçış")
                    when (val e = s[i++]) {
                        '"', '\\', '/' -> sb.append(e)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (i + 4 > s.length) hata("Geçersiz \\u kaçışı")
                            val kod = s.substring(i, i + 4).toIntOrNull(16) ?: hata("Geçersiz \\u kaçışı")
                            sb.append(kod.toChar()); i += 4
                        }
                        else -> hata("Geçersiz kaçış")
                    }
                }
                else -> sb.append(c)
            }
        }
    }

    private fun sayi(): Double {
        val bas = i
        while (i < s.length && (s[i].isDigit() || s[i] in "+-.eE")) i++
        return s.substring(bas, i).toDoubleOrNull() ?: hata("Geçersiz sayı")
    }
}
