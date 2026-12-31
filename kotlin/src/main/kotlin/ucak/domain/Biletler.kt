package ucak.domain

/*
 * Bilet hiyerarşisi (Decorator'ın Component tarafı) + Factory Method.
 *
 * Kalıp rolleri:
 *   Decorator:       Component = Bilet · ConcreteComponent = EkonomiBilet, BusinessBilet, PromosyonBilet
 *   Factory Method:  Product = Bilet · ConcreteProduct = EkonomiBilet, BusinessBilet, PromosyonBilet
 *                    Creator = BiletFabrikasi · ConcreteCreator = EkonomiFabrikasi, BusinessFabrikasi, PromosyonFabrikasi
 *   Visitor:         Element = Bilet (kabulEt) · ConcreteElement = EkonomiBilet, BusinessBilet, PromosyonBilet (bkz. Ziyaretciler.kt)
 */

/** Component (Decorator) ve Product (Factory Method). */
interface Bilet {
    fun aciklama(): String
    fun fiyat(): Double
    fun rota(): Rota
    fun iadeOrani(): Double

    /** Dekoratör zincirinin en içindeki gerçek bileti verir. */
    fun temelBilet(): TemelBilet

    /** Visitor: ziyaretçiyi kabul eder ve gerçek bilet türüne uygun ziyaretEt metodunu çağırır. */
    fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T
}

/** ConcreteComponent'lerin ortak tabanı. `sealed`: bilet türleri kapalı bir kümedir (derleyici `when`'i denetler). */
sealed class TemelBilet(
    val seferNo: String,
    private val bilgiRota: Rota,
    val tabanFiyat: Double,
) : Bilet {
    protected abstract val ad: String
    protected abstract val katsayi: Double
    protected abstract val iade: Double

    override fun aciklama(): String = ad
    override fun fiyat(): Double = tabanFiyat * katsayi
    override fun rota(): Rota = bilgiRota
    override fun iadeOrani(): Double = iade
    override fun temelBilet(): TemelBilet = this
    override fun toString(): String = biletMetni(this)
}

/** Arayüzlerde `toString` tanımlanamadığı için ortak biçim burada: hem TemelBilet hem EkstraDekorator kullanır. */
fun biletMetni(bilet: Bilet): String = "${bilet.aciklama()} (${bilet.rota().etiket}) ${para(bilet.fiyat())} TL"

class EkonomiBilet(seferNo: String, rota: Rota, tabanFiyat: Double) : TemelBilet(seferNo, rota, tabanFiyat) {
    override val ad = "Ekonomi"
    override val katsayi = 1.0
    override val iade = 0.8
    override fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T = ziyaretci.ziyaretEt(this)       // ConcreteElement
}

class BusinessBilet(seferNo: String, rota: Rota, tabanFiyat: Double) : TemelBilet(seferNo, rota, tabanFiyat) {
    override val ad = "Business"
    override val katsayi = 2.5
    override val iade = 1.0
    override fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T = ziyaretci.ziyaretEt(this)       // ConcreteElement
}

class PromosyonBilet(seferNo: String, rota: Rota, tabanFiyat: Double) : TemelBilet(seferNo, rota, tabanFiyat) {
    override val ad = "Promosyon"
    override val katsayi = 0.7
    override val iade = 0.0
    override fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T = ziyaretci.ziyaretEt(this)       // ConcreteElement
}

/** Creator: ortak satış akışı burada, değişen iki adım (satış kuralı + ürün) alt sınıflarda (şablon metot). */
abstract class BiletFabrikasi {
    /** Factory Method: hangi somut bileti üreteceğine alt sınıf karar verir. */
    protected abstract fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet

    /** Kanca (hook): bilet sınıfına özgü satış kuralı. Varsayılan: kısıt yok. */
    protected open fun satisKosuluKontrol(rota: Rota) {}

    fun biletSat(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet {
        require(tabanFiyat > 0) { "Taban fiyat sıfırdan büyük olmalı" }
        satisKosuluKontrol(rota)
        return biletUret(seferNo, rota, tabanFiyat)
    }
}

class EkonomiFabrikasi : BiletFabrikasi() {             // ConcreteCreator
    override fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet =
        EkonomiBilet(seferNo, rota, tabanFiyat)
}

class BusinessFabrikasi : BiletFabrikasi() {            // ConcreteCreator
    override fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet =
        BusinessBilet(seferNo, rota, tabanFiyat)
}

class PromosyonFabrikasi : BiletFabrikasi() {           // ConcreteCreator
    override fun satisKosuluKontrol(rota: Rota) {
        require(rota == Rota.YURTICI) { "Promosyon biletler yalnızca yurt içi seferlerde satılır" }
    }

    override fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet =
        PromosyonBilet(seferNo, rota, tabanFiyat)
}
