package ucak.ai

import ucak.domain.STDERR_YAZICI
import ucak.domain.Yazici

/*
 * Decorator kalıbı (LLM için): tekrar deneme, önbellek, loglama.
 * NOT: nesne sarmalayan GoF Decorator'dır; Kotlin'in `by` delegasyonu kullanılmadı, devretme açıkça yazıldı.
 *
 * Kalıp rolleri:
 *   Component         -> LLMIstemcisi
 *   ConcreteComponent -> GeminiAdapter, SahteLLM
 *   Decorator         -> LLMDekoratoru
 *   ConcreteDecorator -> TekrarDeneyenLLM, OnbellekliLLM, LogLLM
 *
 * Sıra önemlidir: LogLLM(OnbellekliLLM(TekrarDeneyenLLM(adapter))). Önbellek dışarıda olduğu için
 * önbellekten gelen yanıtta retry ve ağ çağrısı hiç yapılmaz.
 */
abstract class LLMDekoratoru(val sarilan: LLMIstemcisi) : LLMIstemcisi             // Decorator

class TekrarDeneyenLLM(                                                            // ConcreteDecorator
    llm: LLMIstemcisi,
    private val deneme: Int = 3,
    private val beklemeMs: Long = 500,
    private val uyku: (Long) -> Unit = { Thread.sleep(it) },
    private val yazici: Yazici = STDERR_YAZICI,
) : LLMDekoratoru(llm) {
    override fun yanitUret(istem: String): String {
        for (i in 0 until deneme) {
            try {
                return sarilan.yanitUret(istem)
            } catch (e: LLMGeciciHatasi) {
                if (i == deneme - 1) throw e
                yazici("Geçici hata (${e.message}), yeniden deneniyor ${i + 1}/${deneme - 1}")
                uyku(beklemeMs * (1L shl i))
            }
        }
        throw IllegalStateException("ulaşılamaz")
    }
}

class OnbellekliLLM(                                                               // ConcreteDecorator
    llm: LLMIstemcisi,
    private val yazici: Yazici = STDERR_YAZICI,
) : LLMDekoratoru(llm) {
    private val onbellek = mutableMapOf<String, String>()

    override fun yanitUret(istem: String): String {
        onbellek[istem]?.let {
            yazici("Önbellekten döndü")
            return it
        }
        return sarilan.yanitUret(istem).also { onbellek[istem] = it }
    }
}

class LogLLM(                                                                      // ConcreteDecorator
    llm: LLMIstemcisi,
    private val yazici: Yazici = STDERR_YAZICI,
) : LLMDekoratoru(llm) {
    override fun yanitUret(istem: String): String {
        val baslangic = System.nanoTime()
        val yanit = sarilan.yanitUret(istem)                        // içerik loglanmaz (gizlilik)
        val sure = (System.nanoTime() - baslangic) / 1e9
        yazici("LLM yanıtı ${String.format(java.util.Locale.ROOT, "%.3f", sure)}s, ${yanit.length} karakter")
        return yanit
    }
}
