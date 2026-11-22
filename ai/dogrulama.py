"""Chain of Responsibility kalıbı: model çıktısına güvenmeden doğrulama zinciri.

Model yanlış, eksik veya kötü niyetli (prompt injection) çıktı üretebilir. Her halka
tek bir kuralı kontrol eder; ihlalde zinciri durdurur. Yeni kural = yeni halka.

Kalıp rolleri:
  Handler         -> Dogrulayici
  ConcreteHandler -> SemaDogrulayici, SeferDogrulayici, SecenekDogrulayici
  Client          -> RezervasyonAsistani (ai/asistan.py)
"""
from abc import ABC, abstractmethod

from repository.depolar import KayitBulunamadi


class GecersizModelCiktisi(Exception):
    pass


class Dogrulayici(ABC):                             # Handler
    def __init__(self):
        self._sonraki = None

    def sonraki_ata(self, sonraki: "Dogrulayici") -> "Dogrulayici":
        self._sonraki = sonraki
        return sonraki

    def isle(self, istek: dict) -> dict:
        self.dogrula(istek)                          # ihlalde istisna: zincir durur
        return self._sonraki.isle(istek) if self._sonraki else istek

    @abstractmethod
    def dogrula(self, istek: dict) -> None: ...


class SemaDogrulayici(Dogrulayici):                 # ConcreteHandler
    def dogrula(self, istek):
        if not isinstance(istek, dict):
            raise GecersizModelCiktisi("Model bir JSON nesnesi üretmedi")
        if not isinstance(istek.get("sefer_no"), str):
            raise GecersizModelCiktisi("Model geçerli bir sefer belirtmedi")
        if not isinstance(istek.get("sinif"), str):
            raise GecersizModelCiktisi("Model bilet sınıfı belirtmedi")
        if not isinstance(istek.get("ekstralar", []), list):
            raise GecersizModelCiktisi("Ekstralar liste olmalı")
        if not isinstance(istek.get("indirim", "yok"), str):
            raise GecersizModelCiktisi("İndirim metin olmalı")


class SeferDogrulayici(Dogrulayici):                # ConcreteHandler
    def __init__(self, seferler):
        super().__init__()
        self._seferler = seferler

    def dogrula(self, istek):
        try:
            self._seferler.bul(istek["sefer_no"])
        except KayitBulunamadi:
            raise GecersizModelCiktisi(f"Model olmayan bir sefer üretti: {istek['sefer_no']}")


class SecenekDogrulayici(Dogrulayici):              # ConcreteHandler
    def __init__(self, siniflar, ekstralar, indirimler):
        super().__init__()
        self._siniflar, self._ekstralar, self._indirimler = siniflar, ekstralar, indirimler

    def dogrula(self, istek):
        if istek["sinif"] not in self._siniflar:
            raise GecersizModelCiktisi(f"Geçersiz bilet sınıfı: {istek['sinif']}")
        for e in istek.get("ekstralar", []):
            if e not in self._ekstralar:
                raise GecersizModelCiktisi(f"Geçersiz ekstra: {e}")
        if istek.get("indirim", "yok") not in self._indirimler:
            raise GecersizModelCiktisi(f"Geçersiz indirim: {istek['indirim']}")
