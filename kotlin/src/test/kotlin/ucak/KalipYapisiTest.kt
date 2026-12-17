package ucak

import ucak.ai.*
import ucak.domain.*
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu
import ucak.services.RezervasyonServisi
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/*
 * Kalıp yapı testleri: davranıştan çok YAPIYI doğrular. README'deki roller (arayüz, somut sınıf, sarmalama,
 * devretme...) kodda gerçekten var mı? Kod değişip bir kalıp bozulursa bu testler kırılır.
 */
private fun soyutMu(tip: Class<*>) = Modifier.isAbstract(tip.modifiers)

class FactoryMethodYapisiTest {
    @Test fun creatorVeProductSoyut() {
        assertTrue(soyutMu(BiletFabrikasi::class.java))
        assertTrue(soyutMu(Bilet::class.java))
    }

    @Test fun herConcreteCreatorKendiConcreteProductiniUretir() {
        val eslesme: Map<BiletFabrikasi, Class<out Bilet>> = mapOf(
            EkonomiFabrikasi() to EkonomiBilet::class.java,
            BusinessFabrikasi() to BusinessBilet::class.java,
            PromosyonFabrikasi() to PromosyonBilet::class.java,
        )
        for ((fabrika, urun) in eslesme) {
            assertTrue(Bilet::class.java.isAssignableFrom(urun))
            assertSame(urun, fabrika.biletSat("TK1", Rota.YURTICI, 500.0).javaClass)
        }
    }

    @Test fun ortakAkisFactoryMethodiCagirir() {
        val cagri = mutableListOf<String>()
        val izleyen = object : BiletFabrikasi() {
            override fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet {
                cagri.add(seferNo)
                return EkonomiBilet(seferNo, rota, tabanFiyat)
            }
        }
        izleyen.biletSat("TK9", Rota.YURTICI, 100.0)
        assertEquals(listOf("TK9"), cagri)                         // şablon metot -> factory method
    }
}

class DecoratorYapisiTest {
    @Test fun decoratorComponentTipindenTurerVeBiletTutar() {
        assertTrue(Bilet::class.java.isAssignableFrom(EkstraDekorator::class.java))
        for (d in listOf(EkBagaj::class.java, OncelikliBinis::class.java, SicakYemek::class.java)) {
            assertTrue(EkstraDekorator::class.java.isAssignableFrom(d))
        }
        val bilet = eskiBilet()
        assertSame(bilet, EkBagaj(bilet).sarilan)                  // kompozisyon: sarmalananı tutar
    }

    @Test fun sarilmisNesneAsilNesneninYerineKullanilabilir() {
        val sarili: Bilet = OncelikliBinis(EkBagaj(eskiBilet()))
        val metotlar = sarili.javaClass.methods.map { it.name }.toSet()
        for (m in listOf("aciklama", "fiyat", "rota", "iadeOrani", "temelBilet")) assertTrue(m in metotlar, m)
    }

    @Test fun birdenCokDecoratorUstUsteEklenir() {
        assertEquals(1000.0 + 300 + 150 + 120, SicakYemek(OncelikliBinis(EkBagaj(eskiBilet()))).fiyat())
    }

    @Test fun nesneKimligiKaybolurAmaTemelBiletBulunur() {
        val sarili: Bilet = EkBagaj(eskiBilet())
        assertFalse(sarili is EkonomiBilet)
        assertIs<EkonomiBilet>(sarili.temelBilet())
    }

    @Test fun siraAciklamayiDegistirirFiyatiDegistirmez() {
        val a = EkBagaj(OncelikliBinis(eskiBilet()))
        val b = OncelikliBinis(EkBagaj(eskiBilet()))
        assertNotEquals(a.aciklama(), b.aciklama())
        assertEquals(a.fiyat(), b.fiyat())
    }
}

class StateYapisiTest {
    @Test fun stateSoyutConcreteStateSomut() {
        assertTrue(soyutMu(RezervasyonDurumu::class.java))
        for (d in listOf(Opsiyonlu::class.java, Odendi::class.java, CheckInYapildi::class.java, Iptal::class.java)) {
            assertTrue(RezervasyonDurumu::class.java.isAssignableFrom(d))
            assertFalse(soyutMu(d), "${d.simpleName} tüm işlemleri uygulamalı")
        }
    }

    @Test fun gecislerDurumNesnelerininIcinde() {
        val rez = Rezervasyon("Ali", eskiBilet())
        rez.ode()
        assertIs<Odendi>(rez.durum)
        rez.checkIn()
        assertIs<CheckInYapildi>(rez.durum)
    }
}

class ObserverYapisiTest {
    @Test fun subjectVeObserverSoyutArayuzler() {
        assertTrue(Konu::class.java.isInterface)
        assertTrue(Gozlemci::class.java.isInterface)
        assertFalse(soyutMu(TemelKonu::class.java))
        assertTrue(Konu::class.java.isAssignableFrom(Rezervasyon::class.java))     // ConcreteSubject
    }

    @Test fun yeniGozlemciSubjectDegistirmedenEklenir() {
        val haberler = mutableListOf<String>()
        val rez = Rezervasyon("Ali", eskiBilet())
        rez.aboneOl(object : Gozlemci {                            // sonradan yazılan, Subject'ten habersiz
            override fun guncelle(olay: RezervasyonOlayi) { haberler.add(olay.yeniDurum) }
        })
        rez.ode()
        assertEquals(listOf("Ödendi"), haberler)
    }

    @Test fun aboneliktenCikanHaberAlmaz() {
        val haberler = mutableListOf<Int>()
        val g = object : Gozlemci { override fun guncelle(olay: RezervasyonOlayi) { haberler.add(1) } }
        val rez = Rezervasyon("Ali", eskiBilet())
        rez.aboneOl(g); rez.aboneliktenCik(g)
        rez.ode()
        assertTrue(haberler.isEmpty())
    }
}

class AdapterVeLLMDecoratorYapisiTest {
    @Test fun adapterlarTargetArayuzunuUygular() {
        assertTrue(LLMIstemcisi::class.java.isInterface)
        assertTrue(LLMIstemcisi::class.java.isAssignableFrom(GeminiAdapter::class.java))
        assertTrue(LLMIstemcisi::class.java.isAssignableFrom(SahteLLM::class.java))
    }

    @Test fun llmDecoratorleriAyniArayuzuSunarVeSarar() {
        val sahte = SahteLLM()
        val zincir = LogLLM(OnbellekliLLM(TekrarDeneyenLLM(sahte, yazici = {}), {}), {})
        assertIs<LLMIstemcisi>(zincir)
        val onbellek = assertIs<OnbellekliLLM>(zincir.sarilan)
        val retry = assertIs<TekrarDeneyenLLM>(onbellek.sarilan)
        assertSame(sahte, retry.sarilan)
    }

    @Test fun onbellekDisaridaOldugundanRetryCalismaz() {
        val sahte = SahteLLM()
        val zincir = OnbellekliLLM(TekrarDeneyenLLM(sahte, uyku = {}, yazici = {}), {})
        zincir.yanitUret("<<<ankara>>>"); zincir.yanitUret("<<<ankara>>>")
        assertEquals(1, sahte.cagriSayisi)
    }
}

class ChainOfResponsibilityYapisiTest {
    @Test fun zincirSirasi() {
        val servis = RezervasyonServisi(RezervasyonDeposu(), SeferDeposu())
        var halka: Dogrulayici? = varsayilanZincir(servis)
        val siralama = mutableListOf<Class<*>>()
        while (halka != null) {
            siralama.add(halka.javaClass)
            halka = halka.sonraki
        }
        assertEquals(listOf<Class<*>>(SemaDogrulayici::class.java, SeferDogrulayici::class.java, SecenekDogrulayici::class.java), siralama)
        assertTrue(soyutMu(Dogrulayici::class.java))
    }

    @Test fun ilkIhlaldeZincirDurur() {
        class Izleyici : Dogrulayici() {
            var cagrildi = false
            override fun dogrula(istek: Map<String, Any?>) { cagrildi = true }
        }
        val izleyici = Izleyici()
        val sema = SemaDogrulayici()
        sema.sonrakiAta(izleyici)
        assertFailsWith<GecersizModelCiktisi> { sema.isle(emptyMap()) }      // sefer_no yok -> ilk halka reddeder
        assertFalse(izleyici.cagrildi)
    }
}

class DileGomuluKarsiliklarTest {
    @Test fun indirimStratejileriFonksiyondur() {
        for ((ad, strateji) in INDIRIMLER) assertTrue((strateji as Any) is Function1<*, *>, ad)
    }

    @Test fun yeniIndirimRezervasyonSinifiniDegistirmedenEklenir() {
        INDIRIMLER["yilbasi"] = { f -> f * 0.5 }
        try {
            assertEquals(500.0, Rezervasyon("Ali", eskiBilet(), "yilbasi").odenecekTutar())
        } finally {
            INDIRIMLER.remove("yilbasi")
        }
    }

    @Test fun whenHerBiletTuruIcinCalisir() {
        val beklenen = mapOf(
            EkonomiFabrikasi() to "ücrete tabidir",
            BusinessFabrikasi() to "Lounge",
            PromosyonFabrikasi() to "iade yapılamaz",
        )
        for ((fabrika, parca) in beklenen) {
            val bilet = EkBagaj(fabrika.biletSat("TK1", Rota.YURTICI, 800.0))      // decorator'lı da çalışır
            assertTrue(parca in eBiletMetni(bilet), parca)
        }
    }
}
