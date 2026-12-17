package ucak.domain

/*
 * Observer kalıbı. `StateFlow`, `LiveData`, `Delegates.observable` gibi hazır yapılar BİLEREK kullanılmadı:
 * çerçevenin sunduğu kalıplar sayılmaz; burada kalıp elle yazılmıştır.
 *
 * Kalıp rolleri:
 *   Subject          -> Konu (arayüz: aboneOl, aboneliktenCik, bildir)
 *   ConcreteSubject  -> Rezervasyon (Rezervasyon.kt), ortak kodu TemelKonu'dan alır
 *   Observer         -> Gozlemci
 *   ConcreteObserver -> EpostaGozlemcisi, SmsGozlemcisi, LogGozlemcisi
 */
data class RezervasyonOlayi(val pnr: String, val eskiDurum: String, val yeniDurum: String)

interface Gozlemci {                                    // Observer
    fun guncelle(olay: RezervasyonOlayi)
}

interface Konu {                                        // Subject (arayüz)
    fun aboneOl(g: Gozlemci)
    fun aboneliktenCik(g: Gozlemci)
    fun bildir(olay: RezervasyonOlayi)
}

/** Subject'in ortak gerçekleştirmesi: abone listesini tutar ve bildirimi yapar. */
open class TemelKonu : Konu {
    private val gozlemciler = mutableListOf<Gozlemci>()

    override fun aboneOl(g: Gozlemci) { gozlemciler.add(g) }
    override fun aboneliktenCik(g: Gozlemci) { gozlemciler.remove(g) }
    override fun bildir(olay: RezervasyonOlayi) {
        for (g in gozlemciler.toList()) g.guncelle(olay)   // liste kopyası: bildirim sırasında abonelik değişebilir
    }
}

class EpostaGozlemcisi(private val yazici: Yazici = STDOUT_YAZICI) : Gozlemci {      // ConcreteObserver
    override fun guncelle(olay: RezervasyonOlayi) =
        yazici("[E-POSTA] ${olay.pnr}: ${olay.eskiDurum} -> ${olay.yeniDurum}")
}

class SmsGozlemcisi(private val yazici: Yazici = STDOUT_YAZICI) : Gozlemci {         // ConcreteObserver
    override fun guncelle(olay: RezervasyonOlayi) =
        yazici("[SMS] ${olay.pnr} durumunuz: ${olay.yeniDurum}")
}

class LogGozlemcisi(private val yazici: Yazici = STDERR_YAZICI) : Gozlemci {         // ConcreteObserver
    override fun guncelle(olay: RezervasyonOlayi) =
        yazici("${olay.pnr}: ${olay.eskiDurum} -> ${olay.yeniDurum}")
}
