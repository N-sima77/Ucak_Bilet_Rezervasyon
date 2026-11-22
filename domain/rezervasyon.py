import itertools
from domain.biletler import Bilet
from domain.durumlar import Opsiyonlu, RezervasyonDurumu
from domain.indirimler import INDIRIMLER
from domain.olaylar import Konu, RezervasyonOlayi


class Rezervasyon(Konu):
    """State kalıbında Context, Observer kalıbında Subject, Strategy'de Context."""
    _sayac = itertools.count(1)

    def __init__(self, yolcu: str, bilet: Bilet, indirim_kodu: str = "yok"):
        super().__init__()
        if indirim_kodu not in INDIRIMLER:
            raise ValueError(f"Bilinmeyen indirim: {indirim_kodu}")
        self.pnr = f"PNR{next(Rezervasyon._sayac):04d}"
        self.yolcu = yolcu
        self.bilet = bilet
        self.indirim_kodu = indirim_kodu
        self.iade_tutari = 0.0
        self._durum: RezervasyonDurumu = Opsiyonlu()

    @property
    def durum_adi(self) -> str:
        return self._durum.AD

    def durum_degistir(self, yeni: RezervasyonDurumu) -> None:
        eski, self._durum = self._durum.AD, yeni
        self.bildir(RezervasyonOlayi(self.pnr, eski, yeni.AD))   # Observer tetiklenir

    def odenecek_tutar(self) -> float:
        return INDIRIMLER[self.indirim_kodu](self.bilet.fiyat())  # Strategy (lambda)

    # İşlemler durum nesnesine devredilir
    def ode(self):      self._durum.ode(self)
    def check_in(self): self._durum.check_in(self)
    def iptal(self):    self._durum.iptal(self)
