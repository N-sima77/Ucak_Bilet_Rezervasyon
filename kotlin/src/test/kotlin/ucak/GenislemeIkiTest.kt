package ucak

import ucak.ai.OnayGerekli
import ucak.ai.RezervasyonAsistani
import ucak.ai.SahteLLM
import ucak.ai.asistanOlustur
import ucak.domain.*
import ucak.presentation.Konsol
import ucak.repository.KayitBulunamadi
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu
import ucak.services.AsistanKapali
import ucak.services.RezervasyonServisi
import ucak.services.UcakBiletiSistemi
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

private fun servisKur() = RezervasyonServisi(RezervasyonDeposu(), SeferDeposu())

private fun sistemKur(asistanAcik: Boolean = true): UcakBiletiSistemi {
    val servis = servisKur()
    return UcakBiletiSistemi(servis, if (asistanAcik) asistanOlustur(servis, SahteLLM(), yazici = {}) else null)
}

private fun menu(sistem: UcakBiletiSistemi, girdiler: List<String>): String {
    val kuyruk = ArrayDeque(girdiler)
    val cikti = StringBuilder()
    Konsol(sistem, girdi = { kuyruk.removeFirstOrNull() }, cikti = { cikti.appendLine(it) }).calistir()
    return cikti.toString()
}

// ============================================================ FACADE
class FacadeTest {
    private val sistem = sistemKur()

    @Test fun rezervasyonOdemeVeGeriAlmaTekGirisNoktasindanYapilir() {
        val r = sistem.rezervasyonYap("Ayşe", "TK101", "ekonomi", listOf("bagaj"), "ogrenci")
        sistem.ode(r.pnr)
        assertEquals("Ödendi", r.durumAdi)
        assertTrue("E-BİLET" in sistem.eBilet(r.pnr))
        assertEquals(listOf("Ödeme (${r.pnr})"), sistem.islemGecmisi())
        sistem.sonIslemiGeriAl()
        assertEquals("Opsiyonlu", r.durumAdi)
    }

    @Test fun asistanlaRezervasyonTekCagridaYapilir() {
        var gorulenOzet = ""
        val r = sistem.asistanlaRezervasyon("Ayşe", "Ankara'ya öğrenci indirimiyle bagajlı ekonomi bilet") { ozet ->
            gorulenOzet = ozet
            true
        }
        assertTrue("TK101" in gorulenOzet)
        assertEquals("ogrenci", r.indirimKodu)
        assertEquals(1, sistem.rezervasyonlariListele().size)
    }

    @Test fun onayVerilmezseRezervasyonYapilmaz() {
        assertFailsWith<OnayGerekli> { sistem.asistanlaRezervasyon("Ayşe", "Londra için business bilet") { false } }
        assertTrue(sistem.rezervasyonlariListele().isEmpty())
    }

    @Test fun asistanKapaliysaAciklayiciHataVerir() {
        val kapali = sistemKur(asistanAcik = false)
        assertFalse(kapali.yapayZekaAcik)
        assertFailsWith<AsistanKapali> { kapali.asistanlaRezervasyon("Ali", "Ankara bilet") { true } }
    }

    @Test fun asistanOlmadanDaRezervasyonAltSistemiCalisir() {
        val kapali = sistemKur(asistanAcik = false)
        val r = kapali.rezervasyonYap("Ali", "TK101", "ekonomi")
        kapali.ode(r.pnr)
        assertEquals("Ödendi", r.durumAdi)
    }

    @Test fun grupIslemleriDeFacadeUzerindenYapilir() {
        val a = sistem.rezervasyonYap("Ali", "TK101", "ekonomi")
        val b = sistem.rezervasyonYap("Veli", "TK101", "ekonomi")
        sistem.grupOlustur("Aile", listOf(a.pnr, b.pnr))
        sistem.grupOde("Aile")
        assertEquals(listOf("Ödendi", "Ödendi"), sistem.grup("Aile").yapraklar().map { it.durumAdi })
        assertEquals(1, sistem.gruplariListele().size)
    }
}

class FacadeYapisiTest {
    @Test fun konsolAltSistemleriTanimazYalnizcaFacadeiTanir() {
        val tipler = Konsol::class.java.constructors.flatMap { it.parameterTypes.toList() }
        assertTrue(UcakBiletiSistemi::class.java in tipler)
        assertFalse(RezervasyonServisi::class.java in tipler)
        assertFalse(RezervasyonAsistani::class.java in tipler)
    }

    @Test fun facadeYalnizcaIkiAltSistemiTutarIsKuraliIcermez() {
        val alanTipleri = UcakBiletiSistemi::class.java.declaredFields.map { it.type }.toSet()
        assertEquals(setOf(RezervasyonServisi::class.java, RezervasyonAsistani::class.java), alanTipleri)
    }
}

// ============================================================ COMPOSITE
class CompositeTest {
    private val servis = servisKur()
    private fun yeni(yolcu: String, ekstra: List<String> = emptyList()) = servis.rezervasyonYap(yolcu, "TK101", "ekonomi", ekstra)

    @Test fun grupToplamTutariCocuklarinToplamidir() {
        val a = yeni("Ali"); val b = yeni("Veli", listOf("bagaj"))
        assertEquals(1800.0 + 2100.0, servis.grupOlustur("G", listOf(a.pnr, b.pnr)).toplamTutar(), 1e-9)
    }

    @Test fun grupTekRezervasyonGibiOdenir() {
        val a = yeni("Ali"); val b = yeni("Veli")
        servis.grupOlustur("G", listOf(a.pnr, b.pnr))
        servis.grupOde("G")
        assertEquals("Ödendi", a.durumAdi)
        assertEquals("Ödendi", b.durumAdi)
    }

    @Test fun biriYapamazsaGrupIslemiTamamenGeriAlinir() {
        val a = yeni("Ali"); val b = yeni("Veli")
        servis.ode(a.pnr)                                              // yalnızca biri ödenmiş
        servis.grupOlustur("G", listOf(a.pnr, b.pnr))
        val hata = assertFailsWith<GecersizIslemHatasi> { servis.grupCheckIn("G") }
        assertTrue("geri alındı" in hata.message!!)
        assertEquals("Ödendi", a.durumAdi)                             // a'nın check-in'i geri alındı
        assertEquals("Opsiyonlu", b.durumAdi)
    }

    @Test fun grupIptaliIadeyiHesaplar() {
        val a = yeni("Ali"); val b = yeni("Veli")
        servis.grupOlustur("G", listOf(a.pnr, b.pnr))
        servis.grupOde("G"); servis.grupIptal("G")
        assertEquals(listOf("İptal", "İptal"), listOf(a.durumAdi, b.durumAdi))
        assertTrue(a.iadeTutari > 0 && b.iadeTutari > 0)
    }

    @Test fun gruplarIcIceOlabilir() {
        val a = yeni("Ali"); val b = yeni("Veli", listOf("bagaj")); val c = yeni("Can")
        servis.grupOlustur("A", listOf(a.pnr, b.pnr))
        val ust = servis.grupOlustur("B", listOf(c.pnr), altGruplar = listOf("A"))
        assertEquals(3, ust.yapraklar().size)
        assertEquals(1800.0 + 2100.0 + 1800.0, ust.toplamTutar(), 1e-9)
        val satirlar = ust.ozet()
        assertTrue(satirlar[0].startsWith("[GRUP] B"))
        assertTrue(satirlar.any { it.startsWith("  [GRUP] A") })
        assertTrue(satirlar.any { it.startsWith("    PNR") })
    }

    @Test fun ayniRezervasyonGrubaIkiKezEklenemez() {
        val a = yeni("Ali")
        assertFailsWith<IllegalArgumentException> { servis.grupOlustur("G", listOf(a.pnr, a.pnr)) }
    }

    @Test fun grupKendiniVeyaUstunuIceremez() {
        val g1 = RezervasyonGrubu("g1"); val g2 = RezervasyonGrubu("g2")
        assertFailsWith<IllegalArgumentException> { g1.ekle(g1) }
        g1.ekle(g2)
        assertFailsWith<IllegalArgumentException> { g2.ekle(g1) }       // döngü
    }

    @Test fun cocukGruptanCikarilabilir() {
        val g = RezervasyonGrubu("g"); val a = Rezervasyon("Ali", eskiBilet())
        g.ekle(a)
        assertTrue(g.cikar(a))
        assertEquals(0, g.cocukSayisi)
    }

    @Test fun istemciTekRezervasyonaVeGrubaAyniArayuzdenBakar() {
        fun toplam(b: RezervasyonBileseni) = b.toplamTutar()
        val a = yeni("Ali"); val b = yeni("Veli")
        val grup = servis.grupOlustur("G", listOf(a.pnr, b.pnr))
        assertEquals(a.odenecekTutar(), toplam(a), 1e-9)
        assertEquals(a.odenecekTutar() + b.odenecekTutar(), toplam(grup), 1e-9)
    }

    @Test fun grupOlusturmaGirdileriniDogrular() {
        val a = yeni("Ali")
        assertFailsWith<IllegalArgumentException> { servis.grupOlustur("  ", listOf(a.pnr)) }
        assertFailsWith<IllegalArgumentException> { servis.grupOlustur("G", emptyList()) }
        assertFailsWith<KayitBulunamadi> { servis.grupOlustur("G", listOf("PNR9999")) }
        servis.grupOlustur("G", listOf(a.pnr))
        assertFailsWith<IllegalArgumentException> { servis.grupOlustur("G", listOf(a.pnr)) }      // aynı ad
        assertFailsWith<KayitBulunamadi> { servis.grupOlustur("H", emptyList(), listOf("YOK")) }
    }
}

class CompositeYapisiTest {
    @Test fun componentArayuzdurLeafVeCompositeUygular() {
        assertTrue(RezervasyonBileseni::class.java.isInterface)
        assertTrue(RezervasyonBileseni::class.java.isAssignableFrom(Rezervasyon::class.java))      // Leaf
        assertTrue(RezervasyonBileseni::class.java.isAssignableFrom(RezervasyonGrubu::class.java)) // Composite
    }

    @Test fun compositeKendiTipindenOlmayanSomutSinifaBagimliDegil() {
        val karisik = RezervasyonGrubu("karisik")
        karisik.ekle(Rezervasyon("Ali", eskiBilet()))
        karisik.ekle(RezervasyonGrubu("alt").also { it.ekle(Rezervasyon("Veli", eskiBilet())) })
        assertEquals(2, karisik.yapraklar().size)                                               // yaprak + grup birlikte
    }
}

// ============================================================ STRATEGY (açık sınıflarla)
class StrategyAcikTest {
    @Test fun strategyArayuzdurSomutIndirimlerSinifTir() {
        assertTrue(IndirimStratejisi::class.java.isInterface)
        val tipler = INDIRIMLER.values.map { it.javaClass }
        assertTrue(tipler.all { IndirimStratejisi::class.java.isAssignableFrom(it) && !Modifier.isAbstract(it.modifiers) })
        assertEquals(
            setOf(IndirimsizStrateji::class.java, OgrenciIndirimi::class.java, SadakatIndirimi::class.java, KampanyaIndirimi::class.java),
            tipler.toSet(),
        )
    }

    @Test fun indirimlerDogruHesaplanir() {
        assertEquals(100.0, IndirimsizStrateji().uygula(100.0), 1e-9)
        assertEquals(85.0, OgrenciIndirimi().uygula(100.0), 1e-9)
        assertEquals(90.0, SadakatIndirimi().uygula(100.0), 1e-9)
        assertEquals(0.0, KampanyaIndirimi().uygula(150.0), 1e-9)          // taban sıfır
        assertEquals(800.0, KampanyaIndirimi().uygula(1000.0), 1e-9)
    }

    @Test fun yeniIndirimYeniSinifla_EklenirRezervasyonDegismez() {
        INDIRIMLER["yilbasi"] = object : IndirimStratejisi { override fun uygula(tutar: Double) = tutar / 2 }
        try {
            assertEquals(500.0, Rezervasyon("Ali", eskiBilet(), "yilbasi").odenecekTutar(), 1e-9)
        } finally {
            INDIRIMLER.remove("yilbasi")
        }
    }

    @Test fun contextHesabiStratejiyeDevreder() {
        var cagri = 0
        INDIRIMLER["sayac"] = object : IndirimStratejisi { override fun uygula(tutar: Double): Double { cagri++; return tutar } }
        try {
            Rezervasyon("Ali", eskiBilet(), "sayac").odenecekTutar()
            assertEquals(1, cagri)
        } finally {
            INDIRIMLER.remove("sayac")
        }
    }

    @Test fun stratejiCalismaZamanindaDegistirilirOdemedenSonraDegistirilemez() {
        val r = Rezervasyon("Ali", eskiBilet(), "ogrenci")
        assertEquals(850.0, r.odenecekTutar(), 1e-9)
        r.indirimDegistir("sadakat")
        assertEquals(900.0, r.odenecekTutar(), 1e-9)
        r.ode()
        assertFailsWith<GecersizIslemHatasi> { r.indirimDegistir("yok") }
    }

    @Test fun bilinmeyenIndirimGecerliSecenekleriGosterir() {
        val hata = assertFailsWith<IllegalArgumentException> { Rezervasyon("Ali", eskiBilet(), "bedava") }
        assertTrue("yok, ogrenci, sadakat, kampanya" in hata.message!!)
    }
}

// ============================================================ VISITOR (açık sınıflarla)
class VisitorAcikTest {
    private fun bilet(f: BiletFabrikasi) = f.biletSat("TK1", Rota.YURTICI, 800.0)

    @Test fun visitorArayuzdurElementKabulEder() {
        assertTrue(BiletZiyaretcisi::class.java.isInterface)
        assertTrue(Bilet::class.java.methods.any { it.name == "kabulEt" })
        for (z in listOf(EBiletNotuZiyaretcisi::class.java, UcretsizBagajZiyaretcisi::class.java)) {
            assertTrue(BiletZiyaretcisi::class.java.isAssignableFrom(z), z.simpleName)
        }
    }

    @Test fun herBiletTurundeDogruZiyaretEtCagrilir() {
        val isimVeren = object : BiletZiyaretcisi<String> {
            override fun ziyaretEt(bilet: EkonomiBilet) = "ekonomi"
            override fun ziyaretEt(bilet: BusinessBilet) = "business"
            override fun ziyaretEt(bilet: PromosyonBilet) = "promosyon"
        }
        assertEquals("ekonomi", bilet(EkonomiFabrikasi()).kabulEt(isimVeren))
        assertEquals("business", bilet(BusinessFabrikasi()).kabulEt(isimVeren))
        assertEquals("promosyon", bilet(PromosyonFabrikasi()).kabulEt(isimVeren))
    }

    @Test fun dekoratorluBiletteZiyaretciGercekTuruGorur() {
        val sarili = EkBagaj(OncelikliBinis(bilet(BusinessFabrikasi())))
        assertEquals(30, sarili.kabulEt(UcretsizBagajZiyaretcisi()))
        assertTrue("Lounge" in sarili.kabulEt(EBiletNotuZiyaretcisi()))
    }

    @Test fun ucretsizBagajHakkiSinifaGoreDegisir() {
        assertEquals(15, bilet(EkonomiFabrikasi()).kabulEt(UcretsizBagajZiyaretcisi()))
        assertEquals(30, bilet(BusinessFabrikasi()).kabulEt(UcretsizBagajZiyaretcisi()))
        assertEquals(7, bilet(PromosyonFabrikasi()).kabulEt(UcretsizBagajZiyaretcisi()))
    }

    @Test fun yeniIslemYeniZiyaretciyleEklenirBiletSiniflariDegismez() {
        val iadeYuzdesi = object : BiletZiyaretcisi<Int> {                  // sonradan yazılan, bilet sınıflarından habersiz
            override fun ziyaretEt(bilet: EkonomiBilet) = 80
            override fun ziyaretEt(bilet: BusinessBilet) = 100
            override fun ziyaretEt(bilet: PromosyonBilet) = 0
        }
        assertEquals(listOf(80, 100, 0), listOf(EkonomiFabrikasi(), BusinessFabrikasi(), PromosyonFabrikasi()).map { bilet(it).kabulEt(iadeYuzdesi) })
    }

    @Test fun eBiletMetniIkiZiyaretciyiKullanir() {
        val metin = eBiletMetni(EkBagaj(bilet(PromosyonFabrikasi())))
        assertTrue("iade yapılamaz" in metin)
        assertTrue("Ücretsiz bagaj: 7 kg" in metin)
    }
}

// ============================================================ KONSOL: GRUPLAR VE DEMO
class GrupKonsolTest {
    private val servis = servisKur()
    private val sistem = UcakBiletiSistemi(servis, null)

    private fun ikiRezervasyon(): List<String> {
        menu(sistem, listOf("2", "Ali", "TK101", "ekonomi", "", "", "2", "Veli", "TK101", "ekonomi", "", "", "0"))
        return servis.rezervasyonlar.listele().map { it.pnr }
    }

    @Test fun menudenGrupOlusturulurVeOdenir() {
        val (p1, p2) = ikiRezervasyon()
        val cikti = menu(sistem, listOf("10", "Aile", "$p1, $p2", "11", "Aile", "ode", "12", "0"))
        assertTrue("Grup oluşturuldu: Aile (2 rezervasyon" in cikti)
        assertTrue("[GRUP] Aile" in cikti)
        assertTrue("Ödendi" in cikti)
    }

    @Test fun grupCheckInBasarisizOlursaMesajGeriAlmayiSoyler() {
        val (p1, p2) = ikiRezervasyon()
        servis.ode(p1)
        val cikti = menu(sistem, listOf("10", "Aile", "$p1,$p2", "11", "Aile", "check-in", "0"))
        assertTrue("önceki adımlar geri alındı" in cikti)
    }

    @Test fun bilinmeyenGrupVeIslemAciklayiciHataVerir() {
        val (p1, _) = ikiRezervasyon()
        assertTrue("Grup bulunamadı" in menu(sistem, listOf("11", "Yok", "ode", "0")))
        menu(sistem, listOf("10", "G", p1, "0"))
        assertTrue("Bilinmeyen grup işlemi" in menu(sistem, listOf("11", "G", "uc", "0")))
    }

    @Test fun grupYokkenListelemeAciklayiciMesajVerir() {
        assertTrue("Kayıtlı grup yok" in menu(sistem, listOf("12", "0")))
    }

    @Test fun anaDemoGrupVeFacadeyiGosterir() {
        val cikti = StringBuilder()
        val s = servisOlustur({ cikti.appendLine(it) }, { cikti.appendLine(it) }, {})
        anaDemo(s) { cikti.appendLine(it) }
        assertTrue("[GRUP] Aile gezisi" in cikti)
        assertTrue("önceki adımlar geri alındı" in cikti)
        assertTrue("Asistan anladı" in cikti)
    }
}
