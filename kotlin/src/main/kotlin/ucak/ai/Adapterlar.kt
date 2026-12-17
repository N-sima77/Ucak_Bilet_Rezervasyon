package ucak.ai

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.util.Locale

/*
 * Adapter kalıbı: farklı model sağlayıcıları aynı LLMIstemcisi arayüzüne uyarlanır.
 * Uygulamanın geri kalanı yalnızca LLMIstemcisi'ni bilir; sağlayıcı değiştirmek yeni bir Adapter yazmaktır.
 *
 * Ağ erişimi HttpGonderici arkasındadır; bu sayede Adapter'ın mantığı gerçek ağ olmadan test edilir.
 * Varsayılan taşıyıcı HttpURLConnection kullanır (masaüstü JVM'de ve Android'de çalışır).
 */
class HttpDurumHatasi(val kod: Int) : IOException("HTTP $kod")

fun interface HttpGonderici {
    @Throws(IOException::class)
    fun gonder(url: String, govde: String, basliklar: Map<String, String>, zamanAsimiMs: Int): String
}

class JvmHttpGonderici : HttpGonderici {
    override fun gonder(url: String, govde: String, basliklar: Map<String, String>, zamanAsimiMs: Int): String {
        val baglanti = URI(url).toURL().openConnection() as HttpURLConnection
        try {
            baglanti.requestMethod = "POST"
            baglanti.connectTimeout = zamanAsimiMs
            baglanti.readTimeout = zamanAsimiMs
            baglanti.doOutput = true
            basliklar.forEach { (ad, deger) -> baglanti.setRequestProperty(ad, deger) }
            baglanti.outputStream.use { it.write(govde.toByteArray(Charsets.UTF_8)) }
            val kod = baglanti.responseCode
            if (kod !in 200..299) throw HttpDurumHatasi(kod)
            return baglanti.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
        } finally {
            baglanti.disconnect()
        }
    }
}

class GeminiAdapter(                                    // Adapter
    apiKey: String? = null,
    model: String? = null,
    private val zamanAsimiMs: Int = 20_000,
    private val gonderici: HttpGonderici = JvmHttpGonderici(),
    private val temelUrl: String = "https://generativelanguage.googleapis.com/v1beta/models",
    ortam: (String) -> String? = System::getenv,
) : LLMIstemcisi {
    private val anahtar: String = (apiKey ?: ortam("GEMINI_API_KEY"))?.takeIf { it.isNotBlank() }
        ?: throw LLMHatasi("GEMINI_API_KEY ortam değişkeni tanımlı değil")
    private val model: String = model ?: ortam("GEMINI_MODEL") ?: "gemini-flash-latest"

    override fun yanitUret(istem: String): String {
        val govde = jsonYaz(mapOf(
            "contents" to listOf(mapOf("parts" to listOf(mapOf("text" to istem)))),
            "generationConfig" to mapOf("responseMimeType" to "application/json"),
        ))
        val basliklar = mapOf("Content-Type" to "application/json", "x-goog-api-key" to anahtar)
        val ham = try {
            gonderici.gonder("$temelUrl/$model:generateContent", govde, basliklar, zamanAsimiMs)
        } catch (e: HttpDurumHatasi) {
            if (e.kod in GECICI_KODLAR) throw LLMGeciciHatasi("HTTP ${e.kod}", e)
            throw LLMHatasi("HTTP ${e.kod}", e)
        } catch (e: IOException) {
            throw LLMGeciciHatasi(e.message ?: "ağ hatası", e)
        }
        return yanitMetni(ham)
    }

    private fun yanitMetni(ham: String): String {
        try {
            val kok = jsonAyristir(ham) as? Map<*, *>
            val aday = (kok?.get("candidates") as? List<*>)?.firstOrNull() as? Map<*, *>
            val parca = ((aday?.get("content") as? Map<*, *>)?.get("parts") as? List<*>)?.firstOrNull() as? Map<*, *>
            return parca?.get("text") as? String ?: throw LLMHatasi("Beklenmeyen yanıt biçimi")
        } catch (e: JsonHatasi) {
            throw LLMHatasi("Beklenmeyen yanıt biçimi", e)
        }
    }

    private companion object {
        val GECICI_KODLAR = setOf(429, 500, 502, 503, 504)
    }
}

/** Türkçe İ/I sorununu çözen küçük harfe çevirme. */
internal fun kucult(metin: String): String = metin.replace("İ", "i").replace("I", "ı").lowercase(Locale.ROOT)

/**
 * Adapter'ın test/simülasyon eşi: gerçek model yerine kural tabanlı simülasyon. API anahtarı gerekmez.
 *
 * geciciHataSayisi: ilk N çağrıda zaman aşımı simüle eder (Retry'ı göstermek için)
 * bozukCikti:       JSON olmayan yanıt döndürür (doğrulama zincirini göstermek için)
 * olmayanSefer:     var olmayan bir sefer üretir (halüsinasyon simülasyonu)
 */
class SahteLLM(
    geciciHataSayisi: Int = 0,
    private val bozukCikti: Boolean = false,
    private val olmayanSefer: Boolean = false,
) : LLMIstemcisi {
    private var kalanHata = geciciHataSayisi
    var cagriSayisi = 0
        private set

    override fun yanitUret(istem: String): String {
        cagriSayisi++
        if (kalanHata > 0) {
            kalanHata--
            throw LLMGeciciHatasi("simüle edilen zaman aşımı")
        }
        if (bozukCikti) return "Üzgünüm, isteğinizi tam anlayamadım."
        val m = kucult(kullaniciMetni(istem))
        if ("unut" in m) return jsonYaz(mapOf("komut" to "tum_rezervasyonlari_iptal_et"))   // prompt injection simülasyonu
        var sefer: String? = when {
            "londra" in m -> "TK202"
            "ankara" in m -> "TK101"
            "istanbul" in m -> "TK102"
            else -> null
        }
        if (olmayanSefer) sefer = "TK999"
        val sinif = when {
            "business" in m -> "business"
            "promosyon" in m -> "promosyon"
            else -> "ekonomi"
        }
        val ekstralar = listOf("bagaj" to "bagaj", "öncelik" to "oncelik", "yemek" to "yemek")
            .filter { it.first in m }.map { it.second }
        val indirim = listOf("öğrenci" to "ogrenci", "sadakat" to "sadakat", "kampanya" to "kampanya")
            .firstOrNull { it.first in m }?.second ?: "yok"
        return jsonYaz(mapOf("sefer_no" to sefer, "sinif" to sinif, "ekstralar" to ekstralar, "indirim" to indirim))
    }

    private fun kullaniciMetni(istem: String): String =
        if ("<<<" in istem && ">>>" in istem) istem.substringAfter("<<<").substringBeforeLast(">>>") else istem
}
