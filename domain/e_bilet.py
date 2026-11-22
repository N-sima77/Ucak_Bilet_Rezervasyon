"""Visitor kalıbının DİLE GÖMÜLÜ karşılığı (2/2): match-case (yapısal desen eşleme).

Klasik Visitor'da her Bilet sınıfına accept(), bir Visitor sınıfına visit_*() metotları
gerekirdi. Burada match-case sınıf desenleriyle aynı "tipe göre davran" işini yapar.
"""
from domain.biletler import Bilet, BusinessBilet, EkonomiBilet, PromosyonBilet


def e_bilet_metni(bilet: Bilet) -> str:
    match bilet.temel_bilet():
        case BusinessBilet():
            not_ = "Lounge erişimi dahil, ücretsiz değişiklik"
        case PromosyonBilet():
            not_ = "Değişiklik ve iade yapılamaz"
        case EkonomiBilet():
            not_ = "Değişiklik ücrete tabidir"
        case _:
            not_ = ""
    return f"E-BİLET | {bilet.aciklama()} | {not_}"
