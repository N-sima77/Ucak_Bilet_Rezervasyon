"""Bilet hiyerarşisi (Decorator'ın Component tarafı) + Factory Method.

Kalıp rolleri:
  Component         -> Bilet
  ConcreteComponent -> EkonomiBilet, BusinessBilet, PromosyonBilet
  Creator           -> BiletFabrikasi   (bilet_uret = factory method)
  ConcreteCreator   -> EkonomiFabrikasi, BusinessFabrikasi, PromosyonFabrikasi
"""
from abc import ABC, abstractmethod
from domain.rota import Rota


class Bilet(ABC):                                   # Component
    @abstractmethod
    def aciklama(self) -> str: ...

    @abstractmethod
    def fiyat(self) -> float: ...

    @abstractmethod
    def rota(self) -> Rota: ...

    @abstractmethod
    def iade_orani(self) -> float:
        """İptal durumunda ödenen tutarın ne kadarı iade edilir (0.0 - 1.0)."""

    @abstractmethod
    def temel_bilet(self) -> "Bilet":
        """Dekoratör zincirinin en içindeki gerçek bileti verir."""

    def __str__(self) -> str:
        return f"{self.aciklama()} ({self.rota().value}) {self.fiyat():.2f} TL"


class TemelBilet(Bilet):                            # ConcreteComponent'lerin ortak tabanı
    AD = ""
    KATSAYI = 1.0
    IADE_ORANI = 1.0

    def __init__(self, sefer_no: str, rota: Rota, taban_fiyat: float):
        self.sefer_no = sefer_no
        self._rota = rota
        self.taban_fiyat = taban_fiyat

    def aciklama(self) -> str:
        return self.AD

    def fiyat(self) -> float:
        return self.taban_fiyat * self.KATSAYI

    def rota(self) -> Rota:
        return self._rota

    def iade_orani(self) -> float:
        return self.IADE_ORANI

    def temel_bilet(self) -> Bilet:
        return self


class EkonomiBilet(TemelBilet):                     # ConcreteComponent
    AD, KATSAYI, IADE_ORANI = "Ekonomi", 1.0, 0.8


class BusinessBilet(TemelBilet):                    # ConcreteComponent
    AD, KATSAYI, IADE_ORANI = "Business", 2.5, 1.0


class PromosyonBilet(TemelBilet):                   # ConcreteComponent
    AD, KATSAYI, IADE_ORANI = "Promosyon", 0.7, 0.0


class BiletFabrikasi(ABC):                          # Creator
    @abstractmethod
    def bilet_uret(self, sefer_no, rota, taban_fiyat) -> Bilet:
        """Factory Method: hangi somut bileti üreteceğine alt sınıf karar verir."""

    def satis_kosulu_kontrol(self, rota: Rota) -> None:
        """Hook: bilet sınıfına özgü satış kuralı. Varsayılan: kısıt yok."""

    def bilet_sat(self, sefer_no, rota, taban_fiyat) -> Bilet:
        """Template method: ortak akış burada, değişen iki adım (kural + ürün) alt sınıfta."""
        if taban_fiyat <= 0:
            raise ValueError("Taban fiyat sıfırdan büyük olmalı")
        self.satis_kosulu_kontrol(rota)
        return self.bilet_uret(sefer_no, rota, taban_fiyat)


class EkonomiFabrikasi(BiletFabrikasi):             # ConcreteCreator
    def bilet_uret(self, sefer_no, rota, taban_fiyat):
        return EkonomiBilet(sefer_no, rota, taban_fiyat)


class BusinessFabrikasi(BiletFabrikasi):            # ConcreteCreator
    def bilet_uret(self, sefer_no, rota, taban_fiyat):
        return BusinessBilet(sefer_no, rota, taban_fiyat)


class PromosyonFabrikasi(BiletFabrikasi):           # ConcreteCreator
    def satis_kosulu_kontrol(self, rota):
        if rota != Rota.YURTICI:
            raise ValueError("Promosyon biletler yalnızca yurt içi seferlerde satılır")

    def bilet_uret(self, sefer_no, rota, taban_fiyat):
        return PromosyonBilet(sefer_no, rota, taban_fiyat)
