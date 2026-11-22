from domain.rezervasyon import Rezervasyon
from domain.rota import Rota
from domain.sefer import Sefer


class KayitBulunamadi(Exception):
    pass


class SeferDeposu:
    def __init__(self):
        self._seferler = {
            "TK101": Sefer("TK101", "İstanbul", "Ankara", Rota.YURTICI, 1800.0),
            "TK102": Sefer("TK102", "İzmir", "İstanbul", Rota.YURTICI, 1500.0),
            "TK202": Sefer("TK202", "İstanbul", "Londra", Rota.YURTDISI, 6000.0),
        }

    def bul(self, no: str) -> Sefer:
        if no not in self._seferler:
            raise KayitBulunamadi(f"Sefer yok: {no}")
        return self._seferler[no]

    def listele(self):
        return list(self._seferler.values())


class RezervasyonDeposu:
    def __init__(self):
        self._kayitlar: dict[str, Rezervasyon] = {}

    def ekle(self, rez: Rezervasyon) -> None:
        self._kayitlar[rez.pnr] = rez

    def bul(self, pnr: str) -> Rezervasyon:
        if pnr not in self._kayitlar:
            raise KayitBulunamadi(f"Rezervasyon yok: {pnr}")
        return self._kayitlar[pnr]

    def listele(self):
        return list(self._kayitlar.values())
