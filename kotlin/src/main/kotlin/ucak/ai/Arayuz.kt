package ucak.ai

/*
 * LLM bölümünün ortak arayüzü (Adapter kalıbında Target rolü).
 *
 * Kalıp rolleri (Adapter):
 *   Target  -> LLMIstemcisi    (uygulamanın beklediği arayüz)
 *   Adapter -> GeminiAdapter   (Gemini REST API'sini bu arayüze uyarlar)
 *   Adaptee -> Gemini REST API (uygulamanın dışındaki, farklı arayüzlü servis)
 */
open class LLMHatasi(mesaj: String, neden: Throwable? = null) : Exception(mesaj, neden)

/** Geçici hata (zaman aşımı, 429, 5xx): yeniden denemek mantıklıdır. */
class LLMGeciciHatasi(mesaj: String, neden: Throwable? = null) : LLMHatasi(mesaj, neden)

interface LLMIstemcisi {                                // Target
    fun yanitUret(istem: String): String
}
