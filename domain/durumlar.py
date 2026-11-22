"""State kalıbı.

Kalıp rolleri:
  State         -> RezervasyonDurumu (soyut arayüz: ode, check_in, iptal)
  ConcreteState -> Opsiyonlu, Odendi, CheckInYapildi, Iptal
  Context       -> Rezervasyon (domain/rezervasyon.py)

Geçersiz geçişler GecersizIslemHatasi fırlatır; böylece
"iptal edilmiş bilete check-in" gibi kurallar if/else yerine durumun içinde yaşar.
"""
from abc import ABC, abstractmethod


class GecersizIslemHatasi(Exception):
    pass


class RezervasyonDurumu(ABC):                       # State
    AD = ""

    @abstractmethod
    def ode(self, rez): ...

    @abstractmethod
    def check_in(self, rez): ...

    @abstractmethod
    def iptal(self, rez): ...

    def _hata(self, islem):
        raise GecersizIslemHatasi(f"'{self.AD}' durumunda {islem} yapılamaz")


class Opsiyonlu(RezervasyonDurumu):                 # ConcreteState
    AD = "Opsiyonlu"

    def ode(self, rez):      rez.durum_degistir(Odendi())
    def check_in(self, rez): self._hata("check-in")
    def iptal(self, rez):    rez.durum_degistir(Iptal())


class Odendi(RezervasyonDurumu):                    # ConcreteState
    AD = "Ödendi"

    def ode(self, rez):      self._hata("ödeme")
    def check_in(self, rez): rez.durum_degistir(CheckInYapildi())

    def iptal(self, rez):
        rez.iade_tutari = rez.odenecek_tutar() * rez.bilet.iade_orani()
        rez.durum_degistir(Iptal())


class CheckInYapildi(RezervasyonDurumu):            # ConcreteState
    AD = "Check-in yapıldı"

    def ode(self, rez):      self._hata("ödeme")
    def check_in(self, rez): self._hata("check-in")
    def iptal(self, rez):    self._hata("iptal")


class Iptal(RezervasyonDurumu):                     # ConcreteState
    AD = "İptal"

    def ode(self, rez):      self._hata("ödeme")
    def check_in(self, rez): self._hata("check-in")
    def iptal(self, rez):    self._hata("iptal")
