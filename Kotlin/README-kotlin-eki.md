## Kotlin sürümü

Aynı tasarımın **Kotlin'e taşınmış hâli** [`kotlin/`](kotlin) klasöründedir (alan katmanı Android'den bağımsız saf Kotlin'dir).
Python sürümüyle aynı davranışı gösterir; kalıplar Kotlin'in diline uygun biçimde yazılmıştır
(ör. Visitor yerine `sealed class` + `when`, Strategy yerine fonksiyon tipi).

- Kalıplar, roller ve UML diyagramları: [`kotlin/docs/TASARIM_KALIPLARI.md`](kotlin/docs/TASARIM_KALIPLARI.md)
- Kurulum ve çalıştırma: [`kotlin/docs/KURULUM.md`](kotlin/docs/KURULUM.md)
- Test dokümanı (80 test): [`kotlin/docs/TEST.md`](kotlin/docs/TEST.md)

**Yol haritası:** Open-Meteo hava durumu uygulamasıyla birleştirme (Adapter, Observer), Android arayüzü (koltuk seçimi, uçuş simülasyonu) ve derste işlenen yeni kalıplar.
