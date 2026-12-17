package ucak.domain

/*
 * State kalıbı.
 *
 * Kalıp rolleri:
 *   State         -> RezervasyonDurumu (soyut sınıf: ode, checkIn, iptal)
 *   ConcreteState -> Opsiyonlu, Odendi, CheckInYapildi, Iptal
 *   Context       -> Rezervasyon (domain/Rezervasyon.kt)
 *
 * Geçersiz geçişler GecersizIslemHatasi fırlatır; "iptal edilmiş bilete check-in" gibi kurallar
 * if/else yerine durumun içinde yaşar. Durumlar bilerek `object` değil sınıftır (Singleton kullanılmaz).
 */
class GecersizIslemHatasi(mesaj: String) : RuntimeException(mesaj)

abstract class RezervasyonDurumu {                      // State
    abstract val ad: String
    abstract fun ode(rez: Rezervasyon)
    abstract fun checkIn(rez: Rezervasyon)
    abstract fun iptal(rez: Rezervasyon)

    protected fun hata(islem: String, ipucu: String? = null): Nothing {
        val ek = if (ipucu != null) " ($ipucu)" else ""
        throw GecersizIslemHatasi("Rezervasyon '$ad' durumunda olduğu için $islem yapılamaz$ek")
    }
}

class Opsiyonlu : RezervasyonDurumu() {                 // ConcreteState
    override val ad = "Opsiyonlu"
    override fun ode(rez: Rezervasyon) = rez.durumDegistir(Odendi())
    override fun checkIn(rez: Rezervasyon) = hata("check-in", "önce ödeme yapmalısınız")
    override fun iptal(rez: Rezervasyon) = rez.durumDegistir(Iptal())
}

class Odendi : RezervasyonDurumu() {                    // ConcreteState
    override val ad = "Ödendi"
    override fun ode(rez: Rezervasyon) = hata("ödeme", "bu rezervasyon zaten ödendi")
    override fun checkIn(rez: Rezervasyon) = rez.durumDegistir(CheckInYapildi())
    override fun iptal(rez: Rezervasyon) {
        rez.iadeTutari = rez.odenecekTutar() * rez.bilet.iadeOrani()
        rez.durumDegistir(Iptal())
    }
}

class CheckInYapildi : RezervasyonDurumu() {            // ConcreteState
    override val ad = "Check-in yapıldı"
    override fun ode(rez: Rezervasyon) = hata("ödeme", "bu rezervasyon zaten ödendi")
    override fun checkIn(rez: Rezervasyon) = hata("check-in", "check-in zaten yapıldı")
    override fun iptal(rez: Rezervasyon) = hata("iptal", "check-in sonrası iptal edilemez")
}

class Iptal : RezervasyonDurumu() {                     // ConcreteState
    override val ad = "İptal"
    override fun ode(rez: Rezervasyon) = hata("ödeme", "rezervasyon iptal edilmiş")
    override fun checkIn(rez: Rezervasyon) = hata("check-in", "rezervasyon iptal edilmiş")
    override fun iptal(rez: Rezervasyon) = hata("iptal", "rezervasyon zaten iptal edilmiş")
}
