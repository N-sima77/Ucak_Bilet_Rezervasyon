package ucak.services

import ucak.domain.Bilet
import ucak.domain.BiletFabrikasi
import ucak.domain.BusinessFabrikasi
import ucak.domain.CheckInKomutu
import ucak.domain.EkBagaj
import ucak.domain.EkonomiFabrikasi
import ucak.domain.Gozlemci
import ucak.domain.IptalKomutu
import ucak.domain.IslemYoneticisi
import ucak.domain.OdemeKomutu
import ucak.domain.OncelikliBinis
import ucak.domain.PromosyonFabrikasi
import ucak.domain.RezervasyonGrubu
import ucak.domain.Rezervasyon
import ucak.domain.SicakYemek
import ucak.domain.eBiletMetni
import ucak.repository.GrupDeposu
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu

/** İş mantığı katmanı. Sunum katmanı ve yapay zekâ asistanı yalnızca bununla konuşur. */
class RezervasyonServisi(
    val rezervasyonlar: RezervasyonDeposu,
    val seferler: SeferDeposu,
    private val gozlemciler: List<Gozlemci> = emptyList(),
    private val yonetici: IslemYoneticisi = IslemYoneticisi(),     // Command: Invoker
    val gruplar: GrupDeposu = GrupDeposu(),                    // Composite: grup kökleri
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

    // Command: işlemler komut nesnesi olarak çalıştırılır ve geçmişe yazılır (Client rolü)
    fun ode(pnr: String) = yonetici.calistir(OdemeKomutu(rezervasyonlar.bul(pnr)))
    fun checkIn(pnr: String) = yonetici.calistir(CheckInKomutu(rezervasyonlar.bul(pnr)))
    fun iptal(pnr: String) = yonetici.calistir(IptalKomutu(rezervasyonlar.bul(pnr)))

    /** Composite: verilen rezervasyonlardan (ve isteğe bağlı alt gruplardan) bir grup oluşturur. */
    fun grupOlustur(ad: String, pnrler: List<String>, altGruplar: List<String> = emptyList()): RezervasyonGrubu {
        require(ad.isNotBlank()) { "Grup adı boş olamaz" }
        require(pnrler.isNotEmpty() || altGruplar.isNotEmpty()) { "Gruba en az bir rezervasyon veya alt grup eklenmeli" }
        val grup = RezervasyonGrubu(ad.trim())
        pnrler.forEach { grup.ekle(rezervasyonlar.bul(it)) }
        altGruplar.forEach { grup.ekle(gruplar.bul(it)) }
        gruplar.ekle(grup)
        return grup
    }

    fun grupOde(ad: String) = gruplar.bul(ad).ode()
    fun grupCheckIn(ad: String) = gruplar.bul(ad).checkIn()
    fun grupIptal(ad: String) = gruplar.bul(ad).iptal()

    /** Son işlemi geri alır; geri alınan işlemin açıklamasını döndürür. */
    fun sonIslemiGeriAl(): String = yonetici.sonIslemiGeriAl().aciklama

    /** Yapılan işlemlerin açıklamaları (eskiden yeniye). */
    fun islemGecmisi(): List<String> = yonetici.gecmis()

    fun eBilet(pnr: String): String = eBiletMetni(rezervasyonlar.bul(pnr).bilet)
}
