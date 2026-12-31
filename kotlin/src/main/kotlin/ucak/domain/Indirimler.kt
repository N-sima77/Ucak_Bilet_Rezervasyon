package ucak.domain

/*
 * Strategy kalıbı: indirim hesabı değişen bir algoritmadır; her indirim türü ayrı bir sınıftır.
 *
 * Kalıp rolleri:
 *   Strategy         -> IndirimStratejisi (arayüz)
 *   ConcreteStrategy -> IndirimsizStrateji, OgrenciIndirimi, SadakatIndirimi, KampanyaIndirimi
 *   Context          -> Rezervasyon (stratejiyi koduyla seçer, odenecekTutar() içinde ona devreder,
 *                       indirimDegistir() ile çalışma zamanında değiştirir)
 */
interface IndirimStratejisi {                           // Strategy
    fun uygula(tutar: Double): Double
}

class IndirimsizStrateji : IndirimStratejisi {          // ConcreteStrategy
    override fun uygula(tutar: Double): Double = tutar
}

class OgrenciIndirimi : IndirimStratejisi {             // ConcreteStrategy
    override fun uygula(tutar: Double): Double = tutar * 0.85
}

class SadakatIndirimi : IndirimStratejisi {             // ConcreteStrategy
    override fun uygula(tutar: Double): Double = tutar * 0.90
}

class KampanyaIndirimi : IndirimStratejisi {            // ConcreteStrategy
    override fun uygula(tutar: Double): Double = maxOf(tutar - 200, 0.0)
}

/** İndirim kodu -> strateji kaydı. Yeni indirim = yeni bir ConcreteStrategy sınıfı + bu kayda bir satır. */
val INDIRIMLER: MutableMap<String, IndirimStratejisi> = mutableMapOf(
    "yok" to IndirimsizStrateji(),
    "ogrenci" to OgrenciIndirimi(),
    "sadakat" to SadakatIndirimi(),
    "kampanya" to KampanyaIndirimi(),
)
