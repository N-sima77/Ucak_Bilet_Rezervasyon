package ucak.domain

/** State'te Context, Observer'da ConcreteSubject, Strategy'de Context rolünü üstlenir. */
class Rezervasyon(
    val yolcu: String,
    val bilet: Bilet,
    val indirimKodu: String = "yok",
) : TemelKonu() {
    val pnr: String
    var iadeTutari: Double = 0.0
    var durum: RezervasyonDurumu = Opsiyonlu()
        private set

    init {
        require(indirimKodu in INDIRIMLER) { "Bilinmeyen indirim: $indirimKodu. Geçerli indirimler: ${INDIRIMLER.keys.joinToString(", ")}" }
        pnr = PnrUretici.ornegiAl().yeniPnr()                   // Singleton: benzersiz PNR
    }

    val durumAdi: String get() = durum.ad

    fun durumDegistir(yeni: RezervasyonDurumu) {
        val eski = durum.ad
        durum = yeni
        bildir(RezervasyonOlayi(pnr, eski, yeni.ad))           // Observer tetiklenir
    }

    fun odenecekTutar(): Double = INDIRIMLER.getValue(indirimKodu).invoke(bilet.fiyat())   // Strategy

    // İşlemler durum nesnesine devredilir
    fun ode() = durum.ode(this)
    fun checkIn() = durum.checkIn(this)
    fun iptal() = durum.iptal(this)

}
