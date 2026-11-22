"""Adapter kalıbı: farklı model sağlayıcıları aynı LLMIstemcisi arayüzüne uyarlanır.

Uygulamanın geri kalanı yalnızca LLMIstemcisi'ni bilir. Sağlayıcı değiştirmek
(Gemini -> başka bir model) yalnızca yeni bir Adapter sınıfı yazmaktır.
"""
import json
import os
import urllib.error
import urllib.request

from ai.arayuz import LLMGeciciHatasi, LLMHatasi, LLMIstemcisi


class GeminiAdapter(LLMIstemcisi):                  # Adapter
    URL = "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent"

    def __init__(self, api_key=None, model=None, zaman_asimi=20, gonder=None):
        self._anahtar = api_key or os.environ.get("GEMINI_API_KEY")
        if not self._anahtar:
            raise LLMHatasi("GEMINI_API_KEY ortam değişkeni tanımlı değil")
        self._model = model or os.environ.get("GEMINI_MODEL", "gemini-flash-latest")
        self._zaman_asimi = zaman_asimi
        self._gonder = gonder or self._http_gonder  # testte sahte HTTP verilebilir

    def _http_gonder(self, url, govde, basliklar, zaman_asimi) -> bytes:
        istek = urllib.request.Request(url, data=govde, headers=basliklar, method="POST")
        try:
            with urllib.request.urlopen(istek, timeout=zaman_asimi) as yanit:
                return yanit.read()
        except urllib.error.HTTPError as e:
            if e.code in (429, 500, 502, 503, 504):
                raise LLMGeciciHatasi(f"HTTP {e.code}") from e
            raise LLMHatasi(f"HTTP {e.code}") from e
        except (urllib.error.URLError, TimeoutError) as e:
            raise LLMGeciciHatasi(str(e)) from e

    def yanit_uret(self, istem: str) -> str:
        govde = json.dumps({
            "contents": [{"parts": [{"text": istem}]}],
            "generationConfig": {"responseMimeType": "application/json"},
        }).encode("utf-8")
        basliklar = {"Content-Type": "application/json", "x-goog-api-key": self._anahtar}
        ham = self._gonder(self.URL.format(model=self._model), govde, basliklar, self._zaman_asimi)
        try:
            return json.loads(ham)["candidates"][0]["content"]["parts"][0]["text"]
        except (KeyError, IndexError, ValueError) as e:
            raise LLMHatasi("Beklenmeyen yanıt biçimi") from e


def _kucult(metin: str) -> str:
    """Türkçe İ/I sorununu çözen küçük harfe çevirme."""
    return metin.replace("İ", "i").replace("I", "ı").lower()


class SahteLLM(LLMIstemcisi):                       # Adapter'ın test/simülasyon eşi
    """Gerçek model yerine kural tabanlı simülasyon. API anahtarı gerekmez.

    gecici_hata_sayisi: ilk N çağrıda zaman aşımı simüle eder (Retry'ı göstermek için)
    bozuk_cikti:        JSON olmayan yanıt döndürür (doğrulama zincirini göstermek için)
    olmayan_sefer:      var olmayan bir sefer üretir (halüsinasyon simülasyonu)
    """

    def __init__(self, gecici_hata_sayisi=0, bozuk_cikti=False, olmayan_sefer=False):
        self._kalan_hata = gecici_hata_sayisi
        self._bozuk = bozuk_cikti
        self._olmayan = olmayan_sefer
        self.cagri_sayisi = 0

    def yanit_uret(self, istem: str) -> str:
        self.cagri_sayisi += 1
        if self._kalan_hata > 0:
            self._kalan_hata -= 1
            raise LLMGeciciHatasi("simüle edilen zaman aşımı")
        if self._bozuk:
            return "Üzgünüm, isteğinizi tam anlayamadım."
        m = _kucult(self._kullanici_metni(istem))
        if "unut" in m:                              # prompt injection simülasyonu
            return json.dumps({"komut": "tum_rezervasyonlari_iptal_et"})
        sefer = ("TK202" if "londra" in m else "TK101" if "ankara" in m
                 else "TK102" if "istanbul" in m else None)
        if self._olmayan:
            sefer = "TK999"
        sinif = "business" if "business" in m else "promosyon" if "promosyon" in m else "ekonomi"
        ekstralar = [ad for anahtar, ad in (("bagaj", "bagaj"), ("öncelik", "oncelik"),
                                            ("yemek", "yemek")) if anahtar in m]
        indirim = next((ad for anahtar, ad in (("öğrenci", "ogrenci"), ("sadakat", "sadakat"),
                                               ("kampanya", "kampanya")) if anahtar in m), "yok")
        return json.dumps({"sefer_no": sefer, "sinif": sinif,
                           "ekstralar": ekstralar, "indirim": indirim})

    @staticmethod
    def _kullanici_metni(istem: str) -> str:
        if "<<<" in istem and ">>>" in istem:
            return istem.split("<<<", 1)[1].rsplit(">>>", 1)[0]
        return istem
