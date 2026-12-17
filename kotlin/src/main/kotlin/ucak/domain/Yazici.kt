package ucak.domain

/** Çıktı yazıcısı: konsola, dosyaya ya da teste yönlendirilebilir (bağımlılık dışarıdan verilir). */
typealias Yazici = (String) -> Unit

val STDOUT_YAZICI: Yazici = { println(it) }
val STDERR_YAZICI: Yazici = { System.err.println("[LOG] $it") }

/** Para tutarını ondalık nokta ile ve iki basamakla yazar (cihaz diline bağlı olmaz). */
fun para(tutar: Double): String = String.format(java.util.Locale.ROOT, "%.2f", tutar)
