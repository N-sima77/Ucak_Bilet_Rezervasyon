package ucak

import ucak.ai.GeminiAdapter
import ucak.ai.LogLLM
import ucak.ai.OnbellekliLLM
import ucak.ai.SahteLLM
import ucak.ai.TekrarDeneyenLLM
import ucak.ai.RezervasyonAsistani
import ucak.ai.asistanOlustur
import ucak.ai.yapayZekaSimulasyonu
import ucak.presentation.Konsol
import ucak.services.RezervasyonServisi
import ucak.services.UcakBiletiSistemi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private fun sessizServis() = servisOlustur({}, {}, {})

private fun menu(servis: RezervasyonServisi, girdiler: List<String>, asistan: RezervasyonAsistani? = null): String {
    val kuyruk = ArrayDeque(girdiler)
    val cikti = StringBuilder()
    Konsol(UcakBiletiSistemi(servis, asistan), girdi = { kuyruk.removeFirstOrNull() }, cikti = { cikti.appendLine(it) }).calistir()
    return cikti.toString()
}

class KonsolMenusuTest {
    private val servis = sessizServis()

    @Test fun seferleriListeler() {
        val cikti = menu(servis, listOf("1", "0"))
        assertTrue("TK101" in cikti)
        assertTrue("Londra" in cikti)
    }

    @Test fun rezervasyonYapOdeCheckInVeEBilet() {
        var cikti = menu(servis, listOf("2", "Ayşe", "tk101", "ekonomi", "bagaj,oncelik", "ogrenci", "0"))
        assertTrue("oluşturuldu" in cikti)
        val pnr = servis.rezervasyonlar.listele().last().pnr
        cikti = menu(servis, listOf("3", pnr, "4", pnr, "6", pnr, "7", "0"))
        assertTrue("Check-in yapıldı" in cikti)
        assertTrue("E-BİLET" in cikti)
    }

    @Test fun hataMesajiGosterirAmaCokmez() {
        assertTrue("HATA" in menu(servis, listOf("3", "PNR9999", "0")))
    }

    @Test fun gecersizIslemHatasi() {
        menu(servis, listOf("2", "Ali", "TK101", "ekonomi", "", "", "0"))
        val pnr = servis.rezervasyonlar.listele().last().pnr
        assertTrue("HATA" in menu(servis, listOf("4", pnr, "0")))              // ödemeden check-in
    }

    @Test fun asistanlaRezervasyonOnayli() {
        val asistan = asistanOlustur(servis, SahteLLM(), yazici = {})
        val cikti = menu(servis, listOf("8", "Ayşe", "Ankara'ya öğrenci indirimiyle bagajlı ekonomi bilet", "e", "0"), asistan)
        assertTrue("Anladığım" in cikti)
        assertTrue("oluşturuldu" in cikti)
        assertEquals(1, servis.rezervasyonlar.listele().size)
    }

    @Test fun asistanlaRezervasyonOnaysizYapilmaz() {
        val asistan = asistanOlustur(servis, SahteLLM(), yazici = {})
        val cikti = menu(servis, listOf("8", "Ayşe", "Londra için business bilet", "h", "0"), asistan)
        assertTrue("Rezervasyon yapılmadı" in cikti)
        assertTrue(servis.rezervasyonlar.listele().isEmpty())
    }

    @Test fun asistanKapaliysaUyarir() {
        assertTrue("asistanı şu anda kapalı" in menu(servis, listOf("8", "0"), null))
    }

    @Test fun gecersizMenuSecimiAciklayiciMesajVerir() {
        val cikti = menu(servis, listOf("ai-demo", "99", "", "0"))
        assertEquals(3, Regex("Geçersiz seçim").findAll(cikti).count())
        assertTrue("0 ile 12 arasında" in cikti)
    }

    @Test fun turkceKarakterVeBuyukHarfDuzeltilir() {
        menu(servis, listOf("2", "Ayşe", "tk101", "  Business ", "Yemek", "Öğrenci", "0"))
        val r = servis.rezervasyonlar.listele().single()
        assertEquals("ogrenci", r.indirimKodu)
        assertTrue("Business" in r.bilet.aciklama())
    }

    @Test fun hataMesajlariGecerliSecenekleriGosterir() {
        assertTrue("TK101, TK102, TK202" in menu(servis, listOf("2", "Ali", "2", "ekonomi", "", "", "0")))
        assertTrue("ekonomi, business, promosyon" in menu(servis, listOf("2", "Ali", "TK101", "vip", "", "", "0")))
        assertTrue("bagaj, oncelik, yemek" in menu(servis, listOf("2", "Ali", "TK101", "ekonomi", "valiz", "", "0")))
        assertTrue("yok, ogrenci, sadakat, kampanya" in menu(servis, listOf("2", "Ali", "TK101", "ekonomi", "", "bedava", "0")))
    }

    @Test fun asistanAnlayamazsaKullaniciyaYolGosterir() {
        val asistan = asistanOlustur(servis, SahteLLM(bozukCikti = true), yazici = {})
        val cikti = menu(servis, listOf("8", "Ali", "bir şeyler istiyorum", "0"), asistan)
        assertTrue("Asistan isteğinizi anlayamadı" in cikti)
        assertTrue("SahteLLM" !in cikti && "Model" !in cikti.substringBefore("Ayrıntı"))
    }

    @Test fun onaysizRezervasyonDaAciklayiciMesajVerir() {
        val asistan = asistanOlustur(servis, SahteLLM(), yazici = {})
        assertTrue("onay vermediniz" in menu(servis, listOf("8", "Ali", "Londra business bilet", "h", "0"), asistan))
    }

    @Test fun girdiBitinceMenudenCikar() {
        assertTrue("Çıkış" in menu(servis, emptyList()))
    }
}

class DemolarTest {
    @Test fun anaDemoStateHatasiniGosterir() {
        val cikti = StringBuilder()
        val servis = servisOlustur({ cikti.appendLine(it) }, { cikti.appendLine(it) }, {})
        anaDemo(servis) { cikti.appendLine(it) }
        assertTrue("[E-POSTA]" in cikti)
        assertTrue("Rezervasyon 'İptal' durumunda olduğu için check-in yapılamaz" in cikti)
    }

    @Test fun yapayZekaSimulasyonuGuvenilmezCiktilariReddeder() {
        val cikti = StringBuilder()
        yapayZekaSimulasyonu(sessizServis(), cikti = { cikti.appendLine(it) }, gunluk = {})
        assertEquals(3, Regex("reddedildi").findAll(cikti).count())
        assertTrue("Model çağrı sayısı: 1" in cikti)
        assertTrue("Kullanıcı onaylamadan rezervasyon yapılamaz" in cikti)
    }
}

class AsistanYapilandirmasiTest {
    private fun icModel(a: RezervasyonAsistani) =
        ((assertIs<LogLLM>(a.llm).sarilan.let { assertIs<OnbellekliLLM>(it) }).sarilan.let { assertIs<TekrarDeneyenLLM>(it) }).sarilan

    @Test fun anahtarYoksaSahteModelKullanilir() {
        assertIs<SahteLLM>(icModel(asistanOlustur(sessizServis(), ortam = { null }, yazici = {})))
    }

    @Test fun anahtarVarsaGeminiAdapterKullanilir() {
        val ortam = { ad: String -> if (ad == "GEMINI_API_KEY") "deneme-anahtari" else null }
        assertIs<GeminiAdapter>(icModel(asistanOlustur(sessizServis(), ortam = ortam, yazici = {})))
    }
}
