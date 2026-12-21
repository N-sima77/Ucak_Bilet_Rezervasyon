package ucak.domain

import java.util.concurrent.atomic.AtomicInteger

/*
 * Singleton kalıbı (klasik gerçekleştirme).
 *
 * Sorun: PNR numaraları uygulama genelinde BENZERSİZ olmalıdır. Birden çok üretici nesnesi olsaydı her biri
 * PNR0001'den başlar ve çakışan numaralar çıkardı; tek bir merkezi üretici gerekir.
 *
 * Kotlin'in `object` bildirimi ve `by lazy` kısayolları BİLEREK kullanılmadı: onlar Singleton'ın dile gömülü
 * karşılığı olurdu (dile gömülü karşılık sayısı ikiyle sınırlıdır: Strategy ve Visitor). Kalıp burada elle yazıldı:
 * özel kurucu + tek erişim noktası + çift kontrollü kilitleme. (`companion object` yalnızca Kotlin'de `static`
 * üyenin karşılığıdır; örneğin yaratılmasını ve tekliğini yöneten mantık aşağıda açıkça yazılıdır.)
 *
 *   Singleton -> PnrUretici
 */
class PnrUretici private constructor() {
    private val sayac = AtomicInteger(0)

    /** Her çağrıda yeni ve benzersiz bir PNR döndürür (çok iş parçacıklı kullanıma uygundur). */
    fun yeniPnr(): String = "PNR" + sayac.incrementAndGet().toString().padStart(4, '0')

    companion object {
        @Volatile
        private var ornek: PnrUretici? = null

        /** Tek örneğe erişim noktası: örnek ilk çağrıda yaratılır, sonra hep aynısı döner. */
        fun ornegiAl(): PnrUretici =
            ornek ?: synchronized(this) {
                ornek ?: PnrUretici().also { ornek = it }
            }
    }
}
