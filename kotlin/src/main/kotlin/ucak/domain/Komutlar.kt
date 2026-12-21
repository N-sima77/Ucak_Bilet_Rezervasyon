package ucak.domain

/*
 * Command kalıbı: rezervasyon işlemleri (ödeme, check-in, iptal) birer NESNE olarak ele alınır.
 * Böylece yapılan işlemlerin kaydı tutulur ve son işlem GERİ ALINABİLİR (operatör hatasını düzeltme).
 *
 * Kalıp rolleri:
 *   Command         -> Komut (arayüz: calistir, geriAl, aciklama)
 *   ConcreteCommand -> OdemeKomutu, CheckInKomutu, IptalKomutu
 *   Receiver        -> Rezervasyon (işi asıl yapan; kendi durumunu değiştirir)
 *   Invoker         -> IslemYoneticisi (komutu çalıştırır, geçmişi tutar, son işlemi geri alır)
 *   Client          -> RezervasyonServisi (komut nesnelerini oluşturur)
 *
 * Sınır: yalnızca IslemYoneticisi üzerinden yapılan işlemler geri alınır.
 */
class GeriAlinacakIslemYok(mesaj: String) : RuntimeException(mesaj)

interface Komut {                                       // Command
    val aciklama: String
    fun calistir()
    fun geriAl()
}

/** ConcreteCommand'ların ortak tabanı: işlemden ÖNCEKİ durumu saklar, geri alma bunu geri yükler. */
abstract class RezervasyonKomutu(protected val rezervasyon: Rezervasyon) : Komut {
    private var oncekiDurum: RezervasyonDurumu? = null
    private var oncekiIade: Double = 0.0

    protected abstract fun uygula()

    final override fun calistir() {
        oncekiDurum = rezervasyon.durum
        oncekiIade = rezervasyon.iadeTutari
        uygula()            // geçersiz işlemde istisna fırlar; yönetici böyle bir komutu geçmişe yazmaz
    }

    final override fun geriAl() {
        val onceki = oncekiDurum ?: throw IllegalStateException("Komut henüz çalıştırılmadı")
        rezervasyon.iadeTutari = oncekiIade
        rezervasyon.durumDegistir(onceki)               // Observer: geri alma da bildirilir
    }
}

class OdemeKomutu(rezervasyon: Rezervasyon) : RezervasyonKomutu(rezervasyon) {            // ConcreteCommand
    override val aciklama: String get() = "Ödeme (${rezervasyon.pnr})"
    override fun uygula() = rezervasyon.ode()
}

class CheckInKomutu(rezervasyon: Rezervasyon) : RezervasyonKomutu(rezervasyon) {           // ConcreteCommand
    override val aciklama: String get() = "Check-in (${rezervasyon.pnr})"
    override fun uygula() = rezervasyon.checkIn()
}

class IptalKomutu(rezervasyon: Rezervasyon) : RezervasyonKomutu(rezervasyon) {             // ConcreteCommand
    override val aciklama: String get() = "İptal (${rezervasyon.pnr})"
    override fun uygula() = rezervasyon.iptal()
}

/** Invoker: hangi somut komutun çalıştığını bilmez, yalnızca Komut arayüzünü tanır. */
class IslemYoneticisi {
    private val kayit = ArrayDeque<Komut>()

    fun calistir(komut: Komut) {
        komut.calistir()
        kayit.addLast(komut)
    }

    /** Son işlemi geri alır ve geri alınan komutu döndürür. */
    fun sonIslemiGeriAl(): Komut {
        val komut = kayit.removeLastOrNull() ?: throw GeriAlinacakIslemYok("Geri alınacak işlem yok")
        komut.geriAl()
        return komut
    }

    /** Yapılan işlemlerin açıklamaları (eskiden yeniye). */
    fun gecmis(): List<String> = kayit.map { it.aciklama }
}
