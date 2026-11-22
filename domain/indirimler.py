"""Strategy kalıbının DİLE GÖMÜLÜ karşılığı (1/2).

Klasik Strategy'de IndirimStrategy arayüzü + OgrenciIndirimi, SadakatIndirimi...
sınıfları gerekirdi. Python'da fonksiyonlar birinci sınıf nesne olduğu için
strateji = (tutar) -> tutar şeklinde bir lambda. Context: Rezervasyon.odenecek_tutar()
"""
from typing import Callable

IndirimStratejisi = Callable[[float], float]     # Strategy rolü: (tutar) -> tutar

INDIRIMLER: dict[str, IndirimStratejisi] = {   # ConcreteStrategy rolleri: lambda'lar
    "yok":      lambda f: f,
    "ogrenci":  lambda f: f * 0.85,
    "sadakat":  lambda f: f * 0.90,
    "kampanya": lambda f: max(f - 200, 0),
}
