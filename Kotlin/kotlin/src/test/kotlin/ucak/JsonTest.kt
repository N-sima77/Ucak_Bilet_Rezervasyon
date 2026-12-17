package ucak

import ucak.ai.JsonHatasi
import ucak.ai.jsonAyristir
import ucak.ai.jsonYaz
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class JsonTest {
    @Test fun ic_ice_yapiyiOkur() {
        val v = jsonAyristir(""" {"a": [1, 2.5, "x"], "b": {"c": true, "d": null}} """) as Map<*, *>
        assertEquals(listOf(1.0, 2.5, "x"), v["a"])
        assertEquals(mapOf("c" to true, "d" to null), v["b"])
    }

    @Test fun kacisDizileriniOkur() {
        assertEquals("a\"b\\c\nç", jsonAyristir("\"a\\\"b\\\\c\\n\\u00e7\""))
    }

    @Test fun bozukJsonHataVerir() {
        for (bozuk in listOf("{", "{\"a\" 1}", "[1,", "tru", "\"acik", "{} fazla")) {
            assertFailsWith<JsonHatasi>(bozuk) { jsonAyristir(bozuk) }
        }
    }

    @Test fun yazipGeriOkuyunca_ayniKalir() {
        val veri = mapOf("metin" to "tırnak \" ve satır\nsonu", "sayi" to 3, "liste" to listOf("a", true, null))
        val geri = jsonAyristir(jsonYaz(veri)) as Map<*, *>
        assertEquals("tırnak \" ve satır\nsonu", geri["metin"])
        assertEquals(3.0, geri["sayi"])
        assertEquals(listOf("a", true, null), geri["liste"])
    }

    @Test fun turkceKarakterlerKorunur() {
        assertEquals("öğrenci İstanbul", jsonAyristir(jsonYaz("öğrenci İstanbul")))
    }
}
