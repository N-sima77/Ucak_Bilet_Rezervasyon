package ucak.ai

import ucak.domain.STDERR_YAZICI
import ucak.domain.Yazici
import ucak.services.RezervasyonServisi

/** GEMINI_API_KEY varsa gerçek model, yoksa sahte model (simülasyon) kullanılır; sonra Decorator'larla sarılır. */
fun asistanOlustur(
    servis: RezervasyonServisi,
    llm: LLMIstemcisi? = null,
    ortam: (String) -> String? = System::getenv,
    yazici: Yazici = STDERR_YAZICI,
    uyku: (Long) -> Unit = { Thread.sleep(it) },
): RezervasyonAsistani {
    val temel = llm ?: if (!ortam("GEMINI_API_KEY").isNullOrBlank()) GeminiAdapter(ortam = ortam) else SahteLLM()
    val sarili = LogLLM(OnbellekliLLM(TekrarDeneyenLLM(temel, uyku = uyku, yazici = yazici), yazici), yazici)
    return RezervasyonAsistani(sarili, varsayilanZincir(servis), servis)
}
