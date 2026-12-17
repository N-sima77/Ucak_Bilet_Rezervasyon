package ucak.domain

/*
 * Strategy kalıbının DİLE GÖMÜLÜ karşılığı (1/2).
 *
 * Klasik Strategy'de IndirimStrategy arayüzü + OgrenciIndirimi, SadakatIndirimi... sınıfları gerekirdi.
 * Kotlin'de fonksiyonlar birinci sınıf olduğu için strateji = (tutar) -> tutar şeklinde bir fonksiyon tipidir.
 *   Strategy         -> IndirimStratejisi (fonksiyon tipi)
 *   ConcreteStrategy -> aşağıdaki lambda'lar
 *   Context          -> Rezervasyon.odenecekTutar()
 */
typealias IndirimStratejisi = (Double) -> Double

val INDIRIMLER: MutableMap<String, IndirimStratejisi> = mutableMapOf(
    "yok" to { f -> f },
    "ogrenci" to { f -> f * 0.85 },
    "sadakat" to { f -> f * 0.90 },
    "kampanya" to { f -> maxOf(f - 200, 0.0) },
)
