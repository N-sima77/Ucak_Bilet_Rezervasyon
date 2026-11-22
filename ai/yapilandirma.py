import os

from ai.adapterlar import GeminiAdapter, SahteLLM
from ai.asistan import RezervasyonAsistani, varsayilan_zincir
from ai.dekoratorlar import LogLLM, OnbellekliLLM, TekrarDeneyenLLM


def asistan_olustur(servis, llm=None):
    """GEMINI_API_KEY varsa gerçek model, yoksa sahte model (simülasyon) kullanılır."""
    if llm is None:
        llm = GeminiAdapter() if os.environ.get("GEMINI_API_KEY") else SahteLLM()
    llm = LogLLM(OnbellekliLLM(TekrarDeneyenLLM(llm)))
    return RezervasyonAsistani(llm, varsayilan_zincir(servis), servis)
