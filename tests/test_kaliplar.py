import unittest

from domain.biletler import (BusinessFabrikasi, BusinessBilet, EkonomiFabrikasi,
                             EkonomiBilet, PromosyonFabrikasi)
from domain.durumlar import GecersizIslemHatasi
from domain.e_bilet import e_bilet_metni
from domain.ekstralar import EkBagaj, OncelikliBinis
from domain.olaylar import EpostaGozlemcisi
from domain.rezervasyon import Rezervasyon
from domain.rota import Rota
from repository.depolar import RezervasyonDeposu, SeferDeposu
from services.rezervasyon_servisi import RezervasyonServisi


class TestFactoryMethod(unittest.TestCase):
    def test_fabrikalar_dogru_urunu_uretir(self):
        self.assertIsInstance(EkonomiFabrikasi().bilet_sat("X", Rota.YURTICI, 100), EkonomiBilet)
        self.assertIsInstance(BusinessFabrikasi().bilet_sat("X", Rota.YURTICI, 100), BusinessBilet)
        self.assertAlmostEqual(PromosyonFabrikasi().bilet_sat("X", Rota.YURTICI, 1000).fiyat(), 700)

    def test_promosyon_yurtdisinda_satilmaz(self):
        with self.assertRaises(ValueError):
            PromosyonFabrikasi().bilet_sat("X", Rota.YURTDISI, 1000)

    def test_iade_kurali_bilet_sinifina_gore_degisir(self):
        self.assertEqual(EkonomiFabrikasi().bilet_sat("X", Rota.YURTICI, 100).iade_orani(), 0.8)
        self.assertEqual(BusinessFabrikasi().bilet_sat("X", Rota.YURTICI, 100).iade_orani(), 1.0)
        self.assertEqual(PromosyonFabrikasi().bilet_sat("X", Rota.YURTICI, 100).iade_orani(), 0.0)

    def test_gecersiz_fiyat(self):
        with self.assertRaises(ValueError):
            EkonomiFabrikasi().bilet_sat("X", Rota.YURTICI, 0)


class TestDecorator(unittest.TestCase):
    def test_fiyat_ve_aciklama(self):
        b = EkBagaj(OncelikliBinis(EkonomiFabrikasi().bilet_sat("X", Rota.YURTICI, 2000)))
        self.assertEqual(b.fiyat(), 2450)
        self.assertEqual(b.aciklama(), "Ekonomi + Öncelikli Biniş + Ek Bagaj")

    def test_rota_fiyati_etkiler(self):
        b = EkBagaj(EkonomiFabrikasi().bilet_sat("X", Rota.YURTDISI, 2000))
        self.assertEqual(b.fiyat(), 2600)

    def test_nesne_kimligi_kaybolur_temel_bilet_bulunur(self):
        b = EkBagaj(EkonomiFabrikasi().bilet_sat("X", Rota.YURTICI, 100))
        self.assertNotIsInstance(b, EkonomiBilet)
        self.assertIsInstance(b.temel_bilet(), EkonomiBilet)


class TestStateObserverStrategy(unittest.TestCase):
    def setUp(self):
        self.bilet = EkonomiFabrikasi().bilet_sat("X", Rota.YURTICI, 1000)
        self.cikti = []
        self.rez = Rezervasyon("Ali", self.bilet, "ogrenci")
        self.rez.abone_ol(EpostaGozlemcisi(self.cikti.append))

    def test_state_gecerli_akis(self):
        self.rez.ode(); self.rez.check_in()
        self.assertEqual(self.rez.durum_adi, "Check-in yapıldı")

    def test_state_gecersiz_islemler(self):
        with self.assertRaises(GecersizIslemHatasi):
            self.rez.check_in()               # ödemeden check-in
        self.rez.iptal()
        with self.assertRaises(GecersizIslemHatasi):
            self.rez.ode()                    # iptalden sonra ödeme

    def test_observer_bildirim(self):
        self.rez.ode()
        self.assertEqual(len(self.cikti), 1)
        self.assertIn("Opsiyonlu -> Ödendi", self.cikti[0])

    def test_strategy_lambda(self):
        self.assertAlmostEqual(self.rez.odenecek_tutar(), 850)
        self.assertAlmostEqual(Rezervasyon("A", self.bilet, "kampanya").odenecek_tutar(), 800)

    def test_iade(self):
        self.rez.ode(); self.rez.iptal()
        self.assertAlmostEqual(self.rez.iade_tutari, 680)   # 850 x 0.80 (ekonomi)

    def test_dekorator_iade_oranini_delege_eder(self):
        self.assertEqual(EkBagaj(self.bilet).iade_orani(), 0.8)


class TestArayuzler(unittest.TestCase):
    def test_soyut_arayuzler_dogrudan_olusturulamaz(self):
        from domain.biletler import Bilet, BiletFabrikasi
        from domain.durumlar import RezervasyonDurumu
        from domain.olaylar import Gozlemci
        for arayuz in (Bilet, BiletFabrikasi, RezervasyonDurumu, Gozlemci):
            with self.assertRaises(TypeError):
                arayuz()


class TestMatchCaseVeServis(unittest.TestCase):
    def test_e_bilet(self):
        b = EkBagaj(BusinessFabrikasi().bilet_sat("X", Rota.YURTICI, 100))
        self.assertIn("Lounge", e_bilet_metni(b))

    def test_servis_uctan_uca(self):
        s = RezervasyonServisi(RezervasyonDeposu(), SeferDeposu())
        r = s.rezervasyon_yap("Can", "TK101", "ekonomi", ["bagaj"], "sadakat")
        s.ode(r.pnr)
        self.assertEqual(r.durum_adi, "Ödendi")
        with self.assertRaises(ValueError):
            s.rezervasyon_yap("Can", "TK101", "vip")


if __name__ == "__main__":
    unittest.main()
