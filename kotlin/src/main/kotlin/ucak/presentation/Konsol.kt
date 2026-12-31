package ucak.presentation

import ucak.ai.GecersizModelCiktisi
import ucak.ai.LLMHatasi
import ucak.ai.OnayGerekli
import ucak.domain.GecersizIslemHatasi
import ucak.domain.GeriAlinacakIslemYok
import ucak.domain.Yazici
import ucak.domain.para
import ucak.repository.KayitBulunamadi
import ucak.services.AsistanKapali
import ucak.services.UcakBiletiSistemi
import java.util.Locale

private const val MENU = """
 1) Seferleri listele      7) Rezervasyonlarım
 2) Rezervasyon yap        8) Asistanla rezervasyon (doğal dil)
 3) Ödeme yap              9) Son işlemi geri al
 4) Check-in              10) Grup oluştur
 5) İptal                 11) Grup işlemi (öde / check-in / iptal)
 6) E-bilet göster        12) Grupları listele
 0) Çıkış
"""

/**
 * Konsol menüsü (sunum katmanı) ve Facade'in istemcisi: yalnızca UcakBiletiSistemi'ni tanır; servisleri, asistanı,
 * fabrikaları veya depoları bilmez. Girdi ve çıktı dışarıdan verilir; böylece menü testte otomatik sürülebilir.
 * `girdi` null dönerse (girdi akışı bitti) menüden çıkılır.
 */
class Konsol(
    private val sistem: UcakBiletiSistemi,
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
                    "3" -> sistem.ode(sor("PNR: ").uppercase())
                    "4" -> sistem.checkIn(sor("PNR: ").uppercase())
                    "5" -> sistem.iptal(sor("PNR: ").uppercase())
                    "6" -> cikti(sistem.eBilet(sor("PNR: ").uppercase()))
                    "7" -> sistem.rezervasyonlariListele().forEach {
                        cikti("${it.pnr} ${it.yolcu} | ${it.bilet} | ${it.durumAdi}")
                    }
                    "8" -> if (!sistem.yapayZekaAcik) cikti("Yapay zekâ asistanı şu anda kapalı.") else asistanla()
                    "9" -> cikti("Geri alındı: ${sistem.sonIslemiGeriAl()}")
                    "10" -> grupOlustur()
                    "11" -> grupIslemi()
                    "12" -> gruplariListele()
                    else -> cikti("Geçersiz seçim: '$secim'. Lütfen 0 ile 12 arasında bir sayı girin.")
                }
            } catch (e: GecersizIslemHatasi) { cikti("HATA: ${e.message}")
            } catch (e: KayitBulunamadi) { cikti("HATA: ${e.message}")
            } catch (e: GeriAlinacakIslemYok) { cikti("Geri alınacak bir işlem yok.")
            } catch (e: IllegalArgumentException) { cikti("HATA: ${e.message}")
            } catch (e: GecersizModelCiktisi) {
                cikti("Asistan isteğinizi anlayamadı. Lütfen gideceğiniz şehri (Ankara, Londra, İstanbul), bilet sınıfını " +
                        "ve varsa ekstra/indirim isteğinizi belirterek tekrar yazın. (Ayrıntı: ${e.message})")
            } catch (e: LLMHatasi) {
                cikti("Yapay zekâ servisine şu anda ulaşılamıyor: ${e.message}")
            } catch (e: OnayGerekli) {
                cikti("Rezervasyon yapılmadı: onay vermediniz.")
            } catch (e: AsistanKapali) {
                cikti("Yapay zekâ asistanı şu anda kapalı.")
            }
        }
    }

    private fun seferleriListele() {
        for (s in sistem.seferleriListele()) {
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
        val r = sistem.rezervasyonYap(yolcu, sefer, sinif, liste, indirim)
        cikti("${r.pnr} oluşturuldu: ${r.bilet} | ödenecek: ${para(r.odenecekTutar())} TL")
    }

    /** Kullanıcı girdisini sadeleştirir: küçük harf ve Türkçe karakter düzeltme ("Öğrenci" -> "ogrenci"). */
    private fun duzelt(metin: String): String = metin.trim()
        .replace("İ", "i").replace("I", "ı").lowercase(Locale.ROOT)
        .replace('ö', 'o').replace('ğ', 'g').replace('ı', 'i').replace('ş', 's').replace('ç', 'c').replace('ü', 'u')

    private fun asistanla() {
        val yolcu = sor("Yolcu adı: ")
        val metin = sor("Ne istiyorsunuz? (örn: Ankara'ya öğrenci indirimiyle bagajlı ekonomi bilet istiyorum): ")
        val r = sistem.asistanlaRezervasyon(yolcu, metin) { ozet ->     // Facade: üç alt sistem çağrısı tek çağrıda
            cikti("Anladığım: $ozet")
            sor("Onaylıyor musunuz? (e/h): ").trim().lowercase() == "e"
        }
        cikti("${r.pnr} oluşturuldu: ${r.bilet} | ödenecek: ${para(r.odenecekTutar())} TL")
    }

    private fun grupOlustur() {
        val ad = sor("Grup adı: ").trim()
        val pnrler = sor("Gruba eklenecek PNR'ler (virgülle ayırın): ").split(",").map { it.trim().uppercase() }.filter { it.isNotEmpty() }
        val grup = sistem.grupOlustur(ad, pnrler)
        cikti("Grup oluşturuldu: ${grup.ad} (${grup.yapraklar().size} rezervasyon, toplam ${para(grup.toplamTutar())} TL)")
    }

    private fun grupIslemi() {
        val ad = sor("Grup adı: ").trim()
        when (val islem = duzelt(sor("İşlem (ode / checkin / iptal): "))) {
            "ode" -> sistem.grupOde(ad)
            "checkin", "check-in" -> sistem.grupCheckIn(ad)
            "iptal" -> sistem.grupIptal(ad)
            else -> throw IllegalArgumentException("Bilinmeyen grup işlemi: $islem. Geçerli işlemler: ode, checkin, iptal")
        }
        sistem.grup(ad).ozet().forEach(cikti)
    }

    private fun gruplariListele() {
        val gruplar = sistem.gruplariListele()
        if (gruplar.isEmpty()) cikti("Kayıtlı grup yok.") else gruplar.forEach { g -> g.ozet().forEach(cikti) }
    }
}
