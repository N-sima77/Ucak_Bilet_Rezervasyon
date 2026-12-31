# Uçak Bileti Rezervasyon Sistemi · Kotlin sürümü

> **Tasarım Kalıpları** dersi dönem projesi.
> GitHub: [N-sima77](https://github.com/N-sima77) · Depo: [Ucak_Bilet_Rezervasyon](https://github.com/N-sima77/Ucak_Bilet_Rezervasyon) (bu proje `kotlin/` klasöründedir)

Bilet sınıfı, ekstralar ve indirimlerle fiyatlanan, rezervasyonun yaşam döngüsünü yöneten ve serbest metinden
rezervasyon isteği çıkaran bir **yapay zekâ asistanı** içeren uçak bileti rezervasyon sistemidir.Proje önce
Python'da yazıldı;Bu repo tasarımın **Kotlin karşılığıdır**.

**Durum:** alan katmanı, servisler, yapay zekâ asistanı ve konsol arayüzü hazır. Android arayüzü ve hava durumu
entegrasyonu planlanmıştır ([Yol haritası](#yol-haritası)).

## Dokümanlar

| Belge | İçerik |
|-------|--------|
| [docs/TASARIM_KALIPLARI.md](docs/TASARIM_KALIPLARI.md) | Her kalıp için sorun, çözüm, roller, **UML diyagramları**, koddan alıntı ve test eşlemesi |
| [docs/KURULUM.md](docs/KURULUM.md) | Kurulum, çalıştırma modları, yapay zekâ anahtarı, sık sorunlar |
| [docs/TEST.md](docs/TEST.md) | 135 testin açıklaması, test yöntemleri, kalıp–test eşlemesi |

## Çalıştırma

Depoyu almak için: `git clone https://github.com/N-sima77/Ucak_Bilet_Rezervasyon.git` ve `cd Ucak_Bilet_Rezervasyon/kotlin`.

Gereksinim: **JDK 11 veya üstü** (Android Studio'nun kendi JDK'sı yeterlidir). Harici kütüphane gerekmez.

**1) Android Studio / IntelliJ IDEA:** `File → Open` ile klasörü açın, Gradle senkronizasyonunu bekleyin,
`src/main/kotlin/ucak/Main.kt` içindeki `main` işlevini çalıştırın. Argüman için `Run → Edit Configurations →
Program arguments` alanına `--demo` veya `--ai-demo` yazın (boş bırakırsanız etkileşimli menü açılır).

**2) Komut satırı (Gradle):**

```bash
./gradlew run --args="--demo"        # rezervasyon, State ve Observer demosu
./gradlew run --args="--ai-demo"     # yapay zekâ asistanı simülasyonu (API anahtarı gerekmez)
./gradlew run                        # etkileşimli konsol menüsü
./gradlew test                       # testler
```

Windows'ta `gradlew.bat` kullanın.

**3) Gradle'sız (yalnızca `kotlinc` ile):** `./derle.sh --demo`

## Tasarım kalıpları

Her kalıp gerçek bir sorunu çözer; kaldırıldığında tasarım değişir. Rol adları dosyaların başındaki açıklamalarda
ve sınıfların yanındaki yorumlarda yazılıdır.

| # | Kalıp | Tür | Çözdüğü sorun | Kod |
|---|-------|-----|---------------|-----|
| 1 | **Factory Method** | Yaratımsal | Bilet sınıfına göre üretim ve satış kuralı | [`Biletler.kt`](src/main/kotlin/ucak/domain/Biletler.kt) |
| 2 | **Decorator** | Yapısal | Ekstra kombinasyonlarında sınıf patlaması | [`Ekstralar.kt`](src/main/kotlin/ucak/domain/Ekstralar.kt) |
| 3 | **State** | Davranışsal | Duruma göre geçerli/geçersiz işlemler | [`Durumlar.kt`](src/main/kotlin/ucak/domain/Durumlar.kt) |
| 4 | **Observer** | Davranışsal | Durum değişince birden çok tarafı bilgilendirme | [`Olaylar.kt`](src/main/kotlin/ucak/domain/Olaylar.kt) |
| 5 | **Adapter** | Yapısal | Model sağlayıcısından bağımsızlık, anahtarsız test | [`Adapterlar.kt`](src/main/kotlin/ucak/ai/Adapterlar.kt) |
| 6 | **Decorator** (ikinci kullanım) | Yapısal | Model çağrısına tekrar deneme, önbellek, log | [`Dekoratorlar.kt`](src/main/kotlin/ucak/ai/Dekoratorlar.kt) |
| 7 | **Chain of Responsibility** | Davranışsal | Güvenilmez model çıktısını kural kural doğrulama | [`Dogrulama.kt`](src/main/kotlin/ucak/ai/Dogrulama.kt) |
| 8 | **Strategy** | Davranışsal | İndirim algoritmalarının çalışma zamanında değişmesi | [`Indirimler.kt`](src/main/kotlin/ucak/domain/Indirimler.kt) |
| 9 | **Visitor** | Davranışsal | Bilet türüne göre değişen işlemler (e-bilet notu, bagaj hakkı) | [`Ziyaretciler.kt`](src/main/kotlin/ucak/domain/Ziyaretciler.kt) |
| 10 | **Singleton** (klasik) | Yaratımsal | PNR numaralarının uygulama genelinde benzersizliği | [`PnrUretici.kt`](src/main/kotlin/ucak/domain/PnrUretici.kt) |
| 11 | **Command** | Davranışsal | İşlemlerin kaydı ve son işlemi geri alma | [`Komutlar.kt`](src/main/kotlin/ucak/domain/Komutlar.kt) |
| 12 | **Facade** | Yapısal | Arayüzün iki alt sistemi (rezervasyon, yapay zekâ) tanımak zorunda kalması | [`UcakBiletiSistemi.kt`](src/main/kotlin/ucak/services/UcakBiletiSistemi.kt) |
| 13 | **Composite** | Yapısal | Tek rezervasyon ve rezervasyon grubunu aynı şekilde işleme | [`RezervasyonBileseni.kt`](src/main/kotlin/ucak/domain/RezervasyonBileseni.kt) |

Üç GoF grubunun hepsinden kalıp vardır (**12 farklı GoF kalıbı**). Bu sürümde **hiçbir kalıp dile gömülü karşılıkla yazılmamıştır**: tüm roller açık sınıf ve arayüzlerle karşılanır.

### Kotlin'de bilerek kaçınılan kısayollar

Kotlin birçok kalıbı tek satırda yazdıran özellikler sunar; bunlar kalıbı gizler ve "dile gömülü" sayılır. Bu yüzden:

| Kısayol | Neden kullanılmadı |
|---------|-------------------|
| `by` (sınıf delegasyonu) | Decorator'ın dile gömülü karşılığıdır; devretme her metotta **açıkça** yazıldı |
| `StateFlow`, `LiveData`, `Delegates.observable` | Çerçeve/dil yapısıdır, kalıp sayısına girmez; Observer elle yazıldı |
| `object` ve `by lazy` (Singleton) | `object` Singleton'ın dile gömülü karşılığıdır; `PnrUretici` klasik biçimde (özel kurucu + çift kontrollü kilitleme) yazıldı |
| `lambda` / fonksiyon tipi (Strategy) | Python sürümünde böyleydi; Kotlin'de `IndirimStratejisi` arayüzü ve somut indirim sınıfları yazıldı |
| `sealed class` + `when` (Visitor) | `accept/visit` açıkça yazıldı (`kabulEt` + `BiletZiyaretcisi`); `when` ile tür eşleştirme dile gömülü olurdu |
| `enum` içine davranış gömmek | State yerine geçerdi; durumlar ayrı sınıflardır |

### Kotlin'in kalıpları öne çıkardığı yerler

- Roller `interface` ve `abstract class` ile yazılır; soyut sınıfı örneklemek **derleme hatasıdır** (Python'da çalışma zamanı hatası).
- `TemelBilet` bir **sealed class**'tır: bilet türleri kapalı bir kümedir. `BiletZiyaretcisi` her tür için bir `ziyaretEt` ister; yeni bir tür eklenirse derleyici tüm ziyaretçilerde eksik metodu gösterir.
- Sınıflar varsayılan olarak kapalıdır; genişletilecek yerler `open`/`abstract`/`interface` ile açıkça işaretlidir.

## Python ile karşılaştırma

| Python | Kotlin |
|--------|--------|
| `abc.ABC` + `@abstractmethod` | `interface` / `abstract class` |
| `lambda` sözlüğü (dile gömülü Strategy) | `IndirimStratejisi` arayüzü + somut indirim sınıfları |
| `match-case` (dile gömülü Visitor) | `BiletZiyaretcisi` arayüzü + `kabulEt` |
| `logging` | Dışarıdan verilen `Yazici` (`(String) -> Unit`) |
| `ValueError` | `IllegalArgumentException` (`require`) |
| `urllib` + sahte `gonder` parametresi | `HttpGonderici` arayüzü + `HttpURLConnection` (Android'de de çalışır) |

## Mimari

Katmanlı mimari: üst katman alt katmanı çağırır, **alan (domain) katmanı hiçbir katmana bağımlı değildir** ve
Android'e ait hiçbir şey içermez; bu sayede aynen Android uygulamasına taşınabilir.

```mermaid
flowchart TD
    CLI["presentation<br/>konsol menüsü"] --> AI["ai<br/>asistan, doğrulama, adapter"]
    CLI --> SRV["services<br/>RezervasyonServisi"]
    AI --> SRV
    SRV --> DOM["domain<br/>kalıplar ve iş kuralları"]
    SRV --> REP["repository<br/>bellek içi depolar"]
    REP --> DOM
    AI --> DOM
```

## Yapay zekâ asistanı

```
"Ankara'ya öğrenci indirimiyle, bagajlı bir ekonomi bileti istiyorum"
   → {sefer: TK101, sınıf: ekonomi, ekstra: [bagaj], indirim: ogrenci}
```

- Model yalnızca **öneri** üretir; çıktı doğrulama zincirinden geçer, **kullanıcı onaylamadan işlem yapılmaz**.
- Bozuk çıktı, olmayan sefer ve talimat değiştirme (prompt injection) denemeleri zincirde reddedilir.
- `GEMINI_API_KEY` tanımlı değilse **sahte model (simülasyon)** kullanılır. Gerçek model için (Windows PowerShell):
  `$env:GEMINI_API_KEY="anahtarınız"` — macOS/Linux: `export GEMINI_API_KEY="anahtarınız"`.
  **Anahtarı asla koda veya depoya yazmayın.** İsteğe bağlı: `GEMINI_MODEL` ile model adı değiştirilir.
- Ağ erişimi `HttpGonderici` arkasındadır; gerçek HTTP katmanı testlerde yerel bir sunucuya karşı denenir.

## Testler

`kotlin.test` + JUnit 5 ile **135 test**: kalıpların davranışı, **kalıp yapı testleri** (arayüzler soyut mu, decorator sarıyor mu,
zincir sırası...), asistan güvenliği, JSON okuyucu, gerçek HTTP katmanı ve konsol menüsü. Çalıştırma: `./gradlew test`.

## Proje yapısı

```text
src/main/kotlin/ucak/
├── Main.kt                       # giriş noktası: menü, --demo, --ai-demo
├── domain/                       # alan katmanı (saf Kotlin)
│   ├── Biletler.kt               # Bilet, TemelBilet (sealed), Factory Method
│   ├── Ekstralar.kt              # Decorator: bagaj, öncelikli biniş, yemek
│   ├── Durumlar.kt               # State
│   ├── Olaylar.kt                # Observer
│   ├── Indirimler.kt             # Strategy: arayüz + somut indirimler
│   ├── Ziyaretciler.kt           # Visitor: BiletZiyaretcisi + somut ziyaretçiler
│   ├── EBilet.kt                 # Visitor'ın istemcisi
│   ├── RezervasyonBileseni.kt    # Composite: arayüz + RezervasyonGrubu
│   ├── PnrUretici.kt             # Singleton (klasik)
│   ├── Komutlar.kt               # Command: Komut, ConcreteCommand'lar, IslemYoneticisi
│   └── Rezervasyon.kt, Rota.kt, Yazici.kt
├── repository/Depolar.kt         # bellek içi depolar
├── services/
│   ├── RezervasyonServisi.kt     # rezervasyon alt sistemi
│   └── UcakBiletiSistemi.kt      # Facade (rezervasyon + yapay zekâ)
├── presentation/Konsol.kt        # konsol menüsü
└── ai/                           # yapay zekâ asistanı
    ├── Arayuz.kt                 # LLMIstemcisi (Adapter'ın Target'ı)
    ├── Adapterlar.kt             # Adapter: GeminiAdapter, SahteLLM; HttpGonderici
    ├── Dekoratorlar.kt           # Decorator: tekrar deneme, önbellek, log
    ├── Dogrulama.kt              # Chain of Responsibility
    ├── Asistan.kt, Yapilandirma.kt, Demo.kt, Json.kt
src/test/kotlin/ucak/             # 135 test
```

## Bilinen sınırlar

Veriler bellekte tutulur (kalıcılık yoktur). `INDIRIMLER` değiştirilebilir bir üst düzey haritadır (yeni indirim eklemek için);
dekoratör nesne kimliğini gizler, bu yüzden `temelBilet()` eklenmiştir.
