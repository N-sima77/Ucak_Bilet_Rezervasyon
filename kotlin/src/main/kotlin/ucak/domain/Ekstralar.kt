package ucak.domain

/*
 * Decorator kalıbı (GoF) — Starbuzz'daki CondimentDecorator'ın karşılığı.
 *
 * NOT: Kotlin'in `by` (sınıf delegasyonu) kısayolu BİLEREK kullanılmadı: o, Decorator'ın dile gömülü
 * karşılığı olurdu ve rolü gizlerdi. Devretme (delegation) her metotta açıkça yazılır.
 *
 * Kalıp rolleri:
 *   Component         -> Bilet
 *   Decorator         -> EkstraDekorator (Bilet'i uygular VE içinde bir Bilet tutar)
 *   ConcreteDecorator -> EkBagaj, OncelikliBinis, SicakYemek
 */
abstract class EkstraDekorator(val sarilan: Bilet) : Bilet {
    protected abstract val ad: String
    protected abstract val fiyatlar: Map<Rota, Double>

    override fun aciklama(): String = "${sarilan.aciklama()} + $ad"
    override fun fiyat(): Double = sarilan.fiyat() + fiyatlar.getValue(rota())
    override fun rota(): Rota = sarilan.rota()               // delege
    override fun iadeOrani(): Double = sarilan.iadeOrani()   // delege
    override fun temelBilet(): TemelBilet = sarilan.temelBilet()  // delege
    override fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T = sarilan.kabulEt(ziyaretci)   // delege (Visitor)
    override fun toString(): String = biletMetni(this)
}

class EkBagaj(bilet: Bilet) : EkstraDekorator(bilet) {          // ConcreteDecorator
    override val ad = "Ek Bagaj"
    override val fiyatlar = mapOf(Rota.YURTICI to 300.0, Rota.YURTDISI to 600.0)
}

class OncelikliBinis(bilet: Bilet) : EkstraDekorator(bilet) {   // ConcreteDecorator
    override val ad = "Öncelikli Biniş"
    override val fiyatlar = mapOf(Rota.YURTICI to 150.0, Rota.YURTDISI to 250.0)
}

class SicakYemek(bilet: Bilet) : EkstraDekorator(bilet) {       // ConcreteDecorator
    override val ad = "Sıcak Yemek"
    override val fiyatlar = mapOf(Rota.YURTICI to 120.0, Rota.YURTDISI to 200.0)
}
