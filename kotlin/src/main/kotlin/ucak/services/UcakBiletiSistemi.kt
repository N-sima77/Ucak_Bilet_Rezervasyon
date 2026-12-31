package ucak.services

import ucak.ai.RezervasyonAsistani
import ucak.domain.Rezervasyon
import ucak.domain.RezervasyonGrubu
import ucak.domain.Sefer

/*
 * Facade kalıbı: arayüz katmanı (konsol, ileride Android ekranları) iki ayrı alt sistemi tanımak zorunda kalmaz:
 *   1) rezervasyon alt sistemi: RezervasyonServisi (fabrikalar, dekoratörler, State, Observer, Command, Composite, depolar)
 *   2) yapay zekâ alt sistemi: RezervasyonAsistani (Adapter, Decorator, doğrulama zinciri, insan onayı)
 * Facade yalnızca devreder ve alt sistemleri doğru sırada çağırır; iş kuralı içermez.
 *
 * Kalıp rolleri:
 *   Facade     -> UcakBiletiSistemi
 *   Subsystems -> RezervasyonServisi, RezervasyonAsistani (ve onların kullandığı sınıflar)
 *   Client     -> Konsol (presentation)
 */
class AsistanKapali(mesaj: String) : RuntimeException(mesaj)

class UcakBiletiSistemi(                                // Facade
    private val rezervasyonlar: RezervasyonServisi,     // alt sistem 1
    private val asistan: RezervasyonAsistani? = null,   // alt sistem 2 (kapalı olabilir)
) {
    val yapayZekaAcik: Boolean get() = asistan != null

    // --- rezervasyon alt sistemi
    fun seferleriListele(): List<Sefer> = rezervasyonlar.seferler.listele()

    fun rezervasyonYap(
        yolcu: String,
        seferNo: String,
        sinif: String,
        ekstralar: List<String> = emptyList(),
        indirim: String = "yok",
    ): Rezervasyon = rezervasyonlar.rezervasyonYap(yolcu, seferNo, sinif, ekstralar, indirim)

    fun rezervasyonlariListele(): List<Rezervasyon> = rezervasyonlar.rezervasyonlar.listele()
    fun ode(pnr: String) = rezervasyonlar.ode(pnr)
    fun checkIn(pnr: String) = rezervasyonlar.checkIn(pnr)
    fun iptal(pnr: String) = rezervasyonlar.iptal(pnr)
    fun eBilet(pnr: String): String = rezervasyonlar.eBilet(pnr)
    fun sonIslemiGeriAl(): String = rezervasyonlar.sonIslemiGeriAl()
    fun islemGecmisi(): List<String> = rezervasyonlar.islemGecmisi()

    // --- grup rezervasyonları (Composite)
    fun grupOlustur(ad: String, pnrler: List<String>, altGruplar: List<String> = emptyList()): RezervasyonGrubu =
        rezervasyonlar.grupOlustur(ad, pnrler, altGruplar)

    fun grup(ad: String): RezervasyonGrubu = rezervasyonlar.gruplar.bul(ad)
    fun gruplariListele(): List<RezervasyonGrubu> = rezervasyonlar.gruplar.listele()
    fun grupOde(ad: String) = rezervasyonlar.grupOde(ad)
    fun grupCheckIn(ad: String) = rezervasyonlar.grupCheckIn(ad)
    fun grupIptal(ad: String) = rezervasyonlar.grupIptal(ad)

    // --- yapay zekâ alt sistemi: üç ayrı çağrı (istek çıkar, özetle, onayla ve yap) tek çağrıya indirilir
    /** Serbest metinden rezervasyon yapar; `onayVer` asistanın anladığı özeti gösterir ve kullanıcı onayını döndürür. */
    fun asistanlaRezervasyon(yolcu: String, metin: String, onayVer: (String) -> Boolean): Rezervasyon {
        val a = asistan ?: throw AsistanKapali("Yapay zekâ asistanı şu anda kapalı")
        val istek = a.istekCikar(metin)
        val onay = onayVer(a.ozet(istek))
        return a.rezervasyonYap(yolcu, istek, onay)
    }
}
