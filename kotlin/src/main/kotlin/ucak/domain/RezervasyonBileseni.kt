package ucak.domain

/*
 * Composite kalıbı: tek bir rezervasyon ile bir rezervasyon GRUBU (aile, kafile; gruplar da grup içerebilir)
 * aynı arayüzle işlenir: toplam tutar, ödeme, check-in, iptal, özet.
 *
 * Kalıp rolleri:
 *   Component -> RezervasyonBileseni (arayüz)
 *   Leaf      -> Rezervasyon (tek rezervasyon; Rezervasyon.kt)
 *   Composite -> RezervasyonGrubu (çocuklarını tutar, işlemi hepsine uygular)
 *   Client    -> RezervasyonServisi / UcakBiletiSistemi
 *
 * Grup işlemleri "ya hep ya hiç"tir: bir çocuk işlemi yapamazsa daha önce yapılanlar Command'ın geri alması
 * ile geri alınır.
 */
interface RezervasyonBileseni {                         // Component
    val ad: String
    fun toplamTutar(): Double
    fun ode()
    fun checkIn()
    fun iptal()

    /** Ağaç görünümü: her satır bir elemandır, alt elemanlar girintilidir. */
    fun ozet(girinti: String = ""): List<String>

    /** Bu elemanın altındaki tüm tekil rezervasyonlar (yapraklar). */
    fun yapraklar(): List<Rezervasyon>
}

class RezervasyonGrubu(override val ad: String) : RezervasyonBileseni {     // Composite
    private val cocuklar = mutableListOf<RezervasyonBileseni>()

    val cocukSayisi: Int get() = cocuklar.size

    fun ekle(cocuk: RezervasyonBileseni) {
        require(cocuk !== this) { "Bir grup kendini içeremez" }
        require(cocuk !is RezervasyonGrubu || !cocuk.icerir(this)) { "Döngüsel grup oluşturulamaz" }
        val mevcut = yapraklar()
        require(cocuk.yapraklar().none { y -> mevcut.any { it === y } }) { "Bu rezervasyon grupta zaten var" }
        cocuklar.add(cocuk)
    }

    fun cikar(cocuk: RezervasyonBileseni): Boolean = cocuklar.remove(cocuk)

    private fun icerir(hedef: RezervasyonBileseni): Boolean =
        cocuklar.any { it === hedef || (it is RezervasyonGrubu && it.icerir(hedef)) }

    override fun toplamTutar(): Double = cocuklar.sumOf { it.toplamTutar() }
    override fun yapraklar(): List<Rezervasyon> = cocuklar.flatMap { it.yapraklar() }

    override fun ozet(girinti: String): List<String> {
        val baslik = "$girinti[GRUP] $ad | ${yapraklar().size} rezervasyon | toplam ${para(toplamTutar())} TL"
        return listOf(baslik) + cocuklar.flatMap { it.ozet("$girinti  ") }
    }

    override fun ode() = topluIslem(::OdemeKomutu)
    override fun checkIn() = topluIslem(::CheckInKomutu)
    override fun iptal() = topluIslem(::IptalKomutu)

    private fun topluIslem(komutOlustur: (Rezervasyon) -> Komut) {
        val yapilanlar = mutableListOf<Komut>()
        try {
            for (yaprak in yapraklar()) {
                val komut = komutOlustur(yaprak)
                komut.calistir()
                yapilanlar.add(komut)
            }
        } catch (e: GecersizIslemHatasi) {
            yapilanlar.asReversed().forEach { it.geriAl() }
            throw GecersizIslemHatasi("Grup işlemi yapılamadı, önceki adımlar geri alındı: ${e.message}")
        }
    }
}
