"""Decorator kalıbı (LLM için): tekrar deneme, önbellek, loglama.

NOT: Bunlar nesne sarmalayan GoF Decorator'ıdır, Python'un @decorator sözdizimi değil.

Kalıp rolleri:
  Component         -> LLMIstemcisi
  ConcreteComponent -> GeminiAdapter, SahteLLM
  Decorator         -> LLMDekoratoru
  ConcreteDecorator -> TekrarDeneyenLLM, OnbellekliLLM, LogLLM

Sıra önemlidir: LogLLM(OnbellekliLLM(TekrarDeneyenLLM(adapter))). Önbellek dışarıda
olduğu için önbellekten gelen yanıt için retry/ağ çağrısı hiç yapılmaz.
"""
import logging
import time

from ai.arayuz import LLMGeciciHatasi, LLMIstemcisi

log = logging.getLogger("llm")


class LLMDekoratoru(LLMIstemcisi):                  # Decorator
    def __init__(self, llm: LLMIstemcisi):
        self._llm = llm


class TekrarDeneyenLLM(LLMDekoratoru):              # ConcreteDecorator
    def __init__(self, llm, deneme=3, bekleme=0.5, uyku=time.sleep):
        super().__init__(llm)
        self._deneme, self._bekleme, self._uyku = deneme, bekleme, uyku

    def yanit_uret(self, istem):
        for i in range(self._deneme):
            try:
                return self._llm.yanit_uret(istem)
            except LLMGeciciHatasi as e:
                if i == self._deneme - 1:
                    raise
                log.warning("Geçici hata (%s), yeniden deneniyor %d/%d", e, i + 1, self._deneme - 1)
                self._uyku(self._bekleme * (2 ** i))


class OnbellekliLLM(LLMDekoratoru):                 # ConcreteDecorator
    def __init__(self, llm):
        super().__init__(llm)
        self._onbellek: dict[str, str] = {}

    def yanit_uret(self, istem):
        if istem in self._onbellek:
            log.info("Önbellekten döndü")
            return self._onbellek[istem]
        yanit = self._llm.yanit_uret(istem)
        self._onbellek[istem] = yanit
        return yanit


class LogLLM(LLMDekoratoru):                        # ConcreteDecorator
    def yanit_uret(self, istem):
        t0 = time.perf_counter()
        yanit = self._llm.yanit_uret(istem)          # içerik loglanmaz (gizlilik)
        log.info("LLM yanıtı %.3fs, %d karakter", time.perf_counter() - t0, len(yanit))
        return yanit
