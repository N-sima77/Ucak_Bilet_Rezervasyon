package ucak

import ucak.ai.asistanOlustur
import ucak.ai.yapayZekaSimulasyonu
import ucak.domain.EpostaGozlemcisi
import ucak.domain.LogGozlemcisi
import ucak.domain.SmsGozlemcisi
import ucak.domain.STDOUT_YAZICI
import ucak.domain.Yazici
import ucak.domain.para
import ucak.presentation.Konsol
import ucak.repository.RezervasyonDeposu
import ucak.repository.SeferDeposu
import ucak.services.RezervasyonServisi
import java.io.BufferedReader
import java.io.FileDescriptor
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.PrintStream

fun servisOlustur(
    epostaYazici: Yazici = STDOUT_YAZICI,
    smsYazici: Yazici = STDOUT_YAZICI,
    logYazici: Yazici = { System.err.println("[LOG] $it") },
): RezervasyonServisi = RezervasyonServisi(
    RezervasyonDeposu(),
    SeferDeposu(),
    gozlemciler = listOf(EpostaGozlemcisi(epostaYazici), SmsGozlemcisi(smsYazici), LogGozlemcisi(logYazici)),
)

fun anaDemo(servis: RezervasyonServisi, cikti: Yazici = STDOUT_YAZICI) {
    cikti("== Rezervasyon: Ekonomi + Ek Bagaj + Öncelikli Biniş, öğrenci indirimi ==")
    val r = servis.rezervasyonYap("Ayşe", "TK101", "ekonomi", listOf("bagaj", "oncelik"), "ogrenci")
    cikti("${r.pnr} | ${r.bilet} | ödenecek: ${para(r.odenecekTutar())} TL")
    servis.ode(r.pnr)
    servis.checkIn(r.pnr)
    cikti(servis.eBilet(r.pnr))

    cikti("\n== İptal edilmiş bilete check-in (hata beklenir) ==")
    val r2 = servis.rezervasyonYap("Mehmet", "TK202", "business", listOf("yemek"))
    servis.ode(r2.pnr)
    servis.iptal(r2.pnr)
    cikti("İade: ${r2.iadeTutari}")
    try {
        servis.checkIn(r2.pnr)
    } catch (e: Exception) {
        cikti("HATA: ${e.message}")
    }

    cikti("\n== Geri alma (Command): yanlışlıkla yapılan iptal geri alınır ==")
    cikti("Şu an: ${r2.durumAdi}")
    cikti("Geri alınan işlem: ${servis.sonIslemiGeriAl()}")
    cikti("Şu an: ${r2.durumAdi} (iade tutarı: ${r2.iadeTutari})")
}


fun utf8Ayarla() {
    System.setOut(PrintStream(FileOutputStream(FileDescriptor.out), true, "UTF-8"))
    System.setErr(PrintStream(FileOutputStream(FileDescriptor.err), true, "UTF-8"))
}

fun main(args: Array<String>) {
    utf8Ayarla()
    val servis = servisOlustur()
    when {
        "--ai-demo" in args -> yapayZekaSimulasyonu(servis)
        "--demo" in args -> anaDemo(servis)
        else -> {
            val gercek = !System.getenv("GEMINI_API_KEY").isNullOrBlank()
            println(
                if (gercek) "Yapay zekâ asistanı: Google Gemini ile çalışıyor."
                else "Yapay zekâ asistanı: demo modunda (gerçek bir yapay zekâ servisine bağlı değil, basit kurallarla çalışır). " +
                        "Gerçek asistan için GEMINI_API_KEY ortam değişkenini tanımlayın.",
            )
            val okuyucu = BufferedReader(InputStreamReader(System.`in`, Charsets.UTF_8))
            Konsol(servis, asistanOlustur(servis), girdi = { okuyucu.readLine() }).calistir()
        }
    }
}
