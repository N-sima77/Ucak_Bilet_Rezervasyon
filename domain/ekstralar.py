"""Decorator kalıbı (GoF) - Starbuzz'daki CondimentDecorator'ın karşılığı.

NOT: Bu, Python'daki @decorator sözdizimi DEĞİLDİR. @ fonksiyonları sarmalar,
bu kalıp ise nesneleri sarmalar.

Kalıp rolleri:
  Decorator         -> EkstraDekorator (Bilet'ten türer ve içinde bir Bilet tutar)
  ConcreteDecorator -> EkBagaj, OncelikliBinis, SicakYemek
"""
from domain.biletler import Bilet
from domain.rota import Rota


class EkstraDekorator(Bilet):                       # Decorator
    AD = ""
    FIYATLAR: dict = {}

    def __init__(self, bilet: Bilet):
        self._bilet = bilet

    def aciklama(self) -> str:
        return f"{self._bilet.aciklama()} + {self.AD}"

    def fiyat(self) -> float:
        return self._bilet.fiyat() + self.FIYATLAR[self.rota()]

    def rota(self) -> Rota:
        return self._bilet.rota()                   # delege

    def iade_orani(self) -> float:
        return self._bilet.iade_orani()             # delege

    def temel_bilet(self) -> Bilet:
        return self._bilet.temel_bilet()            # delege


class EkBagaj(EkstraDekorator):                     # ConcreteDecorator
    AD = "Ek Bagaj"
    FIYATLAR = {Rota.YURTICI: 300.0, Rota.YURTDISI: 600.0}


class OncelikliBinis(EkstraDekorator):              # ConcreteDecorator
    AD = "Öncelikli Biniş"
    FIYATLAR = {Rota.YURTICI: 150.0, Rota.YURTDISI: 250.0}


class SicakYemek(EkstraDekorator):                  # ConcreteDecorator
    AD = "Sıcak Yemek"
    FIYATLAR = {Rota.YURTICI: 120.0, Rota.YURTDISI: 200.0}
