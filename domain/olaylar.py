"""Observer kalıbı.

Kalıp rolleri:
  Subject          -> Konu (Rezervasyon bundan türer)
  Observer         -> Gozlemci
  ConcreteObserver -> EpostaGozlemcisi, SmsGozlemcisi, LogGozlemcisi
"""
import logging
from abc import ABC, abstractmethod
from dataclasses import dataclass


@dataclass(frozen=True)
class RezervasyonOlayi:
    pnr: str
    eski_durum: str
    yeni_durum: str


class Gozlemci(ABC):                                # Observer
    @abstractmethod
    def guncelle(self, olay: RezervasyonOlayi) -> None: ...


class Konu:                                         # Subject
    def __init__(self):
        self._gozlemciler: list[Gozlemci] = []

    def abone_ol(self, g: Gozlemci) -> None:
        self._gozlemciler.append(g)

    def abonelikten_cik(self, g: Gozlemci) -> None:
        self._gozlemciler.remove(g)

    def bildir(self, olay: RezervasyonOlayi) -> None:
        for g in list(self._gozlemciler):
            g.guncelle(olay)


class EpostaGozlemcisi(Gozlemci):                   # ConcreteObserver
    def __init__(self, yazici=print):
        self.yazici = yazici

    def guncelle(self, olay):
        self.yazici(f"[E-POSTA] {olay.pnr}: {olay.eski_durum} -> {olay.yeni_durum}")


class SmsGozlemcisi(Gozlemci):                      # ConcreteObserver
    def __init__(self, yazici=print):
        self.yazici = yazici

    def guncelle(self, olay):
        self.yazici(f"[SMS] {olay.pnr} durumunuz: {olay.yeni_durum}")


class LogGozlemcisi(Gozlemci):                      # ConcreteObserver (standart logging kullanır)
    def __init__(self):
        self.log = logging.getLogger("rezervasyon")

    def guncelle(self, olay):
        self.log.info("%s: %s -> %s", olay.pnr, olay.eski_durum, olay.yeni_durum)
