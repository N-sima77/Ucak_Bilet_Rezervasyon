package ucak.presentation

import ucak.ai.GecersizModelCiktisi
import ucak.ai.LLMHatasi
import ucak.ai.OnayGerekli
import ucak.ai.RezervasyonAsistani
import ucak.domain.GecersizIslemHatasi
import ucak.domain.Yazici
import ucak.domain.para
import ucak.repository.KayitBulunamadi
import ucak.services.RezervasyonServisi
import java.util.Locale

private const val MENU = """
1) Seferleri listele      5) İptal
2) Rezervasyon yap        6) E-bilet göster
3) Ödeme yap              7) Rezervasyonlarım
4) Check-in               8) Asistanla rezervasyon (doğal dil)
0) Çıkış
"""

/**
 * Konsol menüsü (sunum katmanı). Girdi ve çıktı dışarıdan verilir; böylece menü testte otomatik sürülebilir.
 * `girdi` null dönerse (girdi akışı bitti) menüden çıkılır.
 */
class Konsol(
    private val servis: RezervasyonServisi,
    private val asistan: RezervasyonAsistani? = null,
    private val girdi: () -> String? = ::readLine,
    private val cikti: Yazici = ::println,
) {
    private fun sor(mesaj: String): String {
        cikti(mesaj)
        return girdi() ?: ""
    }

    fun calistir() {
        while (true) {
            cikti(MENU)
            val secim = (girdi() ?: break).trim()
            try {
                when (secim) {
                    "0" -> break
                    "1" -> seferleriListele()
                    "2" -> rezervasyonYap()
                    "3" -> servis.ode(sor("PNR: ").uppercase())
                    "4" -> servis.checkIn(sor("PNR: ").uppercase())
                    "5" -> servis.iptal(sor("PNR: ").uppercase())
                    "6" -> cikti(servis.eBilet(sor("PNR: ").uppercase()))
                    "7" -> servis.rezervasyonlar.listele().forEach {
                        cikti("${it.pnr} ${it.yolcu} | ${it.bilet} | ${it.durumAdi}")
                    }
                    "8" -> if (asistan == null) cikti("Yapay zekâ asistanı şu anda kapalı.") else asistanla(asistan)
                    else -> cikti("Geçersiz seçim: '$secim'. Lütfen 0 ile 8 arasında bir sayı girin.")
                }
            } catch (e: GecersizIslemHatasi) { cikti("HATA: ${e.message}")
            } catch (e: KayitBulunamadi) { cikti("HATA: ${e.message}")
            } catch (e: IllegalArgumentException) { cikti("HATA: ${e.message}")
            } catch (e: GecersizModelCiktisi) {
                cikti("Asistan isteğinizi anlayamadı. Lütfen gideceğiniz şehri (Ankara, Londra, İstanbul), bilet sınıfını " +
                    "ve varsa ekstra/indirim isteğinizi belirterek tekrar yazın. (Ayrıntı: ${e.message})")
            } catch (e: LLMHatasi) {
                cikti("Yapay zekâ servisine şu anda ulaşılamıyor: ${e.message}")
            } catch (e: OnayGerekli) {
                cikti("Rezervasyon yapılmadı: onay vermediniz.")
            }
        }
    }

    private fun seferleriListele() {
        for (s in servis.seferler.listele()) {
            cikti("${s.no}: ${s.kalkis} -> ${s.varis} (${s.rota.etiket}) ${para(s.tabanFiyat).substringBefore('.')} TL")
        }
    }

    private fun rezervasyonYap() {
        val yolcu = sor("Yolcu adı: ")
        val sefer = sor("Sefer no (örn. TK101; seferleri görmek için menüden 1'i seçin): ").trim().uppercase()
        val sinif = duzelt(sor("Sınıf (ekonomi / business / promosyon): "))
        val ekstra = sor("Ekstralar (bagaj, oncelik, yemek; virgülle ayırın, istemiyorsanız boş bırakın): ")
        val indirim = duzelt(sor("İndirim (yok / ogrenci / sadakat / kampanya): ")).ifEmpty { "yok" }
        val liste = ekstra.split(",").map { duzelt(it) }.filter { it.isNotEmpty() }
        val r = servis.rezervasyonYap(yolcu, sefer, sinif, liste, indirim)
        cikti("${r.pnr} oluşturuldu: ${r.bilet} | ödenecek: ${para(r.odenecekTutar())} TL")
    }

    /** Kullanıcı girdisini sadeleştirir: küçük harf ve Türkçe karakter düzeltme ("Öğrenci" -> "ogrenci"). */
    private fun duzelt(metin: String): String = metin.trim()
        .replace("İ", "i").replace("I", "ı").lowercase(Locale.ROOT)
        .replace('ö', 'o').replace('ğ', 'g').replace('ı', 'i').replace('ş', 's').replace('ç', 'c').replace('ü', 'u')

    private fun asistanla(asistan: RezervasyonAsistani) {
        val yolcu = sor("Yolcu adı: ")
        val metin = sor("Ne istiyorsunuz? (örn: Ankara'ya öğrenci indirimiyle bagajlı ekonomi bilet istiyorum): ")
        val istek = asistan.istekCikar(metin)
        cikti("Anladığım: ${asistan.ozet(istek)}")
        val onay = sor("Onaylıyor musunuz? (e/h): ").trim().lowercase() == "e"
        val r = asistan.rezervasyonYap(yolcu, istek, onayladi = onay)
        cikti("${r.pnr} oluşturuldu: ${r.bilet} | ödenecek: ${para(r.odenecekTutar())} TL")
    }
}
