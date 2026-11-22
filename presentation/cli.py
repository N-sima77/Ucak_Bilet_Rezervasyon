from ai.arayuz import LLMHatasi
from ai.asistan import OnayGerekli
from ai.dogrulama import GecersizModelCiktisi
from domain.durumlar import GecersizIslemHatasi
from repository.depolar import KayitBulunamadi

MENU = """
1) Seferleri listele      5) İptal
2) Rezervasyon yap        6) E-bilet göster
3) Ödeme yap              7) Rezervasyonlarım
4) Check-in               8) Asistanla rezervasyon (doğal dil)
0) Çıkış
"""


def _asistanla(servis, asistan):
    yolcu = input("Yolcu adı: ")
    metin = input("Ne istiyorsunuz? (örn: Ankara'ya öğrenci indirimiyle bagajlı ekonomi bilet): ")
    istek = asistan.istek_cikar(metin)
    print("Anladığım:", asistan.ozet(istek))
    onay = input("Onaylıyor musunuz? (e/h): ").strip().lower() == "e"
    r = asistan.rezervasyon_yap(yolcu, istek, onayladi=onay)
    print(f"{r.pnr} oluşturuldu: {r.bilet} | ödenecek: {r.odenecek_tutar():.2f} TL")


def calistir(servis, asistan=None):
    while True:
        print(MENU)
        secim = input("Seçim: ").strip()
        try:
            if secim == "0":
                break
            elif secim == "1":
                for s in servis.seferler.listele():
                    print(f"{s.no}: {s.kalkis} -> {s.varis} ({s.rota.value}) {s.taban_fiyat:.0f} TL")
            elif secim == "2":
                yolcu = input("Yolcu adı: ")
                sefer = input("Sefer no: ").upper()
                sinif = input("Sınıf (ekonomi/business/promosyon): ")
                ekstra = input("Ekstralar (bagaj,oncelik,yemek; boş olabilir): ")
                indirim = input("İndirim (yok/ogrenci/sadakat/kampanya): ") or "yok"
                liste = [e.strip() for e in ekstra.split(",") if e.strip()]
                r = servis.rezervasyon_yap(yolcu, sefer, sinif, liste, indirim)
                print(f"{r.pnr} oluşturuldu: {r.bilet} | ödenecek: {r.odenecek_tutar():.2f} TL")
            elif secim in {"3", "4", "5", "6"}:
                pnr = input("PNR: ").upper()
                islemler = {"3": servis.ode, "4": servis.check_in, "5": servis.iptal}
                if secim in islemler:
                    islemler[secim](pnr)
                else:
                    print(servis.e_bilet(pnr))
            elif secim == "7":
                for r in servis.rezervasyonlar.listele():
                    print(f"{r.pnr} {r.yolcu} | {r.bilet} | {r.durum_adi}")
            elif secim == "8":
                if asistan is None:
                    print("Asistan kapalı.")
                else:
                    _asistanla(servis, asistan)
        except (GecersizIslemHatasi, KayitBulunamadi, ValueError,
                GecersizModelCiktisi, LLMHatasi, OnayGerekli) as e:
            print("HATA:", e)
