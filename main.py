import logging
import os
import sys

from ai import demo as ai_demo
from ai.yapilandirma import asistan_olustur
from domain.olaylar import EpostaGozlemcisi, LogGozlemcisi, SmsGozlemcisi
from presentation import cli
from repository.depolar import RezervasyonDeposu, SeferDeposu
from services.rezervasyon_servisi import RezervasyonServisi


def servis_olustur():
    return RezervasyonServisi(
        RezervasyonDeposu(), SeferDeposu(),
        gozlemciler=[EpostaGozlemcisi(), SmsGozlemcisi(), LogGozlemcisi()],
    )


def demo(servis):
    print("== Rezervasyon: Ekonomi + Ek Bagaj + Öncelikli Biniş, öğrenci indirimi ==")
    r = servis.rezervasyon_yap("Ayşe", "TK101", "ekonomi", ["bagaj", "oncelik"], "ogrenci")
    print(r.pnr, "|", r.bilet, "| ödenecek:", f"{r.odenecek_tutar():.2f} TL")
    servis.ode(r.pnr)
    servis.check_in(r.pnr)
    print(servis.e_bilet(r.pnr))

    print("\n== İptal edilmiş bilete check-in (hata beklenir) ==")
    r2 = servis.rezervasyon_yap("Mehmet", "TK202", "business", ["yemek"])
    servis.ode(r2.pnr)
    servis.iptal(r2.pnr)
    print("İade:", r2.iade_tutari)
    try:
        servis.check_in(r2.pnr)
    except Exception as e:
        print("HATA:", e)


if __name__ == "__main__":
    logging.basicConfig(level=logging.INFO, format="[LOG] %(message)s")
    s = servis_olustur()
    if "--ai-demo" in sys.argv:
        ai_demo.calistir(s)
    elif "--demo" in sys.argv:
        demo(s)
    else:
        gercek = bool(os.environ.get("GEMINI_API_KEY"))
        print("Asistan modu:", "gerçek model (Gemini)" if gercek else "simülasyon (SahteLLM)")
        cli.calistir(s, asistan_olustur(s))
