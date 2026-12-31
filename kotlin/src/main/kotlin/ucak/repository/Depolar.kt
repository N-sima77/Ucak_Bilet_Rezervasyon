package ucak.repository

import ucak.domain.Rezervasyon
import ucak.domain.RezervasyonGrubu
import ucak.domain.Rota
import ucak.domain.Sefer

class KayitBulunamadi(mesaj: String) : RuntimeException(mesaj)

/** Bellek içi sefer deposu (örnek veri). */
class SeferDeposu {
    private val seferler: Map<String, Sefer> = listOf(
        Sefer("TK101", "İstanbul", "Ankara", Rota.YURTICI, 1800.0),
        Sefer("TK102", "İzmir", "İstanbul", Rota.YURTICI, 1500.0),
        Sefer("TK202", "İstanbul", "Londra", Rota.YURTDISI, 6000.0),
    ).associateBy { it.no }

    fun bul(no: String): Sefer = seferler[no] ?: throw KayitBulunamadi("Sefer bulunamadı: $no. Geçerli seferler: ${seferler.keys.joinToString(", ")}")
    fun listele(): List<Sefer> = seferler.values.toList()
}

/** Bellek içi rezervasyon deposu (kalıcılık yoktur). */
class RezervasyonDeposu {
    private val kayitlar = linkedMapOf<String, Rezervasyon>()

    fun ekle(rez: Rezervasyon) { kayitlar[rez.pnr] = rez }
    fun bul(pnr: String): Rezervasyon = kayitlar[pnr] ?: throw KayitBulunamadi("Rezervasyon bulunamadı: $pnr. PNR numarasını menüdeki 7 numaralı seçenekten görebilirsiniz")
    fun listele(): List<Rezervasyon> = kayitlar.values.toList()
}

/** Bellek içi grup deposu (Composite'in kök elemanlarını adlarıyla saklar). */
class GrupDeposu {
    private val kayitlar = linkedMapOf<String, RezervasyonGrubu>()

    fun ekle(grup: RezervasyonGrubu) {
        require(grup.ad !in kayitlar) { "Bu adla bir grup zaten var: ${grup.ad}" }
        kayitlar[grup.ad] = grup
    }

    fun bul(ad: String): RezervasyonGrubu =
        kayitlar[ad] ?: throw KayitBulunamadi(
            "Grup bulunamadı: $ad. " + if (kayitlar.isEmpty()) "Henüz grup oluşturulmadı" else "Kayıtlı gruplar: ${kayitlar.keys.joinToString(", ")}",
        )

    fun listele(): List<RezervasyonGrubu> = kayitlar.values.toList()
}
