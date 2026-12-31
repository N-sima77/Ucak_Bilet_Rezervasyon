package ucak.domain

/** Visitor kalıbının Client rolü: iki farklı ziyaretçiyi aynı bilete uygular (bkz. Ziyaretciler.kt). */
fun eBiletMetni(bilet: Bilet): String {
    val not = bilet.kabulEt(EBiletNotuZiyaretcisi())
    val bagaj = bilet.kabulEt(UcretsizBagajZiyaretcisi())
    return "E-BİLET | ${bilet.aciklama()} | $not | Ücretsiz bagaj: $bagaj kg"
}
