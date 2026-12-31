package ucak.domain

/*
 * Visitor kalıbı: bilet türüne göre değişen işlemler (e-bilet notu, ücretsiz bagaj hakkı) bilet sınıflarına
 * dokunmadan ayrı sınıflarda yazılır. Yeni bir işlem = yeni bir ziyaretçi sınıfı.
 *
 * Kalıp rolleri:
 *   Visitor         -> BiletZiyaretcisi<T> (her somut bilet türü için bir ziyaretEt)
 *   ConcreteVisitor -> EBiletNotuZiyaretcisi, UcretsizBagajZiyaretcisi
 *   Element         -> Bilet (kabulEt)
 *   ConcreteElement -> EkonomiBilet, BusinessBilet, PromosyonBilet (kabulEt -> ziyaretci.ziyaretEt(this))
 *   Client          -> eBiletMetni (EBilet.kt)
 *
 * Not: Dekoratörler kabulEt'i sarmaladıkları bilete açıkça devreder; ziyaretçi her zaman gerçek bilet türünü görür.
 */
interface BiletZiyaretcisi<T> {                         // Visitor
    fun ziyaretEt(bilet: EkonomiBilet): T
    fun ziyaretEt(bilet: BusinessBilet): T
    fun ziyaretEt(bilet: PromosyonBilet): T
}

class EBiletNotuZiyaretcisi : BiletZiyaretcisi<String> {        // ConcreteVisitor
    override fun ziyaretEt(bilet: EkonomiBilet): String = "Değişiklik ücrete tabidir"
    override fun ziyaretEt(bilet: BusinessBilet): String = "Lounge erişimi dahil, ücretsiz değişiklik"
    override fun ziyaretEt(bilet: PromosyonBilet): String = "Değişiklik ve iade yapılamaz"
}

class UcretsizBagajZiyaretcisi : BiletZiyaretcisi<Int> {        // ConcreteVisitor (kg)
    override fun ziyaretEt(bilet: EkonomiBilet): Int = 15
    override fun ziyaretEt(bilet: BusinessBilet): Int = 30
    override fun ziyaretEt(bilet: PromosyonBilet): Int = 7
}
