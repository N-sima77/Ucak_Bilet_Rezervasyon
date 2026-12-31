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
| 8 | [Strategy](#8-strategy) | Davranışsal | İndirim algoritmalarının çalışma zamanında değişmesi | [`Indirimler.kt`](../src/main/kotlin/ucak/domain/Indirimler.kt) |
| 9 | [Visitor](#9-visitor) | Davranışsal | Bilet türüne göre değişen işlemler (e-bilet notu, bagaj hakkı) | [`Ziyaretciler.kt`](../src/main/kotlin/ucak/domain/Ziyaretciler.kt) |
| 10 | [Singleton](#10-singleton) | Yaratımsal | PNR numaralarının uygulama genelinde benzersizliği | [`PnrUretici.kt`](../src/main/kotlin/ucak/domain/PnrUretici.kt) |
| 11 | [Command](#11-command) | Davranışsal | İşlemlerin kaydı ve son işlemi geri alma | [`Komutlar.kt`](../src/main/kotlin/ucak/domain/Komutlar.kt) |
| 12 | [Facade](#12-facade) | Yapısal | Arayüzün iki alt sistemi tanımak ve sıralamak zorunda kalması | [`UcakBiletiSistemi.kt`](../src/main/kotlin/ucak/services/UcakBiletiSistemi.kt) |
| 13 | [Composite](#13-composite) | Yapısal | Tek rezervasyon ve rezervasyon grubunu aynı şekilde işleme | [`RezervasyonBileseni.kt`](../src/main/kotlin/ucak/domain/RezervasyonBileseni.kt) |

Üç GoF grubunun (yaratımsal, yapısal, davranışsal) hepsinden kalıp vardır: toplam **12 farklı GoF kalıbı** (Decorator iki yerde kullanılmıştır). **Hiçbir kalıp dile gömülü karşılıkla yazılmamıştır:** tüm roller açık sınıf ve arayüzlerle karşılanır (Python sürümünde Strategy `lambda` ve Visitor `match-case` ile yazılmıştı; Kotlin sürümünde ikisi de klasik biçime çevrilmiştir).

**Kalıp sayısına dahil edilmeyenler:** Kotlin'in ve çerçevelerin hazır sunduğu yapılar (`StateFlow`, `LiveData`, `Delegates.observable`, `ViewModel`, `by` ile sınıf delegasyonu, `object`) bilerek kullanılmamıştır; sayılan kalıplar elle yazılmıştır.

**Kalıp iddia edilmeyen fonksiyon tipli parametreler:** `Yazici` (çıktı yazıcısı), `HttpGonderici` (ağ erişimi), `uyku`, `ortam` ve `girdi` yalnızca **bağımlılık enjeksiyonu** içindir: dış dünyaya (konsol, ağ, zaman, ortam değişkenleri) erişimi dışarıdan verilebilir kılar ve testlerde sahtesi kullanılır. Bunlar için kalıp iddiası yoktur; yalnızca bağımlılık enjeksiyonudur. Kalıpların kendisi (ör. Strategy'nin `IndirimStratejisi`'si) fonksiyon tipi değil, açık arayüz ve sınıflarla yazılmıştır.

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
| Strategy | Strategy: `IndirimStratejisi` · ConcreteStrategy: `IndirimsizStrateji`, `OgrenciIndirimi`, `SadakatIndirimi`, `KampanyaIndirimi` · Context: `Rezervasyon` |
| Visitor | Visitor: `BiletZiyaretcisi` · ConcreteVisitor: `EBiletNotuZiyaretcisi`, `UcretsizBagajZiyaretcisi` · Element: `Bilet` (`kabulEt`) · ConcreteElement: `EkonomiBilet`, `BusinessBilet`, `PromosyonBilet` · Client: `eBiletMetni` |
| Singleton | Singleton: `PnrUretici` (özel kurucu, `ornegiAl()` erişim noktası) · İstemci: `Rezervasyon` |
| Command | Command: `Komut` · ConcreteCommand: `OdemeKomutu`, `CheckInKomutu`, `IptalKomutu` · Receiver: `Rezervasyon` · Invoker: `IslemYoneticisi` · Client: `RezervasyonServisi` |
| Facade | Facade: `UcakBiletiSistemi` · Alt sistemler: `RezervasyonServisi`, `RezervasyonAsistani` · Client: `Konsol` |
| Composite | Component: `RezervasyonBileseni` · Leaf: `Rezervasyon` · Composite: `RezervasyonGrubu` · Client: `RezervasyonServisi`, `UcakBiletiSistemi` |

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

## 8. Strategy

- **Sorun:** İndirim hesabı (öğrenci, sadakat, kampanya) türe göre değişen bir **algoritmadır**; yeni kampanyalar ve yolcu türleri sürekli eklenir.
- **Kalıp olmasaydı:** `odenecekTutar` içinde indirim türüne göre bir `if/else` zinciri olurdu; her yeni indirim bu metodu değiştirirdi.
- **Çözüm:** Her indirim türü `IndirimStratejisi` arayüzünü uygulayan ayrı bir sınıftır. `Rezervasyon` (Context) hangi indirimin uygulandığını bilmez, seçili stratejiye **devreder**. Strateji çalışma zamanında `indirimDegistir` ile değiştirilebilir (yalnızca ödemeden önce). Yeni indirim = yeni bir sınıf ve kayda bir satır.
- **Python sürümünden fark:** Python'da bu kalıp `lambda` ile (dile gömülü) yazılmıştı; Kotlin sürümünde roller açık sınıflarla karşılanır.

```mermaid
classDiagram
    class IndirimStratejisi {
        <<interface>>
        +uygula(tutar) Double
    }
    class IndirimsizStrateji
    class OgrenciIndirimi
    class SadakatIndirimi
    class KampanyaIndirimi
    class Rezervasyon {
        +odenecekTutar() Double
        +indirimDegistir(yeniKod)
    }
    IndirimStratejisi <|.. IndirimsizStrateji
    IndirimStratejisi <|.. OgrenciIndirimi
    IndirimStratejisi <|.. SadakatIndirimi
    IndirimStratejisi <|.. KampanyaIndirimi
    Rezervasyon ..> IndirimStratejisi : devreder
```

```kotlin
interface IndirimStratejisi {                           // Strategy
    fun uygula(tutar: Double): Double
}

class OgrenciIndirimi : IndirimStratejisi {             // ConcreteStrategy
    override fun uygula(tutar: Double): Double = tutar * 0.85
}

fun odenecekTutar(): Double = INDIRIMLER.getValue(indirimKodu).uygula(bilet.fiyat())

fun indirimDegistir(yeniKod: String) {
    require(yeniKod in INDIRIMLER) { "Bilinmeyen indirim: $yeniKod. Geçerli indirimler: ${INDIRIMLER.keys.joinToString(", ")}" }
    if (durum !is Opsiyonlu) {
        throw GecersizIslemHatasi("Rezervasyon '${durum.ad}' durumunda olduğu için indirim değiştirilemez (yalnızca ödemeden önce değiştirilebilir)")
    }
    indirimKodu = yeniKod
}
```

**Test:** `StrategyAcikTest`, `StateObserverStrategyTest`

## 9. Visitor

- **Sorun:** Bilet türüne göre değişen birden çok işlem var (e-bilet notu, ücretsiz bagaj hakkı) ve yenileri gelecek (iade yüzdesi, lounge hakkı...).
- **Kalıp olmasaydı:** Her yeni işlem için tüm bilet sınıflarına yeni bir metot eklemek ya da bilet türünü `is` ile sorgulayan dağınık kod yazmak gerekirdi.
- **Çözüm:** Bilet sınıfları yalnızca `kabulEt` metodunu bilir ve ziyaretçiyi **kendi türüne uygun** `ziyaretEt` ile çağırır (çift gönderim). Her işlem ayrı bir `BiletZiyaretcisi` sınıfıdır. Dekoratörler `kabulEt`'i sarmaladıkları bilete **açıkça** devreder; ziyaretçi her zaman gerçek bilet türünü görür.
- **Bedel:** Yeni bir **bilet türü** eklenirse tüm ziyaretçilere yeni bir `ziyaretEt` eklemek gerekir; derleyici bunu zorlar.
- **Python sürümünden fark:** Python'da bu kalıp `match-case` ile (dile gömülü) yazılmıştı; Kotlin sürümünde `Visitor`, `Element` ve `ConcreteVisitor` rolleri açık tiplerle karşılanır.

```mermaid
classDiagram
    class Bilet {
        <<interface>>
        +kabulEt(ziyaretci) T
    }
    class TemelBilet {
        <<sealed>>
    }
    class EkonomiBilet
    class BusinessBilet
    class PromosyonBilet
    class BiletZiyaretcisi {
        <<interface>>
        +ziyaretEt(EkonomiBilet) T
        +ziyaretEt(BusinessBilet) T
        +ziyaretEt(PromosyonBilet) T
    }
    class EBiletNotuZiyaretcisi
    class UcretsizBagajZiyaretcisi
    Bilet <|.. TemelBilet
    TemelBilet <|-- EkonomiBilet
    TemelBilet <|-- BusinessBilet
    TemelBilet <|-- PromosyonBilet
    BiletZiyaretcisi <|.. EBiletNotuZiyaretcisi
    BiletZiyaretcisi <|.. UcretsizBagajZiyaretcisi
    TemelBilet ..> BiletZiyaretcisi : kabulEt cagirir
```

```kotlin
interface BiletZiyaretcisi<T> {                         // Visitor
    fun ziyaretEt(bilet: EkonomiBilet): T
    fun ziyaretEt(bilet: BusinessBilet): T
    fun ziyaretEt(bilet: PromosyonBilet): T
}

class EBiletNotuZiyaretcisi : BiletZiyaretcisi<String> {        // ConcreteVisitor
    override fun ziyaretEt(bilet: EkonomiBilet): String = "Değişiklik ücrete tabidir"
    override fun ziyaretEt(bilet: BusinessBilet): String = "Lounge erişimi dahil, ücretsiz değişiklik"
    override fun ziyaretEt(bilet: PromosyonBilet): String = "Değişiklik ve iade yapılamaz"
}

override fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T = ziyaretci.ziyaretEt(this)       // ConcreteElement

override fun <T> kabulEt(ziyaretci: BiletZiyaretcisi<T>): T = sarilan.kabulEt(ziyaretci)   // delege (Visitor)

fun eBiletMetni(bilet: Bilet): String {
    val not = bilet.kabulEt(EBiletNotuZiyaretcisi())
    val bagaj = bilet.kabulEt(UcretsizBagajZiyaretcisi())
    return "E-BİLET | ${bilet.aciklama()} | $not | Ücretsiz bagaj: $bagaj kg"
}
```

**Test:** `VisitorAcikTest`, `EBiletVeServisTest`

## 10. Singleton

- **Sorun:** PNR numaraları uygulama genelinde **benzersiz** olmalıdır.
- **Kalıp olmasaydı:** Birden çok üretici nesnesi olsaydı her biri `PNR0001`'den başlar ve çakışan numaralar çıkardı; benzersizlik, her yerin aynı üreticiyi kullanmasına güvenmeye bağlı kalırdı.
- **Çözüm:** `PnrUretici` tek bir örneğe sahiptir: özel kurucu dışarıdan örnek yaratmayı engeller, `ornegiAl()` tek erişim noktasıdır ve örnek **çift kontrollü kilitleme** ile (çok iş parçacıklı kullanımda da tek kalacak şekilde) ilk çağrıda yaratılır. Sayaç `AtomicInteger` ile korunur.
- **Neden Kotlin'in `object` kısayolu değil?** `object` ve `by lazy` Singleton'ın **dile gömülü** karşılığıdır. Projede roller açık sınıflarla karşılandığı için Singleton da **klasik biçimde elle** yazılmıştır. `companion object` yalnızca Kotlin'de `static` üyenin karşılığıdır; örneğin yaratılması ve tekliği açıkça yazılı mantıkla yönetilir.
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

## 12. Facade

- **Sorun:** Arayüz katmanı (konsol, ileride Android ekranları) iki ayrı alt sistemi tanımak ve doğru sırada çağırmak zorunda kalırdı: rezervasyon alt sistemi (fabrikalar, dekoratörler, State, Observer, Command, Composite, depolar) ve yapay zekâ alt sistemi (Adapter, Decorator zinciri, doğrulama zinciri, insan onayı).
- **Kalıp olmasaydı:** `Konsol` iki ayrı nesne alır, asistanla rezervasyon için üç ayrı çağrıyı (istek çıkar, özetle, onayla ve yap) kendisi sıralardı; Android ekranı ve ViewModel aynı kodu tekrar yazardı.
- **Çözüm:** `UcakBiletiSistemi` iki alt sistemi tek giriş noktasında toplar; `asistanlaRezervasyon` üç çağrıyı tek çağrıya indirir. Facade **iş kuralı içermez**, yalnızca devreder; alt sistemler Facade'i bilmez.
- **`RezervasyonServisi` neden Facade değil?** O, tek bir alt sistemin (rezervasyon) iş akışıdır. Facade iki ayrı alt sistemi birleştirir ve `Konsol` bunların hiçbirini doğrudan tanımaz (bu, yapı testiyle doğrulanır).

```mermaid
classDiagram
    class UcakBiletiSistemi {
        +rezervasyonYap(yolcu, seferNo, sinif) Rezervasyon
        +ode(pnr)
        +grupOlustur(ad, pnrler) RezervasyonGrubu
        +asistanlaRezervasyon(yolcu, metin, onayVer) Rezervasyon
    }
    class RezervasyonServisi
    class RezervasyonAsistani
    class Konsol
    Konsol --> UcakBiletiSistemi : tek bagimlilik
    UcakBiletiSistemi --> RezervasyonServisi : alt sistem 1
    UcakBiletiSistemi --> RezervasyonAsistani : alt sistem 2
```

```mermaid
sequenceDiagram
    actor Kullanici
    participant Konsol
    participant Sistem as UcakBiletiSistemi
    participant Asistan as RezervasyonAsistani
    participant Servis as RezervasyonServisi
    Kullanici->>Konsol: serbest metin
    Konsol->>Sistem: asistanlaRezervasyon
    Sistem->>Asistan: istekCikar - adapter, decorator, zincir
    Sistem->>Konsol: onayVer ile ozet
    Konsol->>Kullanici: Onayliyor musunuz
    Kullanici->>Konsol: evet
    Sistem->>Asistan: rezervasyonYap onayli
    Asistan->>Servis: rezervasyonYap
```

```kotlin
class UcakBiletiSistemi(                                // Facade
    private val rezervasyonlar: RezervasyonServisi,     // alt sistem 1
    private val asistan: RezervasyonAsistani? = null,   // alt sistem 2 (kapalı olabilir)
) {
    val yapayZekaAcik: Boolean get() = asistan != null

fun asistanlaRezervasyon(yolcu: String, metin: String, onayVer: (String) -> Boolean): Rezervasyon {
    val a = asistan ?: throw AsistanKapali("Yapay zekâ asistanı şu anda kapalı")
    val istek = a.istekCikar(metin)
    val onay = onayVer(a.ozet(istek))
    return a.rezervasyonYap(yolcu, istek, onay)
}
```

**Test:** `FacadeTest`, `FacadeYapisiTest`

## 13. Composite

- **Sorun:** Aile veya kafile için birden çok rezervasyon birlikte ödenmeli, check-in yapılmalı veya iptal edilmeli; gruplar başka gruplar da içerebilmeli.
- **Kalıp olmasaydı:** İstemci "tek rezervasyon mu, grup mu?" diye ayıran `if` kontrolleri ve her işlem için döngüler yazardı; iç içe gruplar için özyinelemeli kod her istemcide tekrar edilirdi.
- **Çözüm:** `RezervasyonBileseni` ortak arayüzdür. `Rezervasyon` yaprak (Leaf), `RezervasyonGrubu` bileşiktir (Composite) ve işlemi çocuklarına yayar; istemci ikisine de aynı şekilde bakar. Grup işlemleri **"ya hep ya hiç"**tir: bir çocuk işlemi yapamazsa önceden yapılanlar Command'ın geri almasıyla geri alınır.
- **Koruma kuralları:** Bir grup kendini veya üstünü içeremez (döngü); aynı rezervasyon bir ağaçta iki kez bulunamaz.
- **Sınır:** Grup işlemleri `IslemYoneticisi` geçmişine yazılmaz; kendi içinde atomiktir.

```mermaid
classDiagram
    class RezervasyonBileseni {
        <<interface>>
        +String ad
        +toplamTutar() Double
        +ode()
        +checkIn()
        +iptal()
        +ozet(girinti) List
        +yapraklar() List
    }
    class Rezervasyon
    class RezervasyonGrubu {
        +ekle(cocuk)
        +cikar(cocuk) Boolean
    }
    class Komut {
        <<interface>>
    }
    RezervasyonBileseni <|.. Rezervasyon : yaprak
    RezervasyonBileseni <|.. RezervasyonGrubu : bilesik
    RezervasyonGrubu o-- RezervasyonBileseni : cocuklar
    RezervasyonGrubu ..> Komut : toplu islem ve geri alma
```

`--demo` çıktısından ağaç görünümü:

```text
[GRUP] Aile gezisi | 2 rezervasyon | toplam 3900.00 TL
  PNR0003 (Ali) | Ekonomi (Yurt içi) 1800.00 TL | Opsiyonlu
  PNR0004 (Veli) | Ekonomi + Ek Bagaj (Yurt içi) 2100.00 TL | Opsiyonlu
```

```kotlin
interface RezervasyonBileseni {                         // Component
    val ad: String
    fun toplamTutar(): Double
    fun ode()
    fun checkIn()
    fun iptal()

    /** Ağaç görünümü: her satır bir elemandır, alt elemanlar girintilidir. */
    fun ozet(girinti: String = ""): List<String>

    /** Bu elemanın altındaki tüm tekil rezervasyonlar (yapraklar). */
    fun yapraklar(): List<Rezervasyon>
}

private fun topluIslem(komutOlustur: (Rezervasyon) -> Komut) {
    val yapilanlar = mutableListOf<Komut>()
    try {
        for (yaprak in yapraklar()) {
            val komut = komutOlustur(yaprak)
            komut.calistir()
            yapilanlar.add(komut)
        }
    } catch (e: GecersizIslemHatasi) {
        yapilanlar.asReversed().forEach { it.geriAl() }
        throw GecersizIslemHatasi("Grup işlemi yapılamadı, önceki adımlar geri alındı: ${e.message}")
    }
}
```

**Test:** `CompositeTest`, `CompositeYapisiTest`, `GrupKonsolTest`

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
| Proxy | Hava servisine önbellekli/denetimli erişim | Aynı şehir için tekrar tekrar ağ çağrısı yapılmasın | `data` (Android) |

## Tasarım kararları ve bilinen sınırlar

- `Rezervasyon` birden çok kalıpta rol alır (State'te Context, Observer'da ConcreteSubject, Strategy'de Context, Composite'te Leaf, Command'da Receiver); her rolün tipi ayrıdır (`RezervasyonDurumu`, `Konu`, `IndirimStratejisi`, `RezervasyonBileseni`, `Komut`).
- `INDIRIMLER` strateji kayıt defteridir ve değiştirilebilir bir üst düzey haritadır (yeni indirim eklemek için); küresel durum olduğundan testlerde eklenip geri alınır.
- Observer **eşzamanlıdır** ve gözlemci çağrı sırası garanti edilmez.
- Veriler bellekte tutulur (kalıcılık yoktur).
- Alan katmanı Android'e ait hiçbir şey içermez; bu sayede aynen Android modülüne taşınabilir.
- Canlı Gemini çağrısı testlerde yoktur; HTTP katmanı yerel bir sunucuya karşı denenir.
- Singleton küresel durumdur ve testlerde sıfırlanamaz; testler bu yüzden PNR'nin benzersizliğini sınar, belirli bir numarayı varsaymaz.
- Geri alma yalnızca `IslemYoneticisi` üzerinden yapılan işlemleri kapsar; doğrudan `Rezervasyon` üzerinde yapılan işlemler geçmişe yazılmaz.
- Visitor'da yeni bir **işlem** eklemek kolaydır (yeni ziyaretçi); yeni bir **bilet türü** eklemek ise her ziyaretçiyi değiştirir. Bilet türleri az ve sabit, işlemler çok olduğu için bu denge bilinçli seçilmiştir.
- Facade iş kuralı içermez; alt sistemler doğrudan da kullanılabilir (testler ve demolar bunu yapar).
- Grup işlemleri kendi içinde atomiktir ama `IslemYoneticisi` geçmişine yazılmaz; `sonIslemiGeriAl` grup işlemini geri almaz.
