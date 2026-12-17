package ucak.services

import ucak.domain.Bilet
import ucak.domain.BiletFabrikasi
import ucak.domain.BusinessFabrikasi
import ucak.domain.EkBagaj
import ucak.domain.EkonomiFabrikasi
import ucak.domain.Gozlemci
import ucak.domain.OncelikliBinis
import ucak.domain.PromosyonFabrikasi
import ucak.domain.Rezervasyon
import ucak.domain.SicakYemek
import ucak.domain.eBiletMetni
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu

/** İş mantığı katmanı. Sunum katmanı ve yapay zekâ asistanı yalnızca bununla konuşur. */
class RezervasyonServisi(
    val rezervasyonlar: RezervasyonDeposu,
    val seferler: SeferDeposu,
    private val gozlemciler: List<Gozlemci> = emptyList(),
) {
    /** Bilet sınıfı adı -> ConcreteCreator (if/else zinciri yok). */
    val fabrikalar: Map<String, BiletFabrikasi> = mapOf(
        "ekonomi" to EkonomiFabrikasi(),
        "business" to BusinessFabrikasi(),
        "promosyon" to PromosyonFabrikasi(),
    )

    /** Ekstra adı -> Decorator oluşturucusu. */
    val ekstralar: Map<String, (Bilet) -> Bilet> = mapOf(
        "bagaj" to ::EkBagaj,
        "oncelik" to ::OncelikliBinis,
        "yemek" to ::SicakYemek,
    )

    fun rezervasyonYap(
        yolcu: String,
        seferNo: String,
        sinif: String,
        ekstralarListe: List<String> = emptyList(),
        indirim: String = "yok",
    ): Rezervasyon {
        val sefer = seferler.bul(seferNo)
        val fabrika = fabrikalar[sinif] ?: throw IllegalArgumentException("Bilinmeyen bilet sınıfı: $sinif. Geçerli sınıflar: ${fabrikalar.keys.joinToString(", ")}")
        var bilet = fabrika.biletSat(sefer.no, sefer.rota, sefer.tabanFiyat)
        for (ad in ekstralarListe) {                               // Decorator zinciri kurulur
            val sar = ekstralar[ad] ?: throw IllegalArgumentException("Bilinmeyen ekstra: $ad. Geçerli ekstralar: ${ekstralar.keys.joinToString(", ")}")
            bilet = sar(bilet)
        }
        val rez = Rezervasyon(yolcu, bilet, indirim)
        gozlemciler.forEach { rez.aboneOl(it) }
        rezervasyonlar.ekle(rez)
        return rez
    }

    fun ode(pnr: String) = rezervasyonlar.bul(pnr).ode()
    fun checkIn(pnr: String) = rezervasyonlar.bul(pnr).checkIn()
    fun iptal(pnr: String) = rezervasyonlar.bul(pnr).iptal()
    fun eBilet(pnr: String): String = eBiletMetni(rezervasyonlar.bul(pnr).bilet)
}
