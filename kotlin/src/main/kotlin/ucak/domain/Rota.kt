package ucak.domain

/** Ekstra fiyatları rotaya göre değişir (Starbuzz'daki boy: Tall/Grande/Venti karşılığı). */
enum class Rota(val etiket: String) {
    YURTICI("Yurt içi"),
    YURTDISI("Yurt dışı"),
}

data class Sefer(
    val no: String,
    val kalkis: String,
    val varis: String,
    val rota: Rota,
    val tabanFiyat: Double,
)
