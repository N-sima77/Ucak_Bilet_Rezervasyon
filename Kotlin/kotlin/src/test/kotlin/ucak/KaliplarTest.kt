package ucak

import ucak.domain.*
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu
import ucak.services.RezervasyonServisi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

fun eskiBilet(fiyat: Double = 1000.0, rota: Rota = Rota.YURTICI): Bilet =
    EkonomiFabrikasi().biletSat("TK1", rota, fiyat)

class FactoryMethodTest {
    @Test fun fabrikalarDogruUrunuUretir() {
        assertIs<EkonomiBilet>(EkonomiFabrikasi().biletSat("X", Rota.YURTICI, 100.0))
        assertIs<BusinessBilet>(BusinessFabrikasi().biletSat("X", Rota.YURTICI, 100.0))
        assertEquals(700.0, PromosyonFabrikasi().biletSat("X", Rota.YURTICI, 1000.0).fiyat(), 1e-9)
    }

    @Test fun promosyonYurtDisindaSatilmaz() {
        assertFailsWith<IllegalArgumentException> { PromosyonFabrikasi().biletSat("X", Rota.YURTDISI, 1000.0) }
    }

    @Test fun iadeKuraliBiletSinifinaGoreDegisir() {
        assertEquals(0.8, EkonomiFabrikasi().biletSat("X", Rota.YURTICI, 100.0).iadeOrani())
        assertEquals(1.0, BusinessFabrikasi().biletSat("X", Rota.YURTICI, 100.0).iadeOrani())
        assertEquals(0.0, PromosyonFabrikasi().biletSat("X", Rota.YURTICI, 100.0).iadeOrani())
    }

    @Test fun gecersizFiyat() {
        assertFailsWith<IllegalArgumentException> { EkonomiFabrikasi().biletSat("X", Rota.YURTICI, 0.0) }
    }
}

class DecoratorTest {
    @Test fun fiyatVeAciklama() {
        val b = EkBagaj(OncelikliBinis(eskiBilet(2000.0)))
        assertEquals(2450.0, b.fiyat())
        assertEquals("Ekonomi + Öncelikli Biniş + Ek Bagaj", b.aciklama())
    }

    @Test fun rotaFiyatiEtkiler() {
        assertEquals(2600.0, EkBagaj(eskiBilet(2000.0, Rota.YURTDISI)).fiyat())
    }

    @Test fun nesneKimligiKaybolurTemelBiletBulunur() {
        val b: Bilet = EkBagaj(eskiBilet(100.0))
        assertFalse(b is EkonomiBilet)
        assertIs<EkonomiBilet>(b.temelBilet())
    }
}

class StateObserverStrategyTest {
    private val cikti = mutableListOf<String>()
    private val rez = Rezervasyon("Ali", eskiBilet(), "ogrenci").also { it.aboneOl(EpostaGozlemcisi { s -> cikti.add(s) }) }

    @Test fun stateGecerliAkis() {
        rez.ode(); rez.checkIn()
        assertEquals("Check-in yapıldı", rez.durumAdi)
    }

    @Test fun stateGecersizIslemler() {
        assertFailsWith<GecersizIslemHatasi> { rez.checkIn() }      // ödemeden check-in
        rez.iptal()
        assertFailsWith<GecersizIslemHatasi> { rez.ode() }          // iptalden sonra ödeme
    }

    @Test fun observerBildirim() {
        rez.ode()
        assertEquals(1, cikti.size)
        assertTrue("Opsiyonlu -> Ödendi" in cikti[0])
    }

    @Test fun strategyFonksiyonu() {
        assertEquals(850.0, rez.odenecekTutar(), 1e-9)
        assertEquals(800.0, Rezervasyon("A", eskiBilet(), "kampanya").odenecekTutar(), 1e-9)
    }

    @Test fun iade() {
        rez.ode(); rez.iptal()
        assertEquals(680.0, rez.iadeTutari, 1e-9)                   // 850 x 0.80 (ekonomi)
    }

    @Test fun dekoratorIadeOraniniDelegeEder() {
        assertEquals(0.8, EkBagaj(eskiBilet()).iadeOrani())
    }
}

class ArayuzlerTest {
    /** Kotlin'de soyut sınıf/arayüz örneklemek DERLEME hatasıdır; burada tiplerin gerçekten soyut olduğu doğrulanır. */
    @Test fun soyutArayuzlerDogrudanOlusturulamaz() {
        val soyutlar = listOf(
            Bilet::class.java, BiletFabrikasi::class.java, RezervasyonDurumu::class.java,
            Gozlemci::class.java, Konu::class.java,
        )
        for (tip in soyutlar) assertTrue(java.lang.reflect.Modifier.isAbstract(tip.modifiers), tip.simpleName)
    }
}

class EBiletVeServisTest {
    @Test fun eBiletMatchCase() {
        val b = EkBagaj(BusinessFabrikasi().biletSat("X", Rota.YURTICI, 100.0))
        assertTrue("Lounge" in eBiletMetni(b))
    }

    @Test fun servisUctanUca() {
        val s = RezervasyonServisi(RezervasyonDeposu(), SeferDeposu())
        val r = s.rezervasyonYap("Can", "TK101", "ekonomi", listOf("bagaj"), "sadakat")
        s.ode(r.pnr)
        assertEquals("Ödendi", r.durumAdi)
        assertFailsWith<IllegalArgumentException> { s.rezervasyonYap("Can", "TK101", "vip") }
        assertNotEquals(r.pnr, s.rezervasyonYap("Can", "TK101", "ekonomi").pnr)
    }
}
