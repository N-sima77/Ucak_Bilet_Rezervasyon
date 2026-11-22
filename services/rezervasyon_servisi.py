from domain.biletler import BusinessFabrikasi, EkonomiFabrikasi, PromosyonFabrikasi
from domain.e_bilet import e_bilet_metni
from domain.ekstralar import EkBagaj, OncelikliBinis, SicakYemek
from domain.rezervasyon import Rezervasyon


class RezervasyonServisi:
    """İş mantığı katmanı. Sunum katmanı sadece bu sınıfla konuşur."""

    FABRIKALAR = {                       # sınıf adı -> ConcreteCreator (if/elif zinciri yok)
        "ekonomi": EkonomiFabrikasi(),
        "business": BusinessFabrikasi(),
        "promosyon": PromosyonFabrikasi(),
    }
    EKSTRALAR = {"bagaj": EkBagaj, "oncelik": OncelikliBinis, "yemek": SicakYemek}

    def __init__(self, rezervasyon_deposu, sefer_deposu, gozlemciler=()):
        self.rezervasyonlar = rezervasyon_deposu
        self.seferler = sefer_deposu
        self.gozlemciler = list(gozlemciler)

    def rezervasyon_yap(self, yolcu, sefer_no, sinif, ekstralar=(), indirim="yok"):
        sefer = self.seferler.bul(sefer_no)
        if sinif not in self.FABRIKALAR:
            raise ValueError(f"Bilinmeyen bilet sınıfı: {sinif}")
        bilet = self.FABRIKALAR[sinif].bilet_sat(sefer.no, sefer.rota, sefer.taban_fiyat)
        for ad in ekstralar:                         # Decorator zinciri kurulur
            if ad not in self.EKSTRALAR:
                raise ValueError(f"Bilinmeyen ekstra: {ad}")
            bilet = self.EKSTRALAR[ad](bilet)
        rez = Rezervasyon(yolcu, bilet, indirim)
        for g in self.gozlemciler:
            rez.abone_ol(g)
        self.rezervasyonlar.ekle(rez)
        return rez

    def ode(self, pnr):      self.rezervasyonlar.bul(pnr).ode()
    def check_in(self, pnr): self.rezervasyonlar.bul(pnr).check_in()
    def iptal(self, pnr):    self.rezervasyonlar.bul(pnr).iptal()

    def e_bilet(self, pnr) -> str:
        return e_bilet_metni(self.rezervasyonlar.bul(pnr).bilet)
