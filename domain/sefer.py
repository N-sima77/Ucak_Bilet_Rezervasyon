from dataclasses import dataclass
from domain.rota import Rota


@dataclass(frozen=True)
class Sefer:
    no: str
    kalkis: str
    varis: str
    rota: Rota
    taban_fiyat: float
