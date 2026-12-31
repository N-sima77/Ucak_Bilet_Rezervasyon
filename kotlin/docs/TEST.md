# Test Dokümanı (Kotlin sürümü)

## Genel bakış

| Bilgi | Değer |
|-------|-------|
| Toplam test | **135** |
| Çerçeve | `kotlin.test` + JUnit 5 (`build.gradle.kts` içinde `testImplementation(kotlin("test"))`) |
| Harici sahte nesne kütüphanesi | Yok (sahte nesneler elle yazılmıştır) |
| Gerçek ağ / API anahtarı | Gerekmez |
| Test kodu | [`src/test/kotlin/ucak/`](../src/test/kotlin/ucak) |

## Çalıştırma

```bash
./gradlew test                          # tüm testler
./gradlew test --tests "ucak.AdapterTest"            # tek sınıf
./gradlew test --tests "ucak.AdapterTest.http429GeciciHata"   # tek test
```

Android Studio'da: `src/test/kotlin` klasörüne sağ tıklayıp **Run 'Tests in ...'** seçin veya Gradle panelinde `Tasks → verification → test` çalıştırın.
HTML rapor `build/reports/tests/test/index.html` altında oluşur. Beklenen sonuç: **135 test, hepsi başarılı**.

## Test düzeyleri

| Düzey | Ne sınanır? | Örnek |
|-------|-------------|-------|
| **Birim** | Tek sınıfın davranışı | `DecoratorTest`: fiyat ve açıklama zincirde toplanır |
| **Kalıp yapısı** | Roller kodda gerçekten var mı: arayüz soyut mu, decorator sarıyor mu, zincir sırası | `DecoratorYapisiTest`, `ChainOfResponsibilityYapisiTest` |
| **Entegrasyon** | Katmanların birlikte çalışması, gerçek HTTP katmanı | `AdapterTest.yerelHttpSunucusuylaUctanUca`: JDK'nın yerel sunucusuna karşı gerçek HTTP isteği |
| **Uygulama** | Konsol menüsü, demolar, yapılandırma | `KonsolMenusuTest`, `DemolarTest` |

**Kalıp yapı testleri** davranıştan çok yapıyı doğrular: [TASARIM_KALIPLARI.md](TASARIM_KALIPLARI.md) içinde anlatılan roller (arayüz, somut sınıf, sarmalama, devretme) kodda gerçekten varsa geçer. Kod değişip bir kalıp bozulursa bu testler kırılır.

## Test sınıfları

| Dosya | Sınıf | Test | Alan | Ne doğrular? |
|-------|-------|------|------|--------------|
| `AiTest.kt` | `AdapterTest` | 8 | Adapter | Gemini yanıtının ayrıştırılması, HTTP hata kodlarının geçici/kalıcı ayrımı, **gerçek HTTP katmanının yerel sunucuya karşı denenmesi** |
| `AiTest.kt` | `LLMDecoratorTest` | 5 | Decorator (LLM) | Tekrar deneme (üstel bekleme), önbellek, ortak arayüz |
| `AiTest.kt` | `ZincirVeAsistanTest` | 8 | Chain of Responsibility, asistan | Bozuk çıktı, olmayan sefer, prompt injection, geçersiz sınıf, JSON çiti, insan onayı |
| `GenislemeIkiTest.kt` | `FacadeTest` | 6 | Facade | Tek giriş noktasından rezervasyon, ödeme, geri alma, grup işlemi; asistanla rezervasyon tek çağrıda, onaysız yapılmaz, asistan kapalıyken açıklayıcı hata |
| `GenislemeIkiTest.kt` | `FacadeYapisiTest` | 2 | Facade (yapı) | `Konsol` alt sistemleri tanımaz yalnızca Facade'i tanır; Facade yalnızca iki alt sistemi tutar |
| `GenislemeIkiTest.kt` | `CompositeTest` | 10 | Composite | Grup toplamı, toplu ödeme/iptal, **biri yapamazsa tamamen geri alma**, iç içe gruplar, döngü ve tekrar koruması, girdi doğrulama |
| `GenislemeIkiTest.kt` | `CompositeYapisiTest` | 2 | Composite (yapı) | Component arayüz, Leaf ve Composite onu uygular, yaprak ve grup birlikte kullanılır |
| `GenislemeIkiTest.kt` | `StrategyAcikTest` | 6 | Strategy (açık sınıflar) | Arayüz ve somut indirim sınıfları, doğru hesap, yeni indirim sınıfla eklenir, Context devreder, çalışma zamanında değişim, açıklayıcı hata |
| `GenislemeIkiTest.kt` | `VisitorAcikTest` | 6 | Visitor (açık sınıflar) | Arayüz ve `kabulEt`, her türde doğru `ziyaretEt`, dekoratörlü bilette gerçek tür, yeni işlem yeni ziyaretçiyle |
| `GenislemeIkiTest.kt` | `GrupKonsolTest` | 5 | Konsol: gruplar ve demo | Menüden grup oluşturma/işlem/listeleme, geri alma mesajı, açıklayıcı hatalar, `--demo` grup ve Facade'i gösterir |
| `JsonTest.kt` | `JsonTest` | 5 | JSON okuyucu | İç içe yapı, kaçış dizileri, bozuk girdi, yazıp geri okuma, Türkçe karakterler |
| `KalipYapisiTest.kt` | `FactoryMethodYapisiTest` | 3 | Factory Method (yapı) | Creator/Product soyut, her ConcreteCreator kendi ürününü üretir, şablon metot factory method'u çağırır |
| `KalipYapisiTest.kt` | `DecoratorYapisiTest` | 5 | Decorator (yapı) | Decorator hem Bilet'i uygular hem Bilet tutar, ortak arayüz, üst üste eklenir, sıra etkisi |
| `KalipYapisiTest.kt` | `StateYapisiTest` | 2 | State (yapı) | State soyut, ConcreteState'ler somut, geçişler durum nesnelerinin içinde |
| `KalipYapisiTest.kt` | `ObserverYapisiTest` | 3 | Observer (yapı) | Subject/Observer arayüz, yeni gözlemci Subject değişmeden eklenir, abonelikten çıkma |
| `KalipYapisiTest.kt` | `AdapterVeLLMDecoratorYapisiTest` | 3 | Adapter + Decorator (yapı) | Target arayüzü, decorator zinciri sırası, önbelleğin retry'ı atlatması |
| `KalipYapisiTest.kt` | `ChainOfResponsibilityYapisiTest` | 2 | Chain of Responsibility (yapı) | Zincir sırası, ilk ihlalde zincirin durması |
| `KaliplarTest.kt` | `FactoryMethodTest` | 4 | Factory Method | Her fabrika doğru bileti üretir, Promosyon yalnızca yurt içinde satılır, iade oranı sınıfa göre değişir, geçersiz fiyat reddedilir |
| `KaliplarTest.kt` | `DecoratorTest` | 3 | Decorator | Ekstra fiyatı ve açıklaması zincirde toplanır, rotaya göre değişir, nesne kimliği kaybolur ama `temelBilet()` bulunur |
| `KaliplarTest.kt` | `StateObserverStrategyTest` | 6 | State, Observer, Strategy | Geçerli/geçersiz durum geçişleri, bildirim gönderimi, indirim hesabı ve iade tutarı |
| `KaliplarTest.kt` | `ArayuzlerTest` | 1 | Arayüzler | Rol tiplerinin (Bilet, BiletFabrikasi, RezervasyonDurumu, Gozlemci, Konu) soyut olduğu |
| `KaliplarTest.kt` | `EBiletVeServisTest` | 2 | Visitor (e-bilet), servis | E-bilet metni, servis üzerinden uçtan uca rezervasyon ve hata durumları |
| `KomutVeSingletonTest.kt` | `SingletonTest` | 6 | Singleton | Aynı örnek, özel kurucu, PNR biçimi, **çok iş parçacıklı** benzersizlik ve tek örnek |
| `KomutVeSingletonTest.kt` | `KomutTest` | 8 | Command | Ödeme/check-in/iptal geri alma, iadenin sıfırlanması, ters sıra, geçersiz işlemin kaydedilmemesi, gözlemcilerin bilgilendirilmesi, Invoker'ın yalnızca arayüzü tanıması |
| `KomutVeSingletonTest.kt` | `KomutYapisiTest` | 4 | Command (yapı) | Komut arayüz, taban soyut, ConcreteCommand'lar somut, servis komut kaydı tutar |
| `KomutVeSingletonTest.kt` | `GeriAlmaKonsolTest` | 3 | Konsol ve demo (Command) | Menüden geri alma, geçmiş yokken açıklayıcı mesaj, `--demo` geri almayı gösterir |
| `UygulamaTest.kt` | `KonsolMenusuTest` | 13 | Konsol (sunum katmanı) | Menü akışı, hata mesajları, Türkçe girdi düzeltme, asistan onayı, girdi bitince çıkış |
| `UygulamaTest.kt` | `DemolarTest` | 2 | Demolar | `--demo` State hatasını, `--ai-demo` üç güvenilmez çıktının reddini gösterir |
| `UygulamaTest.kt` | `AsistanYapilandirmasiTest` | 2 | Yapılandırma | Anahtar yoksa demo modu, varsa Gemini adaptörü seçilir |

## Kalıp – test eşlemesi

| Kalıp | Test sınıfları |
|-------|----------------|
| Factory Method | `FactoryMethodTest`, `FactoryMethodYapisiTest` |
| Decorator | `DecoratorTest`, `DecoratorYapisiTest` |
| State | `StateObserverStrategyTest`, `StateYapisiTest` |
| Observer | `StateObserverStrategyTest`, `ObserverYapisiTest` |
| Adapter | `AdapterTest`, `AdapterVeLLMDecoratorYapisiTest` |
| Decorator (LLM) | `LLMDecoratorTest`, `AdapterVeLLMDecoratorYapisiTest` |
| Chain of Responsibility | `ZincirVeAsistanTest`, `ChainOfResponsibilityYapisiTest` |
| Strategy | `StrategyAcikTest`, `StateObserverStrategyTest` |
| Visitor | `VisitorAcikTest`, `EBiletVeServisTest` |
| Singleton | `SingletonTest` |
| Command | `KomutTest`, `KomutYapisiTest`, `GeriAlmaKonsolTest` |
| Facade | `FacadeTest`, `FacadeYapisiTest` |
| Composite | `CompositeTest`, `CompositeYapisiTest`, `GrupKonsolTest` |

## Yöntemler ve test verisi

- **Demo model:** `SahteLLM`, gerçek bir yapay zekâ servisi yerine kural tabanlı bir model sunar ve hata/bozuk çıktı/olmayan sefer üretecek şekilde ayarlanabilir; böylece güvenlik senaryoları (bozuk JSON, halüsinasyon, prompt injection) anahtarsız ve tekrarlanabilir biçimde sınanır.
- **Sahte HTTP:** `GeminiAdapter`, `HttpGonderici` arayüzü üzerinden ağa çıkar; testler bu arayüze sahte bir uygulama verir.
- **Yerel sunucu:** Gerçek `JvmHttpGonderici` sınıfı, JDK'nın `com.sun.net.httpserver.HttpServer` sunucusuna karşı sınanır (istek yolu, başlık, gövde, 200/429/400 yanıtları).
- **Çıktı yakalama:** Bildirim ve log yazıcıları (`Yazici`) dışarıdan verilir; testler çıktıyı bir listeye toplar.
- **Ortam değişkenleri:** `GEMINI_API_KEY` okuması bir `ortam` işleviyle verilir; test gerçek ortamı değiştirmez.
- **Bekleme süresi:** `TekrarDeneyenLLM` bekleme işlevi dışarıdan verilir; testler gerçekten beklemez.

## Testlerin güvenilirliği

Geliştirme sırasında kod **bilerek beş farklı yerden bozulup** testlerin kırıldığı doğrulanmıştır: Decorator'ın sarmalananı toplamaması, Observer'ın bildirim yapmaması, State'te iptal sonrası ödemenin serbest kalması, Factory'de Promosyon kısıtının kalkması, doğrulama zincirinde bir halkanın atlanması. Her seferinde en az bir test başarısız olmuştur. Singleton ve Command eklendiğinde de beş ek bozma denemesi yapılmıştır (Singleton'ın her çağrıda yeni örnek üretmesi, geri almanın iadeyi sıfırlamaması, hatalı komutun geçmişe yazılması, servisin komut yerine doğrudan çağrı yapması, geri almanın gözlemcilere haber vermemesi); her biri en az bir test tarafından yakalanmıştır.

Facade, Composite, Strategy ve Visitor için de altı ek bozma denemesi yapılmıştır (Composite'in geri almaması, yanlış toplam, Strategy'nin atlanması, ödemeden sonra indirim değiştirilebilmesi, yanlış bagaj hakkı, Facade'in kullanıcı onayını yok sayması); her biri en az bir test tarafından yakalanmıştır.

## Kapsam dışı ve sınırlar

- Gerçek Gemini servisine **canlı çağrı** testlerde yoktur (anahtar ve internet gerektirir); adaptörün istek/yanıt işleme ve hata sınıflandırma mantığı sahte ve yerel HTTP ile sınanır.
- Android arayüzü ve hava durumu entegrasyonu henüz yoktur; eklendiğinde testleri bu belgeye eklenecektir.
- Veriler bellekte tutulduğu için kalıcılık testi yoktur; eşzamanlılık sınanmamıştır.
- Satır kapsamı (coverage) bu sürümde ölçülmemiştir.

## Yeni test ekleme

- Yeni bir kalıp eklendiğinde `KalipYapisiTest.kt` içine **yapı testi** (arayüz soyut mu, roller var mı) ve ilgili davranış dosyasına **davranış testi** ekleyin.
- Test adları ne doğruladığını anlatmalıdır (`onaysizRezervasyonYapilmaz` gibi).
- Mesaj metnine bakan testler `UygulamaTest.kt` içindedir; kullanıcıya görünen bir metin değişirse orada güncelleyin.
