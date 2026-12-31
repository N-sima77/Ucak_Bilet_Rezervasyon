package ucak.domain

/**
 * Rezervasyon birden çok kalıpta rol alır; her rolün tipi ayrıdır:
 *   State      -> Context (RezervasyonDurumu'na devreder)
 *   Observer   -> ConcreteSubject (TemelKonu'dan türer)
 *   Strategy   -> Context (IndirimStratejisi'ne devreder)
 *   Composite  -> Leaf (RezervasyonBileseni)
 *   Command    -> Receiver (Komutlar.kt)
 *   Singleton  -> PnrUretici'nin istemcisi
 */
class Rezervasyon(
    val yolcu: String,
    val bilet: Bilet,
    indirimKodu: String = "yok",
) : TemelKonu(), RezervasyonBileseni {
    val pnr: String
    var iadeTutari: Double = 0.0
    var indirimKodu: String = indirimKodu
        private set
    var durum: RezervasyonDurumu = Opsiyonlu()
        private set

    init {
        require(indirimKodu in INDIRIMLER) { "Bilinmeyen indirim: $indirimKodu. Geçerli indirimler: ${INDIRIMLER.keys.joinToString(", ")}" }
        pnr = PnrUretici.ornegiAl().yeniPnr()                   // Singleton: benzersiz PNR
    }

    val durumAdi: String get() = durum.ad
    override val ad: String get() = "$pnr ($yolcu)"

    fun durumDegistir(yeni: RezervasyonDurumu) {
        val eski = durum.ad
        durum = yeni
        bildir(RezervasyonOlayi(pnr, eski, yeni.ad))           // Observer tetiklenir
    }

    /** Strategy: tutar hesabı seçili indirim stratejisine devredilir. */
    fun odenecekTutar(): Double = INDIRIMLER.getValue(indirimKodu).uygula(bilet.fiyat())

    /** Strategy'nin çalışma zamanında değiştirilmesi; yalnızca ödemeden önce yapılabilir. */
    fun indirimDegistir(yeniKod: String) {
        require(yeniKod in INDIRIMLER) { "Bilinmeyen indirim: $yeniKod. Geçerli indirimler: ${INDIRIMLER.keys.joinToString(", ")}" }
        if (durum !is Opsiyonlu) {
            throw GecersizIslemHatasi("Rezervasyon '${durum.ad}' durumunda olduğu için indirim değiştirilemez (yalnızca ödemeden önce değiştirilebilir)")
        }
        indirimKodu = yeniKod
    }

    // Composite: Leaf
    override fun toplamTutar(): Double = odenecekTutar()
    override fun yapraklar(): List<Rezervasyon> = listOf(this)
    override fun ozet(girinti: String): List<String> = listOf("$girinti$pnr ($yolcu) | $bilet | $durumAdi")

    // İşlemler durum nesnesine devredilir (State)
    override fun ode() = durum.ode(this)
    override fun checkIn() = durum.checkIn(this)
    override fun iptal() = durum.iptal(this)
}
