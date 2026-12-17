package ucak.domain

/*
 * Visitor kalıbının DİLE GÖMÜLÜ karşılığı (2/2): `sealed class` + `when` (tür eşleştirme).
 *
 * Klasik Visitor'da her Bilet sınıfına accept(), bir Visitor sınıfına visit*() metotları gerekirdi.
 * Burada `when`, sealed TemelBilet'in alt sınıflarını tek tek eşler; derleyici hiçbir türün unutulmadığını denetler.
 */
fun eBiletMetni(bilet: Bilet): String {
    val not = when (bilet.temelBilet()) {
        is BusinessBilet -> "Lounge erişimi dahil, ücretsiz değişiklik"
        is PromosyonBilet -> "Değişiklik ve iade yapılamaz"
        is EkonomiBilet -> "Değişiklik ücrete tabidir"
    }
    return "E-BİLET | ${bilet.aciklama()} | $not"
}
