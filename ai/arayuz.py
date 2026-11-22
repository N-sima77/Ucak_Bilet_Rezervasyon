"""LLM bölümünün ortak arayüzü (Adapter kalıbında Target rolü).

Kalıp rolleri (Adapter):
  Target  -> LLMIstemcisi        (uygulamanın beklediği arayüz)
  Adapter -> GeminiAdapter       (Gemini REST API'sini bu arayüze uyarlar)
  Adaptee -> Gemini REST API     (uygulamanın dışındaki, farklı arayüzlü servis)
"""
from abc import ABC, abstractmethod


class LLMHatasi(Exception):
    """Kalıcı hata (geçersiz anahtar, bozuk istek...). Tekrar denemek işe yaramaz."""


class LLMGeciciHatasi(LLMHatasi):
    """Geçici hata (zaman aşımı, 429, 5xx). Tekrar denemek mantıklı."""


class LLMIstemcisi(ABC):                            # Target
    @abstractmethod
    def yanit_uret(self, istem: str) -> str: ...
