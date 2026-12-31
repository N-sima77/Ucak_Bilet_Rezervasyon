package ucak

import ucak.domain.*
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu
import ucak.presentation.Konsol
import ucak.services.RezervasyonServisi
import ucak.services.UcakBiletiSistemi
import java.lang.reflect.Modifier
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

private fun servisKur(haberler: MutableList<String> = mutableListOf()) = RezervasyonServisi(
    RezervasyonDeposu(), SeferDeposu(), gozlemciler = listOf(EpostaGozlemcisi { haberler.add(it) }),
)

private fun menu(servis: RezervasyonServisi, girdiler: List<String>): String {
    val kuyruk = ArrayDeque(girdiler)
    val cikti = StringBuilder()
    Konsol(UcakBiletiSistemi(servis, null), girdi = { kuyruk.removeFirstOrNull() }, cikti = { cikti.appendLine(it) }).calistir()
    return cikti.toString()
}

class SingletonTest {
    @Test fun herCagridaAyniOrnekDoner() {
        assertSame(PnrUretici.ornegiAl(), PnrUretici.ornegiAl())
    }

    @Test fun kurucuOzeldirDisaridanOrnekOlusturulamaz() {
        val kurucu = PnrUretici::class.java.getDeclaredConstructor()
        assertTrue(Modifier.isPrivate(kurucu.modifiers))
    }

    @Test fun pnrBicimiDogru() {
        assertTrue(Regex("PNR\\d{4,}").matches(PnrUretici.ornegiAl().yeniPnr()))
    }

    @Test fun cokIplikliKullanimdaPnrlerBenzersizdir() {
        val uretici = PnrUretici.ornegiAl()
        val sonuc = ConcurrentLinkedQueue<String>()
        val iplikler = (1..8).map { Thread { repeat(500) { sonuc.add(uretici.yeniPnr()) } } }
        iplikler.forEach { it.start() }
        iplikler.forEach { it.join() }
        assertEquals(4000, sonuc.size)
        assertEquals(4000, sonuc.toSet().size)
    }

    @Test fun cokIplikliErisimdeHepAyniOrnekGelir() {
        val ornekler = ConcurrentLinkedQueue<PnrUretici>()
        val iplikler = (1..8).map { Thread { ornekler.add(PnrUretici.ornegiAl()) } }
        iplikler.forEach { it.start() }
        iplikler.forEach { it.join() }
        assertTrue(ornekler.all { it === PnrUretici.ornegiAl() })
    }

    @Test fun butunRezervasyonlarAyniUreticidenBenzersizPnrAlir() {
        val bilet = eskiBilet()
        val pnrler = (1..50).map { Rezervasyon("Ali", bilet).pnr }
        assertEquals(50, pnrler.toSet().size)
    }
}

class KomutTest {
    private val haberler = mutableListOf<String>()
    private val servis = servisKur(haberler)
    private val pnr = servis.rezervasyonYap("Ayşe", "TK101", "ekonomi").pnr
    private val rez get() = servis.rezervasyonlar.bul(pnr)

    @Test fun odemeGeriAlinir() {
        servis.ode(pnr)
        assertEquals("Ödendi", rez.durumAdi)
        assertEquals("Ödeme ($pnr)", servis.sonIslemiGeriAl())
        assertEquals("Opsiyonlu", rez.durumAdi)
    }

    @Test fun checkInGeriAlinir() {
        servis.ode(pnr); servis.checkIn(pnr)
        servis.sonIslemiGeriAl()
        assertEquals("Ödendi", rez.durumAdi)
    }

    @Test fun iptalGeriAlininceIadeSifirlanirDurumDonar() {
        servis.ode(pnr); servis.iptal(pnr)
        assertTrue(rez.iadeTutari > 0)
        servis.sonIslemiGeriAl()
        assertEquals("Ödendi", rez.durumAdi)
        assertEquals(0.0, rez.iadeTutari)
    }

    @Test fun islemlerTersSirayladaGeriAlinir() {
        servis.ode(pnr); servis.checkIn(pnr)
        servis.sonIslemiGeriAl(); assertEquals("Ödendi", rez.durumAdi)
        servis.sonIslemiGeriAl(); assertEquals("Opsiyonlu", rez.durumAdi)
        assertFailsWith<GeriAlinacakIslemYok> { servis.sonIslemiGeriAl() }
    }

    @Test fun gecersizIslemGecmiseYazilmazVeGeriAlinamaz() {
        assertFailsWith<GecersizIslemHatasi> { servis.checkIn(pnr) }        // ödemeden check-in
        assertTrue(servis.islemGecmisi().isEmpty())
        assertFailsWith<GeriAlinacakIslemYok> { servis.sonIslemiGeriAl() }
    }

    @Test fun gecmisYapilanIslemleriSirayiylaGosterir() {
        servis.ode(pnr); servis.checkIn(pnr)
        assertEquals(listOf("Ödeme ($pnr)", "Check-in ($pnr)"), servis.islemGecmisi())
    }

    @Test fun geriAlmaDaGozlemcilereBildirilir() {
        servis.ode(pnr)
        haberler.clear()
        servis.sonIslemiGeriAl()
        assertEquals(1, haberler.size)
        assertTrue("Ödendi -> Opsiyonlu" in haberler[0])                      // Observer + Command birlikte
    }

    @Test fun yoneticiSomutKomutuBilmezYalnizcaArayuzuTanir() {
        val olaylar = mutableListOf<String>()
        val sahte = object : Komut {
            override val aciklama = "sahte"
            override fun calistir() { olaylar.add("calisti") }
            override fun geriAl() { olaylar.add("geri alindi") }
        }
        val yonetici = IslemYoneticisi()
        yonetici.calistir(sahte)
        assertEquals("sahte", yonetici.sonIslemiGeriAl().aciklama)
        assertEquals(listOf("calisti", "geri alindi"), olaylar)
    }
}

class KomutYapisiTest {
    @Test fun komutArayuzdurRezervasyonKomutuSoyuttur() {
        assertTrue(Komut::class.java.isInterface)
        assertTrue(Modifier.isAbstract(RezervasyonKomutu::class.java.modifiers))
    }

    @Test fun herConcreteCommandKomutuUygular() {
        for (tip in listOf(OdemeKomutu::class.java, CheckInKomutu::class.java, IptalKomutu::class.java)) {
            assertTrue(Komut::class.java.isAssignableFrom(tip), tip.simpleName)
            assertFalse(Modifier.isAbstract(tip.modifiers), tip.simpleName)
        }
    }

    @Test fun geriAlmadanOnceCalistirilmamisKomutHataVerir() {
        val komut = OdemeKomutu(Rezervasyon("Ali", eskiBilet()))
        assertFailsWith<IllegalStateException> { komut.geriAl() }
    }

    @Test fun servisKomutlarIslemYoneticisiUzerindenCalisir() {
        val servis = servisKur()
        val pnr = servis.rezervasyonYap("Ali", "TK101", "ekonomi").pnr
        servis.ode(pnr)
        assertEquals(1, servis.islemGecmisi().size)                            // doğrudan çağrı değil, komut kaydı
    }
}

class GeriAlmaKonsolTest {
    @Test fun menudenSonIslemGeriAlinir() {
        val servis = servisKur()
        menu(servis, listOf("2", "Ayşe", "TK101", "ekonomi", "", "", "0"))
        val pnr = servis.rezervasyonlar.listele().last().pnr
        val cikti = menu(servis, listOf("3", pnr, "9", "7", "0"))
        assertTrue("Geri alındı: Ödeme ($pnr)" in cikti)
        assertTrue("Opsiyonlu" in cikti)
    }

    @Test fun gecmisYokkenAciklayiciMesajVerir() {
        assertTrue("Geri alınacak bir işlem yok" in menu(servisKur(), listOf("9", "0")))
    }

    @Test fun anaDemoGeriAlmayiGosterir() {
        val cikti = StringBuilder()
        val servis = servisOlustur({ cikti.appendLine(it) }, { cikti.appendLine(it) }, {})
        anaDemo(servis) { cikti.appendLine(it) }
        assertTrue("İptal -> Ödendi" in cikti)
        assertTrue("Geri alınan işlem: İptal" in cikti)
    }
}
