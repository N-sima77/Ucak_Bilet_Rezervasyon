# Tasarım Kalıpları (Kotlin sürümü)

Bu belge, projede kullanılan her tasarım kalıbını aynı düzende gösterir: **sorun → kalıp olmasaydı → çözüm → roller → diyagram → koddan alıntı → test**.
Kod alıntıları doğrudan kaynak dosyalardan alınmıştır; roller ve sınıf adları kodla birebir aynıdır.
Diyagramlar [Mermaid](https://mermaid.js.org/) ile yazılmıştır ve GitHub'da doğrudan çizilir.

## Özet

| # | Kalıp | Tür | Çözdüğü sorun | Kod |
|---|-------|-----|---------------|-----|
| 1 | [Factory Method](#1-factory-method) | Yaratımsal | Bilet sınıfına göre üretim ve satış kuralı | [`Biletler.kt`](../src/main/kotlin/ucak/domain/Biletler.kt) |
| 2 | [Decorator](#2-decorator) | Yapısal | Ekstra kombinasyonlarında sınıf patlaması | [`Ekstralar.kt`](../src/main/kotlin/ucak/domain/Ekstralar.kt) |
| 3 | [State](#3-state) | Davranışsal | Duruma göre geçerli/geçersiz işlemler | [`Durumlar.kt`](../src/main/kotlin/ucak/domain/Durumlar.kt) |
| 4 | [Observer](#4-observer) | Davranışsal | Durum değişince birden çok tarafı bilgilendirme | [`Olaylar.kt`](../src/main/kotlin/ucak/domain/Olaylar.kt) |
| 5 | [Adapter](#5-adapter) | Yapısal | Model sağlayıcısından bağımsızlık, ağsız test | [`Adapterlar.kt`](../src/main/kotlin/ucak/ai/Adapterlar.kt) |
| 6 | [Decorator (LLM)](#6-decorator-llm-için-ikinci-kullanım) | Yapısal | Model çağrısına tekrar deneme, önbellek, log | [`Dekoratorlar.kt`](../src/main/kotlin/ucak/ai/Dekoratorlar.kt) |
| 7 | [Chain of Responsibility](#7-chain-of-responsibility) | Davranışsal | Güvenilmez model çıktısını kural kural doğrulama | [`Dogrulama.kt`](../src/main/kotlin/ucak/ai/Dogrulama.kt) |
| – | [Strategy → fonksiyon tipi](#8-strategy--fonksiyon-tipi-dile-gömülü-12) *(dile gömülü, 1/2)* | – | İndirim kuralları | [`Indirimler.kt`](../src/main/kotlin/ucak/domain/Indirimler.kt) |
| – | [Visitor → sealed + when](#9-visitor--sealed-class--when-dile-gömülü-22) *(dile gömülü, 2/2)* | – | Bilet türüne göre e-bilet metni | [`EBilet.kt`](../src/main/kotlin/ucak/domain/EBilet.kt) |
| 10 | [Singleton](#10-singleton) | Yaratımsal | PNR numaralarının uygulama genelinde benzersizliği | [`PnrUretici.kt`](../src/main/kotlin/ucak/domain/PnrUretici.kt) |
| 11 | [Command](#11-command) | Davranışsal | İşlemlerin kaydı ve son işlemi geri alma | [`Komutlar.kt`](../src/main/kotlin/ucak/domain/Komutlar.kt) |

Üç GoF grubunun (yaratımsal, yapısal, davranışsal) hepsinden kalıp vardır: toplam **8 farklı GoF kalıbı** (Decorator iki yerde kullanılmıştır). Dile gömülü karşılıklar **en fazla iki** kalıp için kullanılmıştır; Singleton bu yüzden klasik biçimde yazılmıştır.

**Kalıp sayısına dahil edilmeyenler:** Kotlin'in ve çerçevelerin hazır sunduğu yapılar (`StateFlow`, `LiveData`, `Delegates.observable`, `ViewModel`, `by` ile sınıf delegasyonu, `object`) bilerek kullanılmamıştır; sayılan kalıplar elle yazılmıştır.

**Kalıp iddia edilmeyen fonksiyon tipli parametreler:** `Yazici` (çıktı yazıcısı), `HttpGonderici` (ağ erişimi), `uyku`, `ortam` ve `girdi` yalnızca **bağımlılık enjeksiyonu** içindir: dış dünyaya (konsol, ağ, zaman, ortam değişkenleri) erişimi dışarıdan verilebilir kılar ve testlerde sahtesi kullanılır. Bunlar için kalıp iddiası yoktur ve "dile gömülü karşılık" sayısına dahil edilmemiştir; dile gömülü karşılıklar yalnızca **iki** tanedir: Strategy → `IndirimStratejisi` ve Visitor → `sealed class` + `when`.

## Katılımcı rolleri

| Kalıp | Roller ve karşılık gelen tipler |
|-------|---------------------------------|
| Factory Method | Creator: `BiletFabrikasi` · ConcreteCreator: `EkonomiFabrikasi`, `BusinessFabrikasi`, `PromosyonFabrikasi` · Product: `Bilet` · ConcreteProduct: `EkonomiBilet`, `BusinessBilet`, `PromosyonBilet` |
| Decorator | Component: `Bilet` · ConcreteComponent: `TemelBilet` alt sınıfları · Decorator: `EkstraDekorator` · ConcreteDecorator: `EkBagaj`, `OncelikliBinis`, `SicakYemek` |
| State | Context: `Rezervasyon` · State: `RezervasyonDurumu` · ConcreteState: `Opsiyonlu`, `Odendi`, `CheckInYapildi`, `Iptal` |
| Observer | Subject: `Konu` · ConcreteSubject: `Rezervasyon` (`TemelKonu`'dan türer) · Observer: `Gozlemci` · ConcreteObserver: `EpostaGozlemcisi`, `SmsGozlemcisi`, `LogGozlemcisi` |
| Adapter | Target: `LLMIstemcisi` · Adapter: `GeminiAdapter` · Adaptee: Gemini REST API · test için `SahteLLM` |
| Decorator (LLM) | Component: `LLMIstemcisi` · Decorator: `LLMDekoratoru` · ConcreteDecorator: `TekrarDeneyenLLM`, `OnbellekliLLM`, `LogLLM` |
| Chain of Responsibility | Handler: `Dogrulayici` · ConcreteHandler: `SemaDogrulayici`, `SeferDogrulayici`, `SecenekDogrulayici` |
| Strategy (fonksiyon tipi) | Strategy: `IndirimStratejisi` · ConcreteStrategy: `INDIRIMLER` içindeki lambda'lar · Context: `Rezervasyon.odenecekTutar()` |
| Visitor (when) | Element: `TemelBilet` alt sınıfları · "Visitor": `eBiletMetni` içindeki `when` |
| Singleton | Singleton: `PnrUretici` (özel kurucu, `ornegiAl()` erişim noktası) · İstemci: `Rezervasyon` |
| Command | Command: `Komut` · ConcreteCommand: `OdemeKomutu`, `CheckInKomutu`, `IptalKomutu` · Receiver: `Rezervasyon` · Invoker: `IslemYoneticisi` · Client: `RezervasyonServisi` |

## 1. Factory Method

- **Sorun:** Her bilet sınıfının hem üretimi hem **satış kuralı** farklı (Promosyon yalnızca yurt içinde satılır, iade edilmez).
- **Kalıp olmasaydı:** Serviste bilet sınıfına göre `if/else` zincirleri olurdu; yeni sınıf eklemek servisi değiştirmeyi gerektirirdi.
- **Çözüm:** Ortak satış akışı `BiletFabrikasi.biletSat` içinde durur (şablon metot); değişen iki adım, `satisKosuluKontrol` ve `biletUret` (factory method), alt sınıflara bırakılır.

```mermaid
classDiagram
    class Bilet {
        <<interface>>
        +aciklama() String
        +fiyat() Double
        +rota() Rota
        +iadeOrani() Double
        +temelBilet() TemelBilet
    }
    class TemelBilet {
        <<sealed>>
    }
    class EkonomiBilet
    class BusinessBilet
    class PromosyonBilet
    class BiletFabrikasi {
        <<abstract>>
        #biletUret(seferNo, rota, tabanFiyat) Bilet
        #satisKosuluKontrol(rota)
        +biletSat(seferNo, rota, tabanFiyat) Bilet
    }
    class EkonomiFabrikasi
    class BusinessFabrikasi
    class PromosyonFabrikasi
    Bilet <|.. TemelBilet
    TemelBilet <|-- EkonomiBilet
    TemelBilet <|-- BusinessBilet
    TemelBilet <|-- PromosyonBilet
    BiletFabrikasi <|-- EkonomiFabrikasi
    BiletFabrikasi <|-- BusinessFabrikasi
    BiletFabrikasi <|-- PromosyonFabrikasi
    EkonomiFabrikasi ..> EkonomiBilet : uretir
    BusinessFabrikasi ..> BusinessBilet : uretir
    PromosyonFabrikasi ..> PromosyonBilet : uretir
```

```kotlin
abstract class BiletFabrikasi {
    /** Factory Method: hangi somut bileti üreteceğine alt sınıf karar verir. */
    protected abstract fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet

    /** Kanca (hook): bilet sınıfına özgü satış kuralı. Varsayılan: kısıt yok. */
    protected open fun satisKosuluKontrol(rota: Rota) {}

    fun biletSat(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet {
        require(tabanFiyat > 0) { "Taban fiyat sıfırdan büyük olmalı" }
        satisKosuluKontrol(rota)
        return biletUret(seferNo, rota, tabanFiyat)
    }
}

class PromosyonFabrikasi : BiletFabrikasi() {           // ConcreteCreator
    override fun satisKosuluKontrol(rota: Rota) {
        require(rota == Rota.YURTICI) { "Promosyon biletler yalnızca yurt içi seferlerde satılır" }
    }

    override fun biletUret(seferNo: String, rota: Rota, tabanFiyat: Double): Bilet =
        PromosyonBilet(seferNo, rota, tabanFiyat)
}
```

**Test:** `FactoryMethodTest`, `FactoryMethodYapisiTest`

## 2. Decorator

- **Sorun:** Bilete ekstralar (ek bagaj, öncelikli biniş, sıcak yemek) isteğe bağlı ve her kombinasyonda eklenir; fiyat rotaya göre değişir.
- **Kalıp olmasaydı:** 3 bilet sınıfı × 2³ ekstra kombinasyonu = **24 sınıf** gerekirdi (ya da üst sınıfta `has...` bayrakları ve her yeni ekstrada üst sınıfı değiştirmek).
- **Çözüm:** Her ekstra bileti sarmalar ve fiyata kendi katkısını ekler (`EkstraDekorator`, `Bilet`'i uygular **ve** içinde bir `Bilet` tutar). Devretme `by` kısayoluyla değil, her metotta **açıkça** yazılmıştır.
- **Bilinen bedel:** Sarmalanan nesnenin kimliği gizlenir (`b is EkonomiBilet` yanlış olur); bu yüzden `temelBilet()` eklenmiştir.

```mermaid
classDiagram
    class Bilet {
        <<interface>>
    }
    class TemelBilet {
        <<sealed>>
    }
    class EkstraDekorator {
        <<abstract>>
        +Bilet sarilan
    }
    class EkBagaj
    class OncelikliBinis
    class SicakYemek
    Bilet <|.. TemelBilet
    Bilet <|.. EkstraDekorator
    EkstraDekorator o-- Bilet : sarar
    EkstraDekorator <|-- EkBagaj
    EkstraDekorator <|-- OncelikliBinis
    EkstraDekorator <|-- SicakYemek
```

```kotlin
abstract class EkstraDekorator(val sarilan: Bilet) : Bilet {
    protected abstract val ad: String
    protected abstract val fiyatlar: Map<Rota, Double>

    override fun aciklama(): String = "${sarilan.aciklama()} + $ad"
    override fun fiyat(): Double = sarilan.fiyat() + fiyatlar.getValue(rota())
    override fun rota(): Rota = sarilan.rota()               // delege
    override fun iadeOrani(): Double = sarilan.iadeOrani()   // delege
    override fun temelBilet(): TemelBilet = sarilan.temelBilet()  // delege
    override fun toString(): String = biletMetni(this)
}

class EkBagaj(bilet: Bilet) : EkstraDekorator(bilet) {          // ConcreteDecorator
    override val ad = "Ek Bagaj"
    override val fiyatlar = mapOf(Rota.YURTICI to 300.0, Rota.YURTDISI to 600.0)
}
```

**Test:** `DecoratorTest`, `DecoratorYapisiTest`

## 3. State

- **Sorun:** Rezervasyonda geçerli işlemler duruma göre değişir ("ödenmemiş bilete check-in yapılamaz", "iptalden sonra ödeme yapılamaz").
- **Kalıp olmasaydı:** `ode`, `checkIn`, `iptal` metotlarının her birinde `if (durum == ...)` blokları olurdu; yeni durum eklemek tüm metotları değiştirirdi.
- **Çözüm:** Her durumun davranışı kendi sınıfındadır; geçersiz işlem açıklayıcı bir hata verir. Durumlar bilerek `object` değil sınıftır (Singleton iddiası yoktur).

```mermaid
stateDiagram-v2
    [*] --> Opsiyonlu
    Opsiyonlu --> Odendi : ode
    Opsiyonlu --> Iptal : iptal
    Odendi --> CheckInYapildi : checkIn
    Odendi --> Iptal : iptal, iade hesaplanir
    CheckInYapildi --> [*]
    Iptal --> [*]
```

```kotlin
abstract class RezervasyonDurumu {                      // State
    abstract val ad: String
    abstract fun ode(rez: Rezervasyon)
    abstract fun checkIn(rez: Rezervasyon)
    abstract fun iptal(rez: Rezervasyon)

    protected fun hata(islem: String, ipucu: String? = null): Nothing {
        val ek = if (ipucu != null) " ($ipucu)" else ""
        throw GecersizIslemHatasi("Rezervasyon '$ad' durumunda olduğu için $islem yapılamaz$ek")
    }
}

class Odendi : RezervasyonDurumu() {                    // ConcreteState
    override val ad = "Ödendi"
    override fun ode(rez: Rezervasyon) = hata("ödeme", "bu rezervasyon zaten ödendi")
    override fun checkIn(rez: Rezervasyon) = rez.durumDegistir(CheckInYapildi())
    override fun iptal(rez: Rezervasyon) {
        rez.iadeTutari = rez.odenecekTutar() * rez.bilet.iadeOrani()
        rez.durumDegistir(Iptal())
    }
}
```

**Test:** `StateObserverStrategyTest`, `StateYapisiTest`

## 4. Observer

- **Sorun:** Durum değişince e-posta, SMS ve log tetiklenir.
- **Kalıp olmasaydı:** Bu kod `Rezervasyon` içinde olurdu; her yeni bildirim kanalı bu sınıfı değiştirirdi.
- **Çözüm:** `Rezervasyon` yalnızca olay yayınlar, abonelerin somut sınıflarını bilmez. Yeni kanal = yeni bir `Gozlemci` sınıfı. Gözlemci listesi bildirim sırasında kopyalanır (bildirim sırasında abonelik değişebilir).

```mermaid
classDiagram
    class Konu {
        <<interface>>
        +aboneOl(g)
        +aboneliktenCik(g)
        +bildir(olay)
    }
    class TemelKonu
    class Rezervasyon
    class Gozlemci {
        <<interface>>
        +guncelle(olay)
    }
    class EpostaGozlemcisi
    class SmsGozlemcisi
    class LogGozlemcisi
    Konu <|.. TemelKonu
    TemelKonu <|-- Rezervasyon
    TemelKonu o-- Gozlemci : abone listesi
    Gozlemci <|.. EpostaGozlemcisi
    Gozlemci <|.. SmsGozlemcisi
    Gozlemci <|.. LogGozlemcisi
```

```kotlin
interface Konu {                                        // Subject (arayüz)
    fun aboneOl(g: Gozlemci)
    fun aboneliktenCik(g: Gozlemci)
    fun bildir(olay: RezervasyonOlayi)
}

open class TemelKonu : Konu {
    private val gozlemciler = mutableListOf<Gozlemci>()

    override fun aboneOl(g: Gozlemci) { gozlemciler.add(g) }
    override fun aboneliktenCik(g: Gozlemci) { gozlemciler.remove(g) }
    override fun bildir(olay: RezervasyonOlayi) {
        for (g in gozlemciler.toList()) g.guncelle(olay)   // liste kopyası: bildirim sırasında abonelik değişebilir
    }
}

fun durumDegistir(yeni: RezervasyonDurumu) {
    val eski = durum.ad
    durum = yeni
    bildir(RezervasyonOlayi(pnr, eski, yeni.ad))           // Observer tetiklenir
}
```

**Test:** `StateObserverStrategyTest`, `ObserverYapisiTest`

## 5. Adapter

- **Sorun:** Dil modeli servisinin arayüzü uygulamanın beklediğinden farklı; sağlayıcı değişebilir; testte gerçek servise ve anahtara gerek duyulmamalı.
- **Kalıp olmasaydı:** Uygulama doğrudan Gemini'nin HTTP biçimine bağlanırdı; sağlayıcı değişince ve testte uygulamanın her yeri etkilenirdi.
- **Çözüm:** Uygulama yalnızca `LLMIstemcisi` arayüzünü bilir. `GeminiAdapter` Gemini'yi bu arayüze uyarlar; `SahteLLM` aynı arayüzle anahtarsız simülasyon sağlar. Ağ erişimi ayrıca `HttpGonderici` arkasındadır (masaüstü JVM'de ve Android'de `HttpURLConnection`).

```mermaid
classDiagram
    class LLMIstemcisi {
        <<interface>>
        +yanitUret(istem) String
    }
    class GeminiAdapter
    class SahteLLM
    class HttpGonderici {
        <<interface>>
        +gonder(url, govde, basliklar, zamanAsimiMs) String
    }
    class JvmHttpGonderici
    class GeminiRestApi {
        <<external>>
    }
    LLMIstemcisi <|.. GeminiAdapter
    LLMIstemcisi <|.. SahteLLM
    GeminiAdapter --> HttpGonderici : kullanir
    HttpGonderici <|.. JvmHttpGonderici
    JvmHttpGonderici ..> GeminiRestApi : HTTP istegi
```

```kotlin
interface LLMIstemcisi {                                // Target
    fun yanitUret(istem: String): String
}

override fun yanitUret(istem: String): String {
    val govde = jsonYaz(mapOf(
        "contents" to listOf(mapOf("parts" to listOf(mapOf("text" to istem)))),
        "generationConfig" to mapOf("responseMimeType" to "application/json"),
    ))
    val basliklar = mapOf("Content-Type" to "application/json", "x-goog-api-key" to anahtar)
    val ham = try {
        gonderici.gonder("$temelUrl/$model:generateContent", govde, basliklar, zamanAsimiMs)
    } catch (e: HttpDurumHatasi) {
        if (e.kod in GECICI_KODLAR) throw LLMGeciciHatasi("HTTP ${e.kod}", e)
        throw LLMHatasi("HTTP ${e.kod}", e)
    } catch (e: IOException) {
        throw LLMGeciciHatasi(e.message ?: "ağ hatası", e)
    }
    return yanitMetni(ham)
}
```

**Test:** `AdapterTest` (HTTP katmanı yerel bir sunucuya karşı denenir), `AdapterVeLLMDecoratorYapisiTest`

## 6. Decorator (LLM için, ikinci kullanım)

- **Sorun:** Model çağrısı ağ hatası verebilir, aynı soru tekrar sorulabilir, çağrılar izlenmelidir.
- **Çözüm:** Tekrar deneme, önbellek ve log katmanları modeli sarmalar. **Sıra önemlidir:** `LogLLM(OnbellekliLLM(TekrarDeneyenLLM(model)))`; önbellek dışarıda olduğu için önbellekten gelen yanıtta retry ve ağ çağrısı hiç yapılmaz.

```mermaid
classDiagram
    class LLMIstemcisi {
        <<interface>>
    }
    class LLMDekoratoru {
        <<abstract>>
        +LLMIstemcisi sarilan
    }
    class GeminiAdapter
    class TekrarDeneyenLLM
    class OnbellekliLLM
    class LogLLM
    LLMIstemcisi <|.. GeminiAdapter
    LLMIstemcisi <|.. LLMDekoratoru
    LLMDekoratoru o-- LLMIstemcisi : sarar
    LLMDekoratoru <|-- TekrarDeneyenLLM
    LLMDekoratoru <|-- OnbellekliLLM
    LLMDekoratoru <|-- LogLLM
```

```kotlin
abstract class LLMDekoratoru(val sarilan: LLMIstemcisi) : LLMIstemcisi

class TekrarDeneyenLLM(                                                            // ConcreteDecorator
    llm: LLMIstemcisi,
    private val deneme: Int = 3,
    private val beklemeMs: Long = 500,
    private val uyku: (Long) -> Unit = { Thread.sleep(it) },
    private val yazici: Yazici = STDERR_YAZICI,
) : LLMDekoratoru(llm) {
    override fun yanitUret(istem: String): String {
        for (i in 0 until deneme) {
            try {
                return sarilan.yanitUret(istem)
            } catch (e: LLMGeciciHatasi) {
                if (i == deneme - 1) throw e
                yazici("Geçici hata (${e.message}), yeniden deneniyor ${i + 1}/${deneme - 1}")
                uyku(beklemeMs * (1L shl i))
            }
        }
        throw IllegalStateException("ulaşılamaz")
    }
}
```

**Test:** `LLMDecoratorTest`, `AdapterVeLLMDecoratorYapisiTest`

## 7. Chain of Responsibility

- **Sorun:** Model çıktısına güvenilemez: bozuk JSON, olmayan sefer, geçersiz seçenek, talimat değiştirme (prompt injection) denemeleri.
- **Kalıp olmasaydı:** Tek büyük doğrulama fonksiyonu ve içinde `if` yığını olurdu; yeni kural eklemek o fonksiyonu değiştirirdi.
- **Çözüm:** Her kural zincirde ayrı bir halkadır; ihlalde zincir durur. Yeni kural = yeni halka. Model yalnızca **öneri** üretir; kullanıcı onayı olmadan işlem yapılmaz.

```mermaid
classDiagram
    class Dogrulayici {
        <<abstract>>
        +Dogrulayici sonraki
        +sonrakiAta(sonraki) Dogrulayici
        +isle(istek) Map
        #dogrula(istek)
    }
    class SemaDogrulayici
    class SeferDogrulayici
    class SecenekDogrulayici
    class RezervasyonAsistani
    Dogrulayici o-- Dogrulayici : sonraki
    Dogrulayici <|-- SemaDogrulayici
    Dogrulayici <|-- SeferDogrulayici
    Dogrulayici <|-- SecenekDogrulayici
    RezervasyonAsistani ..> Dogrulayici : zinciri kullanir
```

```kotlin
abstract class Dogrulayici {                                    // Handler
    var sonraki: Dogrulayici? = null
        private set

    fun sonrakiAta(sonraki: Dogrulayici): Dogrulayici {
        this.sonraki = sonraki
        return sonraki
    }

    fun isle(istek: Map<String, Any?>): Map<String, Any?> {
        dogrula(istek)                                          // ihlalde istisna: zincir durur
        return sonraki?.isle(istek) ?: istek
    }

    protected abstract fun dogrula(istek: Map<String, Any?>)
}

class SeferDogrulayici(private val seferler: SeferDeposu) : Dogrulayici() {   // ConcreteHandler
    override fun dogrula(istek: Map<String, Any?>) {
        val no = istek["sefer_no"] as String
        try {
            seferler.bul(no)
        } catch (e: KayitBulunamadi) {
            throw GecersizModelCiktisi("Model olmayan bir sefer üretti: $no")
        }
    }
}
```

**Test:** `ZincirVeAsistanTest`, `ChainOfResponsibilityYapisiTest`

## 8. Strategy → fonksiyon tipi (dile gömülü, 1/2)

Klasik Strategy'de `IndirimStrategy` arayüzü ve her indirim için bir sınıf gerekirdi. Kotlin'de fonksiyonlar birinci sınıf olduğu için strateji `(Double) -> Double` tipinde bir fonksiyondur. **Roller:** Strategy = `IndirimStratejisi`, ConcreteStrategy = `INDIRIMLER` içindeki lambda'lar, Context = `Rezervasyon.odenecekTutar()`.

```mermaid
flowchart LR
    R["Rezervasyon.odenecekTutar()"] -->|indirimKodu| H["INDIRIMLER haritasi"]
    H --> A["yok: f"]
    H --> B["ogrenci: f x 0.85"]
    H --> C["sadakat: f x 0.90"]
    H --> D["kampanya: f - 200"]
```

```kotlin
typealias IndirimStratejisi = (Double) -> Double

val INDIRIMLER: MutableMap<String, IndirimStratejisi> = mutableMapOf(
    "yok" to { f -> f },
    "ogrenci" to { f -> f * 0.85 },
    "sadakat" to { f -> f * 0.90 },
    "kampanya" to { f -> maxOf(f - 200, 0.0) },
)

fun odenecekTutar(): Double = INDIRIMLER.getValue(indirimKodu).invoke(bilet.fiyat())   // Strategy
```

**Test:** `DileGomuluKarsiliklarTest`, `StateObserverStrategyTest`

## 9. Visitor → sealed class + when (dile gömülü, 2/2)

Klasik Visitor'da her bilet sınıfına `accept()` ve bir Visitor sınıfına `visit*()` metotları gerekirdi. `TemelBilet` bir **sealed class** olduğu için `when` tüm alt sınıfları eşler ve **derleyici hiçbir türün unutulmadığını denetler**.

```mermaid
flowchart TD
    E["eBiletMetni(bilet)"] --> W{"when bilet.temelBilet()"}
    W --> B["BusinessBilet: Lounge dahil"]
    W --> P["PromosyonBilet: degisiklik ve iade yok"]
    W --> K["EkonomiBilet: degisiklik ucretli"]
```

```kotlin
fun eBiletMetni(bilet: Bilet): String {
    val not = when (bilet.temelBilet()) {
        is BusinessBilet -> "Lounge erişimi dahil, ücretsiz değişiklik"
        is PromosyonBilet -> "Değişiklik ve iade yapılamaz"
        is EkonomiBilet -> "Değişiklik ücrete tabidir"
    }
    return "E-BİLET | ${bilet.aciklama()} | $not"
}
```

**Test:** `DileGomuluKarsiliklarTest`, `EBiletVeServisTest`

## 10. Singleton

- **Sorun:** PNR numaraları uygulama genelinde **benzersiz** olmalıdır.
- **Kalıp olmasaydı:** Birden çok üretici nesnesi olsaydı her biri `PNR0001`'den başlar ve çakışan numaralar çıkardı; benzersizlik, her yerin aynı üreticiyi kullanmasına güvenmeye bağlı kalırdı.
- **Çözüm:** `PnrUretici` tek bir örneğe sahiptir: özel kurucu dışarıdan örnek yaratmayı engeller, `ornegiAl()` tek erişim noktasıdır ve örnek **çift kontrollü kilitleme** ile (çok iş parçacıklı kullanımda da tek kalacak şekilde) ilk çağrıda yaratılır. Sayaç `AtomicInteger` ile korunur.
- **Neden Kotlin'in `object` kısayolu değil?** `object` ve `by lazy` Singleton'ın **dile gömülü** karşılığıdır. Dile gömülü karşılıklar en fazla iki kalıp için kullanılabildiğinden (Strategy ve Visitor) Singleton **klasik biçimde elle** yazılmıştır. `companion object` yalnızca Kotlin'de `static` üyenin karşılığıdır; örneğin yaratılması ve tekliği açıkça yazılı mantıkla yönetilir.
- **Bilinen bedel:** Singleton küresel durumdur; testlerde sıfırlanamaz. Bu yüzden testler belirli bir PNR değerini değil, **benzersizliği** sınar.

```mermaid
classDiagram
    class PnrUretici {
        -PnrUretici ornek$
        -AtomicInteger sayac
        -PnrUretici()
        +ornegiAl() PnrUretici$
        +yeniPnr() String
    }
    class Rezervasyon
    Rezervasyon ..> PnrUretici : PNR alir
```

```kotlin
class PnrUretici private constructor() {
    private val sayac = AtomicInteger(0)

    /** Her çağrıda yeni ve benzersiz bir PNR döndürür (çok iş parçacıklı kullanıma uygundur). */
    fun yeniPnr(): String = "PNR" + sayac.incrementAndGet().toString().padStart(4, '0')

    companion object {
        @Volatile
        private var ornek: PnrUretici? = null

        /** Tek örneğe erişim noktası: örnek ilk çağrıda yaratılır, sonra hep aynısı döner. */
        fun ornegiAl(): PnrUretici =
            ornek ?: synchronized(this) {
                ornek ?: PnrUretici().also { ornek = it }
            }
    }
}

init {
    require(indirimKodu in INDIRIMLER) { "Bilinmeyen indirim: $indirimKodu. Geçerli indirimler: ${INDIRIMLER.keys.joinToString(", ")}" }
    pnr = PnrUretici.ornegiAl().yeniPnr()                   // Singleton: benzersiz PNR
}
```

**Test:** `SingletonTest` (aynı örnek, özel kurucu, çok iş parçacıklı benzersizlik)

## 11. Command

- **Sorun:** Ödeme, check-in ve iptal gibi işlemlerin **kaydı tutulmalı** ve yanlışlıkla yapılan son işlem **geri alınabilmelidir**.
- **Kalıp olmasaydı:** Servis `rezervasyon.ode()` gibi doğrudan çağrılar yapardı; geri alma için işlem öncesi durumu tutan, her işlem türüne özel dağınık kod yazılırdı; yeni bir işlem eklemek servisi değiştirirdi.
- **Çözüm:** Her işlem bir **komut nesnesidir** (`calistir`, `geriAl`). `RezervasyonServisi` komutları oluşturur (Client), `IslemYoneticisi` onları çalıştırıp geçmişe yazar (Invoker) ve son işlemi geri alır. Yönetici hangi somut komutun çalıştığını bilmez, yalnızca `Komut` arayüzünü tanır. Geçersiz bir işlem (ör. ödemeden check-in) istisna fırlattığı için geçmişe **yazılmaz**.
- **Observer ile birlikte çalışır:** Geri alma da durum değişikliğidir, bu yüzden e-posta/SMS/log gözlemcileri bilgilendirilir.
- **Sınır:** Yalnızca `IslemYoneticisi` üzerinden yapılan işlemler geri alınır.

```mermaid
classDiagram
    class Komut {
        <<interface>>
        +String aciklama
        +calistir()
        +geriAl()
    }
    class RezervasyonKomutu {
        <<abstract>>
        #uygula()
    }
    class OdemeKomutu
    class CheckInKomutu
    class IptalKomutu
    class IslemYoneticisi {
        +calistir(komut)
        +sonIslemiGeriAl() Komut
        +gecmis() List
    }
    class Rezervasyon
    class RezervasyonServisi
    Komut <|.. RezervasyonKomutu
    RezervasyonKomutu <|-- OdemeKomutu
    RezervasyonKomutu <|-- CheckInKomutu
    RezervasyonKomutu <|-- IptalKomutu
    RezervasyonKomutu --> Rezervasyon : alici
    IslemYoneticisi o-- Komut : kayit
    RezervasyonServisi ..> IslemYoneticisi : kullanir
    RezervasyonServisi ..> OdemeKomutu : olusturur
```

```mermaid
sequenceDiagram
    actor Kullanici
    participant Servis as RezervasyonServisi
    participant Yonetici as IslemYoneticisi
    participant Komut as IptalKomutu
    participant Rez as Rezervasyon
    Kullanici->>Servis: iptal
    Servis->>Yonetici: calistir IptalKomutu
    Yonetici->>Komut: calistir - onceki durum saklanir
    Komut->>Rez: iptal
    Kullanici->>Servis: sonIslemiGeriAl
    Servis->>Yonetici: sonIslemiGeriAl
    Yonetici->>Komut: geriAl
    Komut->>Rez: onceki durum ve iade geri yuklenir
```

```kotlin
interface Komut {                                       // Command
    val aciklama: String
    fun calistir()
    fun geriAl()
}

abstract class RezervasyonKomutu(protected val rezervasyon: Rezervasyon) : Komut {
    private var oncekiDurum: RezervasyonDurumu? = null
    private var oncekiIade: Double = 0.0

    protected abstract fun uygula()

    final override fun calistir() {
        oncekiDurum = rezervasyon.durum
        oncekiIade = rezervasyon.iadeTutari
        uygula()            // geçersiz işlemde istisna fırlar; yönetici böyle bir komutu geçmişe yazmaz
    }

    final override fun geriAl() {
        val onceki = oncekiDurum ?: throw IllegalStateException("Komut henüz çalıştırılmadı")
        rezervasyon.iadeTutari = oncekiIade
        rezervasyon.durumDegistir(onceki)               // Observer: geri alma da bildirilir
    }
}

class IptalKomutu(rezervasyon: Rezervasyon) : RezervasyonKomutu(rezervasyon) {             // ConcreteCommand
    override val aciklama: String get() = "İptal (${rezervasyon.pnr})"
    override fun uygula() = rezervasyon.iptal()
}

class IslemYoneticisi {
    private val kayit = ArrayDeque<Komut>()

    fun calistir(komut: Komut) {
        komut.calistir()
        kayit.addLast(komut)
    }

    /** Son işlemi geri alır ve geri alınan komutu döndürür. */
    fun sonIslemiGeriAl(): Komut {
        val komut = kayit.removeLastOrNull() ?: throw GeriAlinacakIslemYok("Geri alınacak işlem yok")
        komut.geriAl()
        return komut
    }

    /** Yapılan işlemlerin açıklamaları (eskiden yeniye). */
    fun gecmis(): List<String> = kayit.map { it.aciklama }
}

    fun ode(pnr: String) = yonetici.calistir(OdemeKomutu(rezervasyonlar.bul(pnr)))
    fun checkIn(pnr: String) = yonetici.calistir(CheckInKomutu(rezervasyonlar.bul(pnr)))
    fun iptal(pnr: String) = yonetici.calistir(IptalKomutu(rezervasyonlar.bul(pnr)))

    /** Son işlemi geri alır; geri alınan işlemin açıklamasını döndürür. */
    fun sonIslemiGeriAl(): String = yonetici.sonIslemiGeriAl().aciklama

    /** Yapılan işlemlerin açıklamaları (eskiden yeniye). */
    fun islemGecmisi(): List<String> = yonetici.gecmis()

    fun eBilet(pnr: String): String = eBiletMetni(rezervasyonlar.bul(pnr).bilet)
}
```

**Test:** `KomutTest`, `KomutYapisiTest`, `GeriAlmaKonsolTest`

## Kalıplar birlikte nasıl çalışır?

Bir rezervasyon oluşturup ödeme yapıldığında kalıplar şu sırayla devreye girer:

```mermaid
sequenceDiagram
    actor Kullanici
    participant Servis as RezervasyonServisi
    participant Fabrika as BiletFabrikasi
    participant Dekorator as EkstraDekorator
    participant Rez as Rezervasyon
    participant Durum as RezervasyonDurumu
    participant Gozlemci as Gozlemciler
    Kullanici->>Servis: rezervasyonYap
    Servis->>Fabrika: biletSat - Factory Method
    Fabrika-->>Servis: EkonomiBilet
    Servis->>Dekorator: EkBagaj sarar - Decorator
    Servis->>Rez: Rezervasyon olusturulur
    Kullanici->>Servis: ode
    Servis->>Rez: ode
    Rez->>Durum: ode - State
    Durum->>Rez: durumDegistir Odendi
    Rez->>Gozlemci: guncelle - Observer
```

## Planlanan: hava durumu entegrasyonu

Hava durumu uygulaması (Open-Meteo, Jetpack Compose) bu alan katmanına bir **Adapter** ile bağlanacaktır. Var olan `WeatherRepository` değiştirilmez; alan katmanı yalnızca `HavaServisi` arayüzünü bilir.

```mermaid
flowchart TD
    UI["Compose ekranlari - planlanan"] --> VM["ViewModel"]
    VM --> HS["HavaServisi arayuzu - planlanan, domain"]
    HS --> AD["OpenMeteoAdapter - planlanan"]
    AD --> WR["WeatherRepository - mevcut hava uygulamasi"]
    VM --> RS["RezervasyonServisi - mevcut"]
    HS -. hava olayi .-> OBS["Gozlemciler: ekran, asistan, rotar riski"]
```

| Planlanan özellik | Kalıp | Çözeceği sorun |
|-------------------|-------|----------------|
| Hava servisini alan katmanına bağlama | Adapter | Alan katmanı Retrofit'e ve Android'e bağımlı olmaz, testte sahte hava kullanılır |
| Hava/uçuş olaylarını ekrana ve asistana iletme | Observer | Birden çok taraf aynı olaydan haberdar olur |
| Uçuş fazları (kalkış, seyir, iniş) | State | Faza göre davranış değişir |
| Hava koşuluna göre rötar riski | Strategy (fonksiyon tipi) | Risk hesabı koşula göre değişir |
| Koltuk türüne göre ücret | Decorator | Mevcut bilet zincirine yeni ekstra eklenir |

## Yeni kalıp eklerken izlenecek yol

Her kalıp **gerçek bir sorunu çözmeli** ve kaldırıldığında tasarımı değiştirmelidir; yalnızca sayı için kalıp eklenmez. Derste işlenen yeni kalıplar için projedeki doğal yerler:

| Kalıp | Projedeki doğal yeri | Çözeceği gerçek sorun | Ekleneceği yer |
|-------|----------------------|------------------------|----------------|
| Abstract Factory | Hava durumuna göre arayüz teması ailesi (arka plan, ikon seti, renk paleti, metin tonu) | Hava türüne göre parçalar birbiriyle tutarsız karışmasın | `domain/tema/` |
| Command (genişletme) | Asistanın araçları (hava sorgula, alternatif sefer bul): rezervasyon komutları zaten yazılıdır, araçlar aynı `Komut` arayüzüne eklenebilir | Araç eklemek asistanı değiştirmesin | `ai/araclar/` |
| Template Method | Uçuş simülasyonu adımları (başlat, ilerle, olay işle) | Ortak akış sabit, uçuş türüne göre adımlar değişir | `domain/ucus/` |
| Facade | `UcusSimulasyonu`: State, Observer ve hava servisini tek girişte toplama | Arayüz katmanı birçok alt sistemi bilmek zorunda kalmasın | `domain/ucus/` |
| Proxy | Hava servisine önbellekli/denetimli erişim | Aynı şehir için tekrar tekrar ağ çağrısı yapılmasın | `data` (Android) |
| Composite | Aktarmalı yolculuk (birden çok sefer tek bilet gibi fiyatlanır) | Tek sefer ve sefer grubu aynı şekilde işlensin | `domain/` |

## Tasarım kararları ve bilinen sınırlar

- `Rezervasyon` üç rol üstlenir (State'te Context, Observer'da ConcreteSubject, Strategy'de Context); her rolün tipi ayrıdır (`RezervasyonDurumu`, `Konu`, `IndirimStratejisi`).
- `INDIRIMLER` değiştirilebilir bir üst düzey haritadır (yeni indirim eklemek için); küresel durum olduğundan testlerde eklenip geri alınır.
- Observer **eşzamanlıdır** ve gözlemci çağrı sırası garanti edilmez.
- Veriler bellekte tutulur (kalıcılık yoktur).
- Alan katmanı Android'e ait hiçbir şey içermez; bu sayede aynen Android modülüne taşınabilir.
- Canlı Gemini çağrısı testlerde yoktur; HTTP katmanı yerel bir sunucuya karşı denenir.
- Singleton küresel durumdur ve testlerde sıfırlanamaz; testler bu yüzden PNR'nin benzersizliğini sınar, belirli bir numarayı varsaymaz.
- Geri alma yalnızca `IslemYoneticisi` üzerinden yapılan işlemleri kapsar; doğrudan `Rezervasyon` üzerinde yapılan işlemler geçmişe yazılmaz.
