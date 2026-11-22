from enum import Enum


class Rota(Enum):
    """Starbuzz'daki Size (Tall/Grande/Venti) karşılığı: ekstra fiyatları rotaya göre değişir."""
    YURTICI = "Yurt içi"
    YURTDISI = "Yurt dışı"
