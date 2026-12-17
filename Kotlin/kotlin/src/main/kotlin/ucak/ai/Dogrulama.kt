package ucak.ai

import ucak.repository.KayitBulunamadi
import ucak.repository.SeferDeposu

/*
 * Chain of Responsibility kalıbı: model çıktısına güvenmeden doğrulama zinciri.
 *
 * Model yanlış, eksik veya kötü niyetli (prompt injection) çıktı üretebilir. Her halka tek bir kuralı kontrol
 * eder; ihlalde zinciri durdurur. Yeni kural = yeni halka.
 *
 * Kalıp rolleri:
 *   Handler         -> Dogrulayici
 *   ConcreteHandler -> SemaDogrulayici, SeferDogrulayici, SecenekDogrulayici
 *   Client          -> RezervasyonAsistani (ai/Asistan.kt)
 */
class GecersizModelCiktisi(mesaj: String) : Exception(mesaj)

abstract class Dogrulayici {                                    // Handler
    var sonraki: Dogrulayici? = null
        private set

    fun sonrakiAta(sonraki: Dogrulayici): Dogrulayici {
        this.sonraki = sonraki
        return sonraki
    }

    fun isle(istek: Map<String, Any?>): Map<String, Any?> {
        dogrula(istek)                                          // ihlalde istisna: zincir durur
        return sonraki?.isle(istek) ?: istek
    }

    protected abstract fun dogrula(istek: Map<String, Any?>)
}

class SemaDogrulayici : Dogrulayici() {                         // ConcreteHandler
    override fun dogrula(istek: Map<String, Any?>) {
        if (istek["sefer_no"] !is String) throw GecersizModelCiktisi("Model geçerli bir sefer belirtmedi")
        if (istek["sinif"] !is String) throw GecersizModelCiktisi("Model bilet sınıfı belirtmedi")
        if (istek.containsKey("ekstralar") && istek["ekstralar"] !is List<*>) throw GecersizModelCiktisi("Ekstralar liste olmalı")
        if (istek.containsKey("indirim") && istek["indirim"] !is String) throw GecersizModelCiktisi("İndirim metin olmalı")
    }
}

class SeferDogrulayici(private val seferler: SeferDeposu) : Dogrulayici() {   // ConcreteHandler
    override fun dogrula(istek: Map<String, Any?>) {
        val no = istek["sefer_no"] as String
        try {
            seferler.bul(no)
        } catch (e: KayitBulunamadi) {
            throw GecersizModelCiktisi("Model olmayan bir sefer üretti: $no")
        }
    }
}

class SecenekDogrulayici(                                       // ConcreteHandler
    private val siniflar: Set<String>,
    private val ekstralar: Set<String>,
    private val indirimler: Set<String>,
) : Dogrulayici() {
    override fun dogrula(istek: Map<String, Any?>) {
        val sinif = istek["sinif"] as String
        if (sinif !in siniflar) throw GecersizModelCiktisi("Geçersiz bilet sınıfı: $sinif")
        for (e in (istek["ekstralar"] as? List<*>) ?: emptyList<Any?>()) {
            if (e !in ekstralar) throw GecersizModelCiktisi("Geçersiz ekstra: $e")
        }
        val indirim = (istek["indirim"] as? String) ?: "yok"
        if (indirim !in indirimler) throw GecersizModelCiktisi("Geçersiz indirim: $indirim")
    }
}
